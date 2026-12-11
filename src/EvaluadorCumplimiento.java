import java.util.ArrayList;   // Lista redimensionable
import java.util.List;        // Interfaz de lista

/**
 * CUMPLIMIENTO REGULATORIO: compara un registro VALIDO contra los limites del Codigo de Red
 * (version 2.0, DOF 31-12-2021) para Centros de Carga. Un registro puede ser valido y aun asi
 * NO cumplir: en ese caso hay que REPORTARLO, no descartarlo.
 */
public class EvaluadorCumplimiento {

    // ---- Limites (constantes: un solo lugar para actualizarlos si la norma cambia) ----
    public static final double FP_MINIMO = 0.97;        // Factor de potencia minimo en atraso (vigente desde el 8-abr-2026)
    public static final double FREC_MIN = 59.0;         // Hz: limite inferior del rango de operacion permanente
    public static final double FREC_MAX = 61.0;         // Hz: limite superior del rango de operacion permanente
    public static final double PORCENTAJE_MINIMO = 95.0;// % del tiempo en que se debe cumplir en el periodo

    // Umbrales de Icc/IL que separan las 5 filas de las tablas 2.8.A y 2.8.B
    private static final double[] UMBRALES_ICC_IL = {20.0, 50.0, 100.0, 1000.0};
    // Tabla 2.8.A: limite de DATD (%) para tensiones menores o iguales a 69 kV (una posicion por fila)
    private static final double[] DATD_TABLA_A = {5.0, 8.0, 12.0, 15.0, 20.0};
    // Tabla 2.8.B: limite de DATD (%) para tensiones mayores a 69 kV y hasta 161 kV
    private static final double[] DATD_TABLA_B = {2.5, 4.0, 6.0, 7.5, 10.0};
    // Frontera de tension entre las dos tablas
    private static final double TENSION_TABLA_A_KV = 69.0;

    /**
     * Entrada : tension en kV (0 < kV <= 161) y razon Icc/IL (> 0), ya validadas.
     * Salida  : limite maximo de DATD en porcentaje.
     * Finitud : el while sube 'fila' de 0 a 4 como maximo (4 umbrales); siempre termina.
     */
    public static double limiteDATD(double tensionKv, double iccIl) {
        // Elige la tabla segun el nivel de tension
        double[] tabla = (tensionKv <= TENSION_TABLA_A_KV) ? DATD_TABLA_A : DATD_TABLA_B;
        int fila = 0;                                                    // Empieza en la fila Icc/IL < 20
        while (fila < UMBRALES_ICC_IL.length && iccIl >= UMBRALES_ICC_IL[fila]) {
            fila++;                                                      // Pasa a la fila siguiente mientras se supere el umbral
        }
        return tabla[fila];                                              // Limite de la fila encontrada
    }

    // Nombre de la tabla aplicable, para mostrarlo en los mensajes
    private static String nombreTabla(double tensionKv) {
        return (tensionKv <= TENSION_TABLA_A_KV) ? "2.8.A" : "2.8.B";
    }

    // true si la frecuencia esta dentro del rango de operacion permanente
    public static boolean cumpleFrecuencia(RegistroCalidad r) {
        return r.getFrecuenciaHz() >= FREC_MIN && r.getFrecuenciaHz() <= FREC_MAX;
    }

    // true si el FP es >= 0.97 y esta en atraso (un FP de 1.0 no tiene direccion, siempre cumple)
    public static boolean cumpleFactorPotencia(RegistroCalidad r) {
        return r.getFactorPotencia() >= FP_MINIMO
                && (r.getTipoFP() == 'A' || r.getFactorPotencia() >= 1.0);
    }

    // true si la DATD no supera el limite que corresponde al punto de conexion
    public static boolean cumpleDATD(RegistroCalidad r) {
        PuntoConexion p = r.getPunto();
        return r.getDatd() <= limiteDATD(p.getTensionKv(), p.getRazonCortoCircuito());
    }

    /**
     * Entrada : un RegistroCalidad que ya paso ValidadorRegistro (sin errores).
     * Salida  : lista de incumplimientos; VACIA = cumple todo.
     * Finitud : tres if secuenciales y una llamada a limiteDATD (que termina); siempre termina.
     */
    public static List<String> evaluar(RegistroCalidad r) {
        List<String> incumplimientos = new ArrayList<>();

        // Frecuencia
        if (!cumpleFrecuencia(r)) {
            incumplimientos.add("frecuencia fuera del rango permanente [" + FREC_MIN + ", " + FREC_MAX
                    + "] Hz: " + r.getFrecuenciaHz());
        }

        // Factor de potencia: se distinguen los dos motivos posibles de incumplimiento
        if (r.getFactorPotencia() < FP_MINIMO) {
            incumplimientos.add("factor de potencia " + r.getFactorPotencia() + " menor al minimo " + FP_MINIMO);
        } else if (!cumpleFactorPotencia(r)) {
            incumplimientos.add("factor de potencia en adelanto (" + r.getFactorPotencia() + "): se exige atraso");
        }

        // Distorsion armonica total de demanda
        if (!cumpleDATD(r)) {
            PuntoConexion p = r.getPunto();
            double limite = limiteDATD(p.getTensionKv(), p.getRazonCortoCircuito());
            incumplimientos.add("DATD " + r.getDatd() + " % excede el limite " + limite + " % (tabla "
                    + nombreTabla(p.getTensionKv()) + ", Icc/IL=" + p.getRazonCortoCircuito() + ")");
        }
        return incumplimientos;
    }
}

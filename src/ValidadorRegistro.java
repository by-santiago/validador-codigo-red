import java.util.ArrayList;   // Lista redimensionable
import java.util.List;        // Interfaz de lista

/**
 * VALIDACION DE DATOS: decide si un registro esta bien formado y es creible (rangos fisicos,
 * datos faltantes, medicion valida). Un registro invalido NO debe incluirse en el reporte.
 * No juzga el cumplimiento del Codigo de Red: eso lo hace EvaluadorCumplimiento.
 */
public class ValidadorRegistro {

    // Rangos de plausibilidad fisica (fuera de ellos, la medicion es un error del equipo y no una lectura real)
    public static final double FREC_PLAUSIBLE_MIN = 50.0;    // Hz
    public static final double FREC_PLAUSIBLE_MAX = 70.0;    // Hz
    public static final double FP_MIN = 0.0;                 // El factor de potencia no puede ser negativo
    public static final double FP_MAX = 1.0;                 // ni mayor que 1
    public static final double DATD_MIN = 0.0;               // Una distorsion no puede ser negativa
    public static final double DATD_MAX = 100.0;             // ni pasar del 100 %
    public static final double TENSION_MAX_KV = 161.0;       // Alcance del programa: tablas 2.8.A y 2.8.B (hasta 161 kV)

    /**
     * Entrada : un RegistroCalidad (puede ser null).
     * Salida  : lista de errores; lista VACIA = datos validos y aptos para el reporte.
     * Precision: cada regla es una comparacion concreta contra un limite constante.
     * Finitud : solo if secuenciales, sin ciclos ni recursion; siempre termina.
     */
    public static List<String> validar(RegistroCalidad r) {
        List<String> errores = new ArrayList<>();      // Aqui se acumulan todos los problemas

        if (r == null) {                               // Sin objeto no hay nada que revisar
            errores.add("registro nulo");
            return errores;
        }

        // Regla 1: el id del medidor debe ser positivo
        if (r.getIdMedidor() <= 0) {
            errores.add("id de medidor debe ser mayor que 0 (llego " + r.getIdMedidor() + ")");
        }

        // Regla 2: la marca de tiempo es obligatoria
        if (r.getMarcaTiempo() == null) {
            errores.add("marca de tiempo faltante");
        }

        // Regla 3: el punto de conexion debe existir y tener nombre (trim detecta "   ")
        PuntoConexion p = r.getPunto();
        if (p == null || p.getNombre() == null || p.getNombre().trim().isEmpty()) {
            errores.add("punto de conexion faltante");
        }

        // Reglas 4 y 5: solo se revisan si hay punto, porque necesitan tension e Icc/IL
        if (p != null) {
            // Regla 4: tension dentro del alcance del programa (NaN falla la comparacion, por eso se usa !( ... ))
            if (!(p.getTensionKv() > 0 && p.getTensionKv() <= TENSION_MAX_KV)) {
                errores.add("tension fuera del alcance del programa (0 < kV <= " + (int) TENSION_MAX_KV + "): " + p.getTensionKv());
            }
            // Regla 5: la razon Icc/IL debe ser positiva (define la fila de la tabla de armonicos)
            if (!(p.getRazonCortoCircuito() > 0)) {
                errores.add("razon Icc/IL debe ser mayor que 0: " + p.getRazonCortoCircuito());
            }
        }

        // Regla 6: frecuencia numerica y dentro del rango fisico creible
        if (Double.isNaN(r.getFrecuenciaHz())) {
            errores.add("frecuencia no es un numero (NaN)");
        } else if (r.getFrecuenciaHz() < FREC_PLAUSIBLE_MIN || r.getFrecuenciaHz() > FREC_PLAUSIBLE_MAX) {
            errores.add("frecuencia fuera del rango de medicion plausible [" + FREC_PLAUSIBLE_MIN + ", "
                    + FREC_PLAUSIBLE_MAX + "] Hz: " + r.getFrecuenciaHz());
        }

        // Regla 7: el factor de potencia esta, por definicion, entre 0 y 1
        if (Double.isNaN(r.getFactorPotencia())) {
            errores.add("factor de potencia no es un numero (NaN)");
        } else if (r.getFactorPotencia() < FP_MIN || r.getFactorPotencia() > FP_MAX) {
            errores.add("factor de potencia fuera de [" + FP_MIN + ", " + FP_MAX + "]: " + r.getFactorPotencia());
        }

        // Regla 8: el tipo de FP solo puede ser 'A' (atraso) o 'D' (adelanto); los char se comparan con ==
        if (r.getTipoFP() != 'A' && r.getTipoFP() != 'D') {
            errores.add("tipo de FP invalido (use 'A' atraso o 'D' adelanto): '" + r.getTipoFP() + "'");
        }

        // Regla 9: la distorsion es un porcentaje entre 0 y 100
        if (Double.isNaN(r.getDatd())) {
            errores.add("DATD no es un numero (NaN)");
        } else if (r.getDatd() < DATD_MIN || r.getDatd() > DATD_MAX) {
            errores.add("DATD fuera de [" + DATD_MIN + ", " + DATD_MAX + "] %: " + r.getDatd());
        }

        // Regla 10: el Codigo de Red pide medir con equipo Clase A (IEC 61000-4-30)
        if (!r.isClaseA()) {
            errores.add("medicion sin equipo Clase A (IEC 61000-4-30): no valida para reporte");
        }

        return errores;   // Vacia = valido
    }
}

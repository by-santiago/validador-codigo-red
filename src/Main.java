import java.util.ArrayList;   // Lista redimensionable para mensajes
import java.util.List;        // Interfaz de lista
import java.util.Locale;      // Decimales con punto

/**
 * Programa principal: lee registros de calidad de la energia, valida los DATOS, evalua el
 * CUMPLIMIENTO del Codigo de Red y emite un dictamen antes de enviar el reporte periodico.
 */
public class Main {

    public static void main(String[] args) {
        // PASO 0: informacion de tipos de datos
        TiposDatos.imprimirTablaTipos();
        TiposDatos.imprimirAtributos();
        TiposDatos.demostrarPrecision();
        TiposDatos.compararMemoria(1000);

        // Datos simulados. Formato: id;fecha hora;punto;tensionKv;iccIl;frecuencia;fp;tipoFP;datd;claseA
        String[] lineas = {
            "1;2026-12-01 10:00;Planta Norte;13.8;60;60.01;0.985;A;4.2;true",       // 1  valido, cumple
            "2;2026-12-01 10:10;Planta Norte;13.8;60;59.98;0.970;A;11.9;true",      // 2  valido, cumple (FP justo en 0.97)
            "3;2026-12-01 10:20;Subestacion Sur;115;250;60.02;1.000;A;7.5;true",    // 3  valido, cumple (DATD justo en 7.5)
            "4;2026-12-01 10:30;Planta Norte;13.8;60;59.00;0.990;A;3.0;true",       // 4  valido, cumple (frecuencia justo en 59.0)
            "5;2026-12-01 10:40;Planta Norte;13.8;60;60.00;0.920;A;5.0;true",       // 5  valido, NO cumple FP
            "6;2026-12-01 10:50;Subestacion Sur;115;250;60.01;0.980;A;9.8;true",    // 6  valido, NO cumple DATD (limite 7.5)
            "7;2026-12-01 11:00;Planta Norte;13.8;60;61.40;0.990;A;4.0;true",       // 7  valido, NO cumple frecuencia
            "8;2026-12-01 11:10;Planta Norte;13.8;60;60.00;0.990;D;4.0;true",       // 8  valido, NO cumple (FP en adelanto)
            "9;2026-12-01 11:20;Planta Norte;13.8;60;60.00;1.250;A;4.0;true",       // 9  dato invalido: FP > 1
            "10;2026-12-01 11:30;Planta Norte;13.8;60;60.00;0.990;A;-2.0;true",     // 10 dato invalido: DATD negativa
            "11;2026-12-01 11:40;;13.8;60;60.00;0.990;A;4.0;true",                  // 11 dato invalido: punto faltante
            "12;2026-12-01 11:50;Planta Norte;13.8;60;60.00;0.990;A;4.0;false",     // 12 dato invalido: sin Clase A
            "0;2026-12-01 12:00;Planta Norte;13.8;60;60.00;0.990;A;4.0;true",       // 13 dato invalido: id = 0
            "14;2026-12-01 12:10;Planta Norte;230;60;60.00;0.990;A;4.0;true",       // 14 dato invalido: 230 kV fuera de alcance
            "15;2026-12-01 12:20;Planta Norte;13.8;60;NaN;0.990;A;4.0;true",        // 15 dato invalido: frecuencia NaN
            "16;2026-12-01 12:30;Planta Norte;13.8;60;60.00;0.990;X;4.0;true",      // 16 dato invalido: tipo de FP
            "17;2026-12-01 12:40;Planta Norte;13.8;60;40.00;0.990;A;4.0;true",      // 17 dato invalido: 40 Hz (error de medicion)
            "18;2026-12-01 12:50;Planta Norte;13.8;60;60.00;0.99x;A;4.0;true",      // 18 formato: FP no numerico
            "19;2026-02-30 13:00;Planta Norte;13.8;60;60.00;0.990;A;4.0;true",      // 19 formato: fecha imposible
            "20;2026-12-01 13:10;Planta Norte;13.8;60;60.00;0.990;A;4.0",           // 20 formato: faltan campos
            "21;2026-12-01 13:20;Planta Norte;13.8;60;60.00;0.990;A;4.0;quizas",    // 21 formato: booleano invalido
            ""                                                                      // 22 formato: linea vacia
        };

        ColeccionRegistros coleccion = new ColeccionRegistros(25);   // Capacidad para 25 (hay 22 lineas)
        int formatoInvalido = 0;                                     // Lineas rechazadas por formato

        // PASO 1: lectura y verificacion de formato
        System.out.println("=== PASO 1: LECTURA Y VERIFICACION DE FORMATO ===");
        for (int i = 0; i < lineas.length; i++) {                    // Termina al llegar a lineas.length (22)
            List<String> errores = new ArrayList<>();
            RegistroCalidad r = LectorRegistros.parsear(lineas[i], errores);
            int numLinea = i + 1;                                    // Numero de linea para humanos (desde 1)
            if (r == null) {
                formatoInvalido++;
                System.out.println("Linea " + numLinea + " [FORMATO INVALIDO] " + String.join("; ", errores));
            } else if (coleccion.agregar(r)) {
                System.out.println("Linea " + numLinea + " [LEIDA] id=" + r.getIdMedidor());
            } else {
                System.out.println("Linea " + numLinea + " [DESCARTADA] la coleccion esta llena");
            }
        }
        System.out.println();

        // PASO 2: validacion de datos y evaluacion de cumplimiento
        System.out.println("=== PASO 2: VALIDACION DE DATOS Y CUMPLIMIENTO DEL CODIGO DE RED ===");
        int datosInvalidos = 0;      // Registros no aptos para el reporte
        int aptos = 0;               // Registros con datos validos (se incluyen en el reporte)
        int cumpleFP = 0;            // Aptos que cumplen factor de potencia
        int cumpleDATD = 0;          // Aptos que cumplen DATD
        int cumpleFrec = 0;          // Aptos que cumplen frecuencia
        int cumpleTodo = 0;          // Aptos que cumplen los tres requisitos
        double sumaFP = 0.0;         // Acumulador para el promedio del factor de potencia
        double maxDATD = 0.0;        // Mayor DATD observada
        double minFrec = Double.MAX_VALUE;    // Frecuencia minima (empieza en el maximo posible)
        double maxFrec = -Double.MAX_VALUE;   // Frecuencia maxima (empieza en el minimo posible)

        for (int i = 0; i < coleccion.getCantidad(); i++) {          // Solo posiciones ocupadas
            RegistroCalidad r = coleccion.obtener(i);
            List<String> erroresDatos = ValidadorRegistro.validar(r);
            if (!erroresDatos.isEmpty()) {                           // Datos no confiables: no entra al reporte
                datosInvalidos++;
                System.out.println("Registro id=" + r.getIdMedidor() + " [DATO INVALIDO] " + String.join("; ", erroresDatos));
                continue;                                            // Pasa al siguiente registro
            }
            aptos++;                                                 // Datos validos: se incluye en el reporte
            if (EvaluadorCumplimiento.cumpleFactorPotencia(r)) cumpleFP++;
            if (EvaluadorCumplimiento.cumpleDATD(r)) cumpleDATD++;
            if (EvaluadorCumplimiento.cumpleFrecuencia(r)) cumpleFrec++;
            sumaFP += r.getFactorPotencia();
            if (r.getDatd() > maxDATD) maxDATD = r.getDatd();
            if (r.getFrecuenciaHz() < minFrec) minFrec = r.getFrecuenciaHz();
            if (r.getFrecuenciaHz() > maxFrec) maxFrec = r.getFrecuenciaHz();

            List<String> incumplimientos = EvaluadorCumplimiento.evaluar(r);
            if (incumplimientos.isEmpty()) {
                cumpleTodo++;
                System.out.println("Registro id=" + r.getIdMedidor() + " [CUMPLE]");
            } else {
                System.out.println("Registro id=" + r.getIdMedidor() + " [NO CUMPLE] " + String.join("; ", incumplimientos));
            }
        }
        System.out.println();

        // PASO 3: resumen y dictamen
        System.out.println("=== PASO 3: RESUMEN Y DICTAMEN ===");
        System.out.println("Lineas procesadas                 : " + lineas.length);
        System.out.println("Rechazadas por formato            : " + formatoInvalido);
        System.out.println("Con datos invalidos               : " + datosInvalidos);
        System.out.println("Aptos para el reporte             : " + aptos);
        System.out.println("  Cumplen todos los requisitos    : " + cumpleTodo);
        if (aptos > 0) {                                             // Evita dividir entre cero
            System.out.println(String.format(Locale.US, "  Cumplen factor de potencia      : %d de %d (%.1f %%)", cumpleFP, aptos, 100.0 * cumpleFP / aptos));
            System.out.println(String.format(Locale.US, "  Cumplen DATD                    : %d de %d (%.1f %%)", cumpleDATD, aptos, 100.0 * cumpleDATD / aptos));
            System.out.println(String.format(Locale.US, "  Cumplen frecuencia              : %d de %d (%.1f %%)", cumpleFrec, aptos, 100.0 * cumpleFrec / aptos));
            System.out.println(String.format(Locale.US, "Factor de potencia promedio       : %.3f", sumaFP / aptos));
            System.out.println(String.format(Locale.US, "DATD maxima                       : %.1f %%", maxDATD));
            System.out.println(String.format(Locale.US, "Frecuencia minima / maxima        : %.2f Hz / %.2f Hz", minFrec, maxFrec));

            // El Codigo de Red pide cumplir FP y DATD al menos el 95 % del tiempo del periodo
            boolean periodoFP = 100.0 * cumpleFP / aptos >= EvaluadorCumplimiento.PORCENTAJE_MINIMO;
            boolean periodoDATD = 100.0 * cumpleDATD / aptos >= EvaluadorCumplimiento.PORCENTAJE_MINIMO;
            System.out.println("Periodo (minimo 95 %) factor de potencia : " + (periodoFP ? "CUMPLE" : "NO CUMPLE"));
            System.out.println("Periodo (minimo 95 %) DATD               : " + (periodoDATD ? "CUMPLE" : "NO CUMPLE"));
            System.out.println();

            // Dictamen final: primero la calidad de los datos, despues el cumplimiento
            if (datosInvalidos + formatoInvalido > 0) {
                System.out.println("DICTAMEN: NO ENVIAR TODAVIA. Hay " + (datosInvalidos + formatoInvalido)
                        + " registros con formato o datos invalidos; corregirlos antes del reporte.");
            }
            if (!periodoFP || !periodoDATD) {
                System.out.println("DICTAMEN: hay incumplimiento en el periodo; se debe preparar el Plan de Trabajo.");
            } else {
                System.out.println("DICTAMEN: el periodo cumple los requisitos evaluados.");
            }
        } else {
            System.out.println("No hay registros aptos; no se puede generar el reporte.");
        }
    }
}

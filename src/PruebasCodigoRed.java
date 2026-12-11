import java.util.ArrayList;   // Lista de errores
import java.util.List;        // Interfaz de lista

/**
 * Casos de prueba: cada caso imprime la entrada, lo esperado y lo obtenido.
 * Cubre registros que CUMPLEN, que NO CUMPLEN, con DATOS INVALIDOS y con FORMATO invalido.
 */
public class PruebasCodigoRed {

    static int total = 0, pasadas = 0, falladas = 0;   // Contadores globales

    // Compara esperado contra obtenido e imprime el veredicto
    static void caso(String descripcion, String entrada, String esperado, String obtenido) {
        total++;
        boolean ok = esperado.equals(obtenido);
        if (ok) pasadas++; else falladas++;
        System.out.println("Caso " + total + ": " + descripcion);
        System.out.println("   Entrada : " + entrada);
        System.out.println("   Esperado: " + esperado);
        System.out.println("   Obtenido: " + obtenido);
        System.out.println("   Resultado: " + (ok ? "OK" : "FALLA"));
        System.out.println();
    }

    // Flujo completo sobre una linea: formato -> datos -> cumplimiento
    static String evaluar(String linea) {
        List<String> errores = new ArrayList<>();
        RegistroCalidad r = LectorRegistros.parsear(linea, errores);          // 1) formato
        if (r == null) return "FORMATO: " + String.join(" | ", errores);
        List<String> datos = ValidadorRegistro.validar(r);                    // 2) datos
        if (!datos.isEmpty()) return "DATO INVALIDO: " + String.join(" | ", datos);
        List<String> incumple = EvaluadorCumplimiento.evaluar(r);             // 3) cumplimiento
        return incumple.isEmpty() ? "CUMPLE" : "NO CUMPLE: " + String.join(" | ", incumple);
    }

    // Atajo: evalua una linea y registra el caso
    static void probar(String descripcion, String linea, String esperado) {
        caso(descripcion, linea == null ? "null" : "\"" + linea + "\"", esperado, evaluar(linea));
    }

    public static void main(String[] args) {
        System.out.println("===== CASOS DE PRUEBA: VALIDADOR DE CALIDAD DE ENERGIA (CODIGO DE RED) =====\n");

        // ---------- REGISTROS QUE CUMPLEN ----------
        probar("Registro tipico que cumple", "1;2026-12-01 10:00;Planta Norte;13.8;60;60.01;0.985;A;4.2;true", "CUMPLE");
        probar("FP exactamente en el minimo 0.97", "2;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.970;A;4.0;true", "CUMPLE");
        probar("FP = 1.0 (sin direccion, cumple)", "3;2026-12-01 10:00;Planta Norte;13.8;60;60.00;1.000;D;4.0;true", "CUMPLE");
        probar("Frecuencia exactamente en 59.0 Hz", "4;2026-12-01 10:00;Planta Norte;13.8;60;59.00;0.990;A;4.0;true", "CUMPLE");
        probar("Frecuencia exactamente en 61.0 Hz", "5;2026-12-01 10:00;Planta Norte;13.8;60;61.00;0.990;A;4.0;true", "CUMPLE");
        probar("DATD exactamente en el limite (13.8 kV, Icc/IL=60 -> 12.0 %)", "6;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.990;A;12.0;true", "CUMPLE");
        probar("DATD exactamente en el limite (115 kV, Icc/IL=250 -> 7.5 %)", "7;2026-12-01 10:00;Subestacion Sur;115;250;60.00;0.990;A;7.5;true", "CUMPLE");
        probar("Icc/IL = 20 usa la fila siguiente (limite 8.0 %)", "8;2026-12-01 10:00;Planta Norte;13.8;20;60.00;0.990;A;8.0;true", "CUMPLE");

        // ---------- REGISTROS VALIDOS QUE NO CUMPLEN (se reportan) ----------
        probar("FP apenas bajo el minimo", "9;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.969;A;4.0;true",
                "NO CUMPLE: factor de potencia 0.969 menor al minimo 0.97");
        probar("FP 0.95 (era el minimo hasta abril de 2026)", "10;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.950;A;4.0;true",
                "NO CUMPLE: factor de potencia 0.95 menor al minimo 0.97");
        probar("FP en adelanto", "11;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.990;D;4.0;true",
                "NO CUMPLE: factor de potencia en adelanto (0.99): se exige atraso");
        probar("Frecuencia bajo 59.0 Hz", "12;2026-12-01 10:00;Planta Norte;13.8;60;58.90;0.990;A;4.0;true",
                "NO CUMPLE: frecuencia fuera del rango permanente [59.0, 61.0] Hz: 58.9");
        probar("Frecuencia sobre 61.0 Hz", "13;2026-12-01 10:00;Planta Norte;13.8;60;61.10;0.990;A;4.0;true",
                "NO CUMPLE: frecuencia fuera del rango permanente [59.0, 61.0] Hz: 61.1");
        probar("DATD sobre el limite (13.8 kV, Icc/IL=60)", "14;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.990;A;12.1;true",
                "NO CUMPLE: DATD 12.1 % excede el limite 12.0 % (tabla 2.8.A, Icc/IL=60.0)");
        probar("Misma DATD, otra tabla (115 kV usa 2.8.B)", "15;2026-12-01 10:00;Subestacion Sur;115;250;60.00;0.990;A;9.8;true",
                "NO CUMPLE: DATD 9.8 % excede el limite 7.5 % (tabla 2.8.B, Icc/IL=250.0)");
        probar("Icc/IL = 19.9 usa la fila anterior (limite 5.0 %)", "16;2026-12-01 10:00;Planta Norte;13.8;19.9;60.00;0.990;A;5.1;true",
                "NO CUMPLE: DATD 5.1 % excede el limite 5.0 % (tabla 2.8.A, Icc/IL=19.9)");
        probar("Tres incumplimientos a la vez", "17;2026-12-01 10:00;Planta Norte;13.8;60;61.50;0.900;A;20.0;true",
                "NO CUMPLE: frecuencia fuera del rango permanente [59.0, 61.0] Hz: 61.5 | factor de potencia 0.9 menor al minimo 0.97 | DATD 20.0 % excede el limite 12.0 % (tabla 2.8.A, Icc/IL=60.0)");

        // ---------- DATOS INVALIDOS (no deben entrar al reporte) ----------
        probar("FP mayor que 1 (imposible)", "18;2026-12-01 10:00;Planta Norte;13.8;60;60.00;1.250;A;4.0;true",
                "DATO INVALIDO: factor de potencia fuera de [0.0, 1.0]: 1.25");
        probar("FP negativo", "19;2026-12-01 10:00;Planta Norte;13.8;60;60.00;-0.100;A;4.0;true",
                "DATO INVALIDO: factor de potencia fuera de [0.0, 1.0]: -0.1");
        probar("DATD negativa", "20;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.990;A;-2.0;true",
                "DATO INVALIDO: DATD fuera de [0.0, 100.0] %: -2.0");
        probar("DATD mayor que 100 %", "21;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.990;A;150.0;true",
                "DATO INVALIDO: DATD fuera de [0.0, 100.0] %: 150.0");
        probar("Punto de conexion faltante", "22;2026-12-01 10:00;;13.8;60;60.00;0.990;A;4.0;true",
                "DATO INVALIDO: punto de conexion faltante");
        probar("Punto de conexion solo con espacios", "22;2026-12-01 10:00;   ;13.8;60;60.00;0.990;A;4.0;true",
                "DATO INVALIDO: punto de conexion faltante");
        probar("Medicion sin Clase A", "23;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.990;A;4.0;false",
                "DATO INVALIDO: medicion sin equipo Clase A (IEC 61000-4-30): no valida para reporte");
        probar("Id de medidor igual a 0", "0;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.990;A;4.0;true",
                "DATO INVALIDO: id de medidor debe ser mayor que 0 (llego 0)");
        probar("Tension fuera del alcance (230 kV)", "24;2026-12-01 10:00;Planta Norte;230;60;60.00;0.990;A;4.0;true",
                "DATO INVALIDO: tension fuera del alcance del programa (0 < kV <= 161): 230.0");
        probar("Tension igual a 0", "24;2026-12-01 10:00;Planta Norte;0;60;60.00;0.990;A;4.0;true",
                "DATO INVALIDO: tension fuera del alcance del programa (0 < kV <= 161): 0.0");
        probar("Icc/IL igual a 0", "25;2026-12-01 10:00;Planta Norte;13.8;0;60.00;0.990;A;4.0;true",
                "DATO INVALIDO: razon Icc/IL debe ser mayor que 0: 0.0");
        probar("Frecuencia NaN (formato ok, dato invalido)", "26;2026-12-01 10:00;Planta Norte;13.8;60;NaN;0.990;A;4.0;true",
                "DATO INVALIDO: frecuencia no es un numero (NaN)");
        probar("Frecuencia de 40 Hz (error de medicion)", "27;2026-12-01 10:00;Planta Norte;13.8;60;40.00;0.990;A;4.0;true",
                "DATO INVALIDO: frecuencia fuera del rango de medicion plausible [50.0, 70.0] Hz: 40.0");
        probar("Tipo de FP invalido 'X'", "28;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.990;X;4.0;true",
                "DATO INVALIDO: tipo de FP invalido (use 'A' atraso o 'D' adelanto): 'X'");
        probar("Tipo de FP en minuscula 'a'", "28;2026-12-01 10:00;Planta Norte;13.8;60;60.00;0.990;a;4.0;true",
                "DATO INVALIDO: tipo de FP invalido (use 'A' atraso o 'D' adelanto): 'a'");

        // ---------- FORMATO INVALIDO ----------
        probar("Linea vacia", "", "FORMATO: linea vacia");
        probar("Linea nula", null, "FORMATO: linea vacia");
        probar("Faltan campos", "20;2026-12-01 13:10;Planta Norte;13.8;60;60.00;0.990;A;4.0",
                "FORMATO: se esperaban 10 campos y llegaron 9");
        probar("FP no numerico", "18;2026-12-01 12:50;Planta Norte;13.8;60;60.00;0.99x;A;4.0;true",
                "FORMATO: factor de potencia no es un numero: '0.99x'");
        probar("Id no entero", "x;2026-12-01 12:50;Planta Norte;13.8;60;60.00;0.990;A;4.0;true",
                "FORMATO: id no es un entero valido: 'x'");
        probar("Fecha inexistente (30 de febrero)", "19;2026-02-30 13:00;Planta Norte;13.8;60;60.00;0.990;A;4.0;true",
                "FORMATO: marca de tiempo con formato invalido (yyyy-MM-dd HH:mm): '2026-02-30 13:00'");
        probar("Booleano invalido 'quizas'", "21;2026-12-01 13:20;Planta Norte;13.8;60;60.00;0.990;A;4.0;quizas",
                "FORMATO: claseA debe ser true o false: 'quizas'");
        probar("Tipo de FP con dos caracteres", "21;2026-12-01 13:20;Planta Norte;13.8;60;60.00;0.990;AD;4.0;true",
                "FORMATO: tipo de FP debe ser un solo caracter: 'AD'");
        probar("Varios errores de formato juntos", "a;2026-12-01 13:20;Planta Norte;13.8;60;60.00;b;A;4.0;true",
                "FORMATO: id no es un entero valido: 'a' | factor de potencia no es un numero: 'b'");

        // ---------- CONTENEDOR (ARREGLO) ----------
        RegistroCalidad ejemplo = LectorRegistros.parsear("1;2026-12-01 10:00;Planta Norte;13.8;60;60.01;0.985;A;4.2;true", new ArrayList<String>());
        ColeccionRegistros pequena = new ColeccionRegistros(2);   // Capacidad 2 para forzar que se llene
        String resultados = pequena.agregar(ejemplo) + "," + pequena.agregar(ejemplo) + "," + pequena.agregar(ejemplo);
        caso("Contenedor lleno: agregar 3 registros en capacidad 2", "agregar x3", "true,true,false", resultados);
        caso("Contenedor: agregar null", "agregar(null)", "false", String.valueOf(new ColeccionRegistros(1).agregar(null)));
        caso("Contenedor: indice fuera de rango", "obtener(5)", "null", String.valueOf(pequena.obtener(5)));
        String excepcion = "no lanzo excepcion";
        try {
            new ColeccionRegistros(0);                              // Capacidad invalida
        } catch (IllegalArgumentException e) {
            excepcion = "IllegalArgumentException";
        }
        caso("Contenedor: capacidad 0", "new ColeccionRegistros(0)", "IllegalArgumentException", excepcion);

        System.out.println("===== RESUMEN =====");
        System.out.println("Total de casos: " + total + " | Pasadas: " + pasadas + " | Falladas: " + falladas);
        if (falladas > 0) System.exit(1);                           // Salida distinta de 0 si algo fallo
    }
}

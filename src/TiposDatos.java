/**
 * Imprime la comparacion de tipos primitivos (memoria y rango) con las constantes reales de Java,
 * justifica el tipo de cada atributo y contrasta primitivos frente a objetos y arreglos.
 */
public class TiposDatos {

    // Tabla comparativa de tipos primitivos
    public static void imprimirTablaTipos() {
        System.out.println("=== TABLA COMPARATIVA DE TIPOS PRIMITIVOS (valores reales de Java) ===");
        System.out.printf("%-8s %-6s %s%n", "Tipo", "Bytes", "Rango / valores");   // %-8s = texto alineado a la izquierda
        System.out.printf("%-8s %-6d %d a %d%n", "byte", Byte.BYTES, Byte.MIN_VALUE, Byte.MAX_VALUE);
        System.out.printf("%-8s %-6d %d a %d%n", "short", Short.BYTES, Short.MIN_VALUE, Short.MAX_VALUE);
        System.out.printf("%-8s %-6d %d a %d%n", "int", Integer.BYTES, Integer.MIN_VALUE, Integer.MAX_VALUE);
        System.out.printf("%-8s %-6d %d a %d%n", "long", Long.BYTES, Long.MIN_VALUE, Long.MAX_VALUE);
        System.out.printf("%-8s %-6d +-%s (precision ~7 digitos)%n", "float", Float.BYTES, Float.MAX_VALUE);
        System.out.printf("%-8s %-6d +-%s (precision ~15 digitos)%n", "double", Double.BYTES, Double.MAX_VALUE);
        // char guarda un numero sin signo que representa un caracter Unicode; se convierte a int para verlo
        System.out.printf("%-8s %-6d %d a %d (caracteres Unicode)%n", "char", Character.BYTES,
                (int) Character.MIN_VALUE, (int) Character.MAX_VALUE);
        // boolean no tiene constante BYTES: su tamano exacto depende de la JVM
        System.out.printf("%-8s %-6s %s%n", "boolean", "1*", "true o false (*tamano depende de la JVM)");
        System.out.println();
    }

    // Tipo elegido para cada atributo del registro y por que
    public static void imprimirAtributos() {
        System.out.println("=== TIPO ELEGIDO PARA CADA ATRIBUTO DE RegistroCalidad ===");
        System.out.printf("%-15s %-14s %s%n", "Atributo", "Tipo", "Motivo");
        System.out.printf("%-15s %-14s %s%n", "idMedidor", "int", "entero positivo; byte/short se quedarian cortos");
        System.out.printf("%-15s %-14s %s%n", "marcaTiempo", "LocalDateTime", "objeto: agrupa 5 datos y valida el calendario");
        System.out.printf("%-15s %-14s %s%n", "punto", "PuntoConexion", "objeto compuesto: nombre + tension + Icc/IL");
        System.out.printf("%-15s %-14s %s%n", "frecuenciaHz", "double", "decimales (60.01) y comparacion contra 59.0 / 61.0");
        System.out.printf("%-15s %-14s %s%n", "factorPotencia", "double", "decimales; comparar contra 0.97 exige precision");
        System.out.printf("%-15s %-14s %s%n", "tipoFP", "char", "un solo caracter: 'A' atraso o 'D' adelanto");
        System.out.printf("%-15s %-14s %s%n", "datd", "double", "porcentaje con decimales");
        System.out.printf("%-15s %-14s %s%n", "claseA", "boolean", "solo dos estados: medicion Clase A si / no");
        System.out.println();
    }

    // Demuestra por que se uso double y no float para el factor de potencia
    public static void demostrarPrecision() {
        System.out.println("=== POR QUE double Y NO float PARA EL FACTOR DE POTENCIA ===");
        float enFloat = 0.95f;       // El valor 0.95 guardado en 4 bytes (float)
        double enDouble = 0.95;      // El mismo valor guardado en 8 bytes (double)
        System.out.println("0.95f convertido a double : " + (double) enFloat);   // Se ve el error de redondeo
        System.out.println("0.95 en double            : " + enDouble);
        System.out.println("float 0.95f >= 0.95 ?     : " + (enFloat >= enDouble) + "  (una lectura justo en el limite se marcaria mal)");
        System.out.println("double 0.95 >= 0.95 ?     : " + (enDouble >= 0.95));
        System.out.println();
    }

    // Contrasta el consumo de memoria de primitivos frente a objetos y arreglos
    public static void compararMemoria(int n) {
        System.out.println("=== PRIMITIVOS VS OBJETOS Y ARREGLOS (n = " + n + ") ===");
        // Un arreglo de primitivos guarda los valores directamente, uno junto a otro
        long bytesDoubles = (long) n * Double.BYTES;
        System.out.println("double[" + n + "] (solo factores de potencia): " + bytesDoubles + " bytes de datos");
        // Campos primitivos de RegistroCalidad: int + 3 double + char + boolean
        int camposRegistro = Integer.BYTES + 3 * Double.BYTES + Character.BYTES + 1;
        // Campos primitivos de PuntoConexion: 2 double
        int camposPunto = 2 * Double.BYTES;
        System.out.println("Campos primitivos de un RegistroCalidad: " + camposRegistro + " bytes");
        System.out.println("Campos primitivos de un PuntoConexion  : " + camposPunto + " bytes");
        // El resto depende de la JVM, por eso no se da una cifra exacta
        System.out.println("Un RegistroCalidad[" + n + "] guarda " + n + " REFERENCIAS; cada objeto agrega cabecera y");
        System.out.println("las referencias a LocalDateTime y PuntoConexion, mas esos objetos (el tamano exacto depende de la JVM).");
        System.out.println();
    }
}

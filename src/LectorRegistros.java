import java.time.LocalDateTime;                    // Objeto fecha/hora destino
import java.time.format.DateTimeFormatter;         // Define el formato esperado de la fecha
import java.time.format.DateTimeParseException;    // Se lanza si la fecha no cumple el formato
import java.time.format.ResolverStyle;             // Permite exigir fechas reales (STRICT)
import java.util.List;                             // Lista para acumular mensajes de error

/**
 * Convierte una linea de texto en un RegistroCalidad y verifica el FORMATO de cada campo.
 * Formato: id;fecha hora;punto;tensionKv;iccIl;frecuenciaHz;factorPotencia;tipoFP;datd;claseA
 */
public class LectorRegistros {

    private static final int CAMPOS_ESPERADOS = 10;   // Cantidad exacta de campos por linea

    // "uuuu-MM-dd HH:mm" + STRICT rechaza fechas imposibles (30 de febrero, mes 13...)
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);

    /**
     * Entrada : una linea de texto (puede ser null) y una lista donde se agregan los errores.
     * Salida  : un RegistroCalidad si TODOS los campos tienen formato correcto; null si hay algun error.
     * Finitud : revisa 10 campos fijos, una sola vez cada uno, sin ciclos abiertos: siempre termina.
     */
    public static RegistroCalidad parsear(String linea, List<String> errores) {
        // Caso borde: linea nula o solo espacios -> no hay nada que convertir
        if (linea == null || linea.trim().isEmpty()) {
            errores.add("linea vacia");
            return null;
        }

        // split con limite -1 conserva los campos vacios del final
        String[] c = linea.split(";", -1);
        // La cantidad de campos debe ser exactamente 10
        if (c.length != CAMPOS_ESPERADOS) {
            errores.add("se esperaban " + CAMPOS_ESPERADOS + " campos y llegaron " + c.length);
            return null;
        }

        int erroresPrevios = errores.size();   // Para saber si ESTA linea agrego errores nuevos

        // ---- Campo 0: id del medidor (int) ----
        int id = 0;
        try {
            id = Integer.parseInt(c[0].trim());    // Texto -> int
        } catch (NumberFormatException e) {
            errores.add("id no es un entero valido: '" + c[0].trim() + "'");
        }

        // ---- Campo 1: marca de tiempo (LocalDateTime) ----
        LocalDateTime fecha = null;
        try {
            fecha = LocalDateTime.parse(c[1].trim(), FORMATO_FECHA);   // Texto -> objeto fecha/hora
        } catch (DateTimeParseException e) {
            errores.add("marca de tiempo con formato invalido (yyyy-MM-dd HH:mm): '" + c[1].trim() + "'");
        }

        // ---- Campos 2, 3 y 4: punto de conexion (nombre, tension, Icc/IL) ----
        String nombrePunto = c[2].trim();                              // El nombre vacio lo revisa el validador (regla)
        double tensionKv = leerDouble(c[3], "tension (kV)", errores);  // Texto -> double
        double iccIl = leerDouble(c[4], "Icc/IL", errores);            // Texto -> double

        // ---- Campos 5, 6: frecuencia y factor de potencia (double) ----
        double frecuencia = leerDouble(c[5], "frecuencia", errores);
        double fp = leerDouble(c[6], "factor de potencia", errores);

        // ---- Campo 7: tipo de FP (char) ----
        char tipoFP = ' ';
        String textoTipo = c[7].trim();
        if (textoTipo.length() == 1) {
            tipoFP = textoTipo.charAt(0);          // Un char es exactamente un caracter
        } else {
            errores.add("tipo de FP debe ser un solo caracter: '" + textoTipo + "'");
        }

        // ---- Campo 8: DATD (double) ----
        double datd = leerDouble(c[8], "DATD", errores);

        // ---- Campo 9: medicion Clase A (boolean) ----
        boolean claseA = false;
        String textoClase = c[9].trim();
        // Boolean.parseBoolean("quizas") devolveria false sin avisar; por eso solo se aceptan "true" o "false"
        if (textoClase.equalsIgnoreCase("true")) {
            claseA = true;
        } else if (textoClase.equalsIgnoreCase("false")) {
            claseA = false;
        } else {
            errores.add("claseA debe ser true o false: '" + textoClase + "'");
        }

        // Si esta linea agrego algun error, no se crea el objeto
        if (errores.size() > erroresPrevios) {
            return null;
        }
        // Todo correcto: se arma el objeto compuesto y se devuelve
        PuntoConexion punto = new PuntoConexion(nombrePunto, tensionKv, iccIl);
        return new RegistroCalidad(id, fecha, punto, frecuencia, fp, tipoFP, datd, claseA);
    }

    // Convierte un texto a double; si falla agrega el error y devuelve 0.0 (la linea se rechazara de todos modos)
    private static double leerDouble(String texto, String campo, List<String> errores) {
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            errores.add(campo + " no es un numero: '" + texto.trim() + "'");
            return 0.0;
        }
    }
}

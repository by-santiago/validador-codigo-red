import java.time.LocalDateTime;              // Objeto para fecha y hora
import java.time.format.DateTimeFormatter;   // Para mostrar la fecha como texto
import java.util.Locale;                     // Decimales con punto

/**
 * Registro de calidad de la energia medido en un punto de conexion (un "renglon" del reporte).
 * Mezcla tipos PRIMITIVOS (int, double, char, boolean) con OBJETOS (LocalDateTime, PuntoConexion).
 */
public class RegistroCalidad {

    // Formato para mostrar la marca de tiempo; static final = una sola copia compartida e inmutable
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // int (4 bytes): identificador del medidor; entero positivo
    private final int idMedidor;
    // Objeto LocalDateTime: agrupa anio, mes, dia, hora y minuto y respeta el calendario
    private final LocalDateTime marcaTiempo;
    // Objeto PuntoConexion: objeto dentro de otro objeto (composicion)
    private final PuntoConexion punto;
    // double (8 bytes): frecuencia en Hz; necesita decimales (60.01)
    private final double frecuenciaHz;
    // double (8 bytes): factor de potencia entre 0 y 1; la precision importa al comparar contra 0.97
    private final double factorPotencia;
    // char (2 bytes): un solo caracter, 'A' = en atraso (inductivo) o 'D' = en adelanto (capacitivo)
    private final char tipoFP;
    // double (8 bytes): Distorsion Armonica Total de Demanda en porcentaje (%DATD)
    private final double datd;
    // boolean (1 byte tipico): true si se midio con equipo Clase A (IEC 61000-4-30), como pide el Codigo de Red
    private final boolean claseA;

    // Constructor: recibe todos los valores y los guarda
    public RegistroCalidad(int idMedidor, LocalDateTime marcaTiempo, PuntoConexion punto,
                           double frecuenciaHz, double factorPotencia, char tipoFP,
                           double datd, boolean claseA) {
        this.idMedidor = idMedidor;             // Guarda el id (copia por valor)
        this.marcaTiempo = marcaTiempo;         // Guarda la referencia a la fecha/hora (puede ser null)
        this.punto = punto;                     // Guarda la referencia al punto de conexion (puede ser null)
        this.frecuenciaHz = frecuenciaHz;       // Copia la frecuencia
        this.factorPotencia = factorPotencia;   // Copia el factor de potencia
        this.tipoFP = tipoFP;                   // Copia el caracter A/D
        this.datd = datd;                       // Copia la distorsion armonica
        this.claseA = claseA;                   // Copia el indicador de equipo Clase A
    }

    // Getters
    public int getIdMedidor() { return idMedidor; }
    public LocalDateTime getMarcaTiempo() { return marcaTiempo; }
    public PuntoConexion getPunto() { return punto; }
    public double getFrecuenciaHz() { return frecuenciaHz; }
    public double getFactorPotencia() { return factorPotencia; }
    public char getTipoFP() { return tipoFP; }
    public double getDatd() { return datd; }
    public boolean isClaseA() { return claseA; }

    // Texto legible del registro
    @Override
    public String toString() {
        // Si no hay fecha se muestra un texto fijo; si hay, se formatea
        String fecha = (marcaTiempo == null) ? "sin fecha" : marcaTiempo.format(FORMATO);
        return String.format(Locale.US,
                "id=%d | %s | %s | f=%.2f Hz | FP=%.3f (%c) | DATD=%.1f %% | ClaseA=%b",
                idMedidor, fecha, punto, frecuenciaHz, factorPotencia, tipoFP, datd, claseA);
    }
}

import java.util.Locale;   // Para que los decimales siempre usen punto

/**
 * Punto de conexion de un Centro de Carga a la red. Es un OBJETO COMPUESTO que agrupa
 * un texto (nombre) y dos numeros (tension y razon de corto circuito).
 */
public class PuntoConexion {

    private final String nombre;               // Objeto String: nombre del Centro de Carga / punto de conexion
    private final double tensionKv;            // double: nivel de tension en kilovolts (ej. 13.8 o 115.0)
    private final double razonCortoCircuito;   // double: relacion Icc/IL, define que fila de la tabla de armonicos aplica

    // Constructor: guarda los tres datos; los campos son final, asi el objeto no cambia despues de creado
    public PuntoConexion(String nombre, double tensionKv, double razonCortoCircuito) {
        this.nombre = nombre;                              // Guarda la referencia al texto (puede ser null)
        this.tensionKv = tensionKv;                        // Copia el valor de la tension
        this.razonCortoCircuito = razonCortoCircuito;      // Copia el valor de Icc/IL
    }

    // Getters: unica forma de leer los campos privados desde otras clases
    public String getNombre() { return nombre; }
    public double getTensionKv() { return tensionKv; }
    public double getRazonCortoCircuito() { return razonCortoCircuito; }

    // Texto legible del punto de conexion
    @Override
    public String toString() {
        return String.format(Locale.US, "%s (%.1f kV, Icc/IL=%.1f)", nombre, tensionKv, razonCortoCircuito);
    }
}

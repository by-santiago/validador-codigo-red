/**
 * Clase contenedora con un ARREGLO de tamano fijo para agrupar los registros.
 */
public class ColeccionRegistros {

    private final RegistroCalidad[] datos;   // Arreglo de REFERENCIAS a objetos (no guarda los objetos completos)
    private int cantidad;                    // Posiciones realmente ocupadas (0 al inicio)

    // Constructor: reserva el arreglo con la capacidad pedida
    public ColeccionRegistros(int capacidad) {
        if (capacidad <= 0) {                // Un arreglo de tamano 0 o negativo no tiene sentido
            throw new IllegalArgumentException("La capacidad debe ser mayor que 0");
        }
        this.datos = new RegistroCalidad[capacidad];   // Todas las posiciones empiezan en null
        this.cantidad = 0;                             // Aun no hay registros
    }

    /**
     * Entrada : un registro a guardar.
     * Salida  : true si se guardo; false si el arreglo esta lleno o el registro es null.
     * Finitud : una comparacion y una asignacion, sin ciclos.
     */
    public boolean agregar(RegistroCalidad r) {
        if (r == null || cantidad == datos.length) {   // No se guardan nulos ni se desborda el arreglo
            return false;
        }
        datos[cantidad] = r;                           // Guarda en la primera posicion libre
        cantidad++;                                    // Ahora hay un registro mas
        return true;
    }

    /**
     * Entrada : un indice base 0.
     * Salida  : el registro de esa posicion, o null si el indice no es valido.
     */
    public RegistroCalidad obtener(int indice) {
        if (indice < 0 || indice >= cantidad) {        // Solo son validas las posiciones 0 .. cantidad-1
            return null;
        }
        return datos[indice];
    }

    public int getCantidad() { return cantidad; }      // Registros guardados
    public int getCapacidad() { return datos.length; } // Tamano total del arreglo
}

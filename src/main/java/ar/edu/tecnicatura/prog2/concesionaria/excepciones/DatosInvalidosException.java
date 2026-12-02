package ar.edu.tecnicatura.prog2.concesionaria.excepciones;

/**
 * Se lanza cuando un dato ingresado no cumple las reglas del dominio.
 *
 * <p>Guarda el nombre del campo inválido para que la consola pueda señalarlo de forma
 * explícita ("Dato inválido en 'Año': ...") sin analizar el texto del mensaje.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class DatosInvalidosException extends ConcesionariaException {

    private static final long serialVersionUID = 1L;

    private final String campo;

    /**
     * Crea la excepción indicando qué campo falló.
     *
     * @param campo   nombre del campo con el dato inválido
     * @param detalle explicación del problema
     */
    public DatosInvalidosException(String campo, String detalle) {
        super("Dato inválido en '" + campo + "': " + detalle);
        this.campo = campo;
    }

    /**
     * Crea la excepción cuando el problema no está atado a un campo puntual.
     *
     * @param mensaje descripción del problema
     */
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
        this.campo = "general";
    }

    /**
     * @return nombre del campo que originó el error
     */
    public String getCampo() {
        return campo;
    }
}

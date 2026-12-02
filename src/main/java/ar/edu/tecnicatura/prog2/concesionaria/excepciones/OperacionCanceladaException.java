package ar.edu.tecnicatura.prog2.concesionaria.excepciones;

/**
 * Se lanza cuando el operador interrumpe una carga de datos.
 *
 * <p>La consola ofrece la tecla {@code *} para abortar en cualquier paso de un formulario. En
 * lugar de arrastrar banderas por todos los métodos, se corta el flujo con esta excepción y el
 * menú la informa una sola vez.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class OperacionCanceladaException extends ConcesionariaException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con el motivo de la cancelación.
     *
     * @param mensaje motivo legible
     */
    public OperacionCanceladaException(String mensaje) {
        super(mensaje);
    }
}

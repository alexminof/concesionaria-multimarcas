package ar.edu.tecnicatura.prog2.concesionaria.excepciones;

/**
 * Excepción base (marcada, es decir <em>checked</em>) de todas las reglas de negocio de la
 * concesionaria.
 *
 * <p>Se eligió una excepción propia en lugar de {@link RuntimeException} porque son
 * situaciones que la capa de consola <strong>debe</strong> tratar: mostrar un mensaje claro y
 * devolver el control al menú sin cerrar la aplicación. Al heredar de {@link Exception}, el
 * compilador obliga a declararlas o capturarlas.</p>
 *
 * <p><strong>No confundir:</strong> los errores de programación (por ejemplo, un código
 * interno {@code null}) siguen usando excepciones no marcadas como
 * {@link IllegalArgumentException}, porque no son parte del flujo esperado.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class ConcesionariaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con un mensaje apto para mostrar al usuario.
     *
     * @param mensaje descripción del problema
     */
    public ConcesionariaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepción conservando la causa original.
     *
     * @param mensaje descripción del problema
     * @param causa   excepción que originó el fallo
     */
    public ConcesionariaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

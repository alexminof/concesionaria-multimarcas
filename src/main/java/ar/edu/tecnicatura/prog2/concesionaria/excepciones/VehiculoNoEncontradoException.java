package ar.edu.tecnicatura.prog2.concesionaria.excepciones;

/**
 * Se lanza cuando no existe ninguna unidad para el criterio de búsqueda pedido.
 *
 * <p>Incluye el criterio y el valor buscado para que el mensaje sea autoexplicativo, incluso
 * si se muestra lejos del punto donde se originó.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class VehiculoNoEncontradoException extends ConcesionariaException {

    private static final long serialVersionUID = 1L;

    private final String criterio;
    private final String valor;

    /**
     * Crea la excepción.
     *
     * @param criterio nombre del criterio usado ("código", "dominio", ...)
     * @param valor    valor buscado
     */
    public VehiculoNoEncontradoException(String criterio, String valor) {
        super("No se encontró ningún vehículo con " + criterio + " '" + valor + "'");
        this.criterio = criterio;
        this.valor = valor;
    }

    /**
     * Atajo para búsquedas por código interno.
     *
     * @param codigo código buscado
     * @return excepción lista para lanzar
     */
    public static VehiculoNoEncontradoException porCodigo(String codigo) {
        return new VehiculoNoEncontradoException("código", codigo);
    }

    /**
     * @return criterio de búsqueda usado
     */
    public String getCriterio() {
        return criterio;
    }

    /**
     * @return valor buscado
     */
    public String getValor() {
        return valor;
    }
}

package ar.edu.tecnicatura.prog2.concesionaria.excepciones;

/**
 * Se lanza cuando se intenta registrar un vehículo con un dominio ya existente.
 *
 * <p>El dominio (patente) identifica físicamente a un vehículo usado: no puede haber dos
 * unidades del mismo dominio en el catálogo. La excepción informa cuál es el código de la
 * unidad que ya lo tenía, para que el operador pueda revisar el caso.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class VehiculoDuplicadoException extends ConcesionariaException {

    private static final long serialVersionUID = 1L;

    private final String dominio;
    private final String codigoExistente;

    /**
     * Crea la excepción.
     *
     * @param dominio         dominio que se intentó registrar
     * @param codigoExistente código de la unidad que ya usa ese dominio
     */
    public VehiculoDuplicadoException(String dominio, String codigoExistente) {
        super("El dominio '" + dominio + "' ya está registrado en la unidad " + codigoExistente);
        this.dominio = dominio;
        this.codigoExistente = codigoExistente;
    }

    /**
     * @return dominio duplicado
     */
    public String getDominio() {
        return dominio;
    }

    /**
     * @return código de la unidad que ya tenía el dominio
     */
    public String getCodigoExistente() {
        return codigoExistente;
    }
}

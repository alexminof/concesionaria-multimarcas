package ar.edu.tecnicatura.prog2.concesionaria.excepciones;

import ar.edu.tecnicatura.prog2.concesionaria.modelo.EstadoComercial;

/**
 * Se lanza cuando una operación comercial requiere una unidad disponible y no lo está.
 *
 * <p>Por ejemplo: vender una unidad ya vendida, reservar una que está reservada o modificar
 * el precio de una operación cerrada.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class VehiculoNoDisponibleException extends ConcesionariaException {

    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final EstadoComercial estado;

    /**
     * Crea la excepción.
     *
     * @param codigo código de la unidad afectada
     * @param estado estado comercial actual
     */
    public VehiculoNoDisponibleException(String codigo, EstadoComercial estado) {
        super("La unidad " + codigo + " no está disponible: su estado es '" + estado.getEtiqueta() + "'");
        this.codigo = codigo;
        this.estado = estado;
    }

    /**
     * @return código de la unidad afectada
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * @return estado en el que se encontraba la unidad
     */
    public EstadoComercial getEstado() {
        return estado;
    }
}

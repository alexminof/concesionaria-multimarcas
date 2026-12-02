package ar.edu.tecnicatura.prog2.concesionaria.excepciones;

/**
 * Se lanza cuando la operación es válida en general pero no para el estado actual del
 * registro.
 *
 * <p>Ejemplo típico: intentar eliminar del catálogo una unidad que ya tiene una venta
 * registrada. No es un dato inválido ni un vehículo inexistente: es una operación prohibida
 * por la política comercial.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class OperacionNoPermitidaException extends ConcesionariaException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con el motivo del rechazo.
     *
     * @param mensaje explicación de por qué no se permite la operación
     */
    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}

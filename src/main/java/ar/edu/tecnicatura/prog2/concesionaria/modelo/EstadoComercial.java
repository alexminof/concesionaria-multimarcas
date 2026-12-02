package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Estado comercial de una unidad dentro del catálogo.
 *
 * <p>El ciclo de vida normal es {@link #DISPONIBLE} → {@link #RESERVADO} → {@link #VENDIDO}.
 * La capa de negocio es la encargada de validar las transiciones y de lanzar la excepción
 * correspondiente cuando una operación no es posible.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public enum EstadoComercial implements Etiquetable {

    DISPONIBLE("Disponible"),
    RESERVADO("Reservado"),
    VENDIDO("Vendido");

    private final String etiqueta;

    EstadoComercial(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el nombre del estado para mostrar al usuario.
     *
     * @return etiqueta legible
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Indica si la unidad puede venderse en este momento.
     *
     * @return {@code true} solo cuando el estado es {@link #DISPONIBLE}
     */
    public boolean esVendible() {
        return this == DISPONIBLE;
    }
}

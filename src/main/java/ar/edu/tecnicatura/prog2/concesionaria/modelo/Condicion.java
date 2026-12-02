package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Condición comercial de un vehículo: nuevo (0 km) o usado (con kilometraje recorrido).
 *
 * <p>La condición condiciona dos cosas a la vez: el kilometraje válido y la forma de
 * calcular el precio de venta. Ambas reglas viven en el dominio para que no puedan
 * "olvidarse" desde la consola.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public enum Condicion implements Etiquetable {

    NUEVO("Nuevo (0 km)"),
    USADO("Usado");

    private final String etiqueta;

    Condicion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el nombre de la condición para mostrar al usuario.
     *
     * @return etiqueta legible
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Indica si el vehículo es 0 km.
     *
     * @return {@code true} cuando la condición es {@link #NUEVO}
     */
    public boolean esNuevo() {
        return this == NUEVO;
    }
}

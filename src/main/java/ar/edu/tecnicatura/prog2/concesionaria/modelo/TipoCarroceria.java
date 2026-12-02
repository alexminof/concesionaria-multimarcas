package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Tipo de carrocería de automóviles y camionetas.
 *
 * <p>No todas las carrocerías aplican a todos los vehículos: un automóvil no puede ser
 * "Pick-up" y una camioneta no puede ser "Coupé". Esa compatibilidad se expresa con los
 * métodos {@link #esCompatibleConAutomovil()} y {@link #esCompatibleConCamioneta()},
 * regla que valida la capa de negocio antes de aceptar un alta.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public enum TipoCarroceria implements Etiquetable {

    SEDAN("Sedán"),
    HATCHBACK("Hatchback"),
    SUV("SUV"),
    COUPE("Coupé"),
    CONVERTIBLE("Convertible"),
    FAMILIAR("Familiar"),
    PICKUP("Pick-up"),
    FURGON("Furgón");

    private final String etiqueta;

    TipoCarroceria(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el nombre de la carrocería para mostrar al usuario.
     *
     * @return etiqueta legible
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Indica si la carrocería puede pertenecer a un automóvil.
     *
     * @return {@code true} para carrocerías de pasajeros
     */
    public boolean esCompatibleConAutomovil() {
        return this != PICKUP && this != FURGON;
    }

    /**
     * Indica si la carrocería puede pertenecer a una camioneta.
     *
     * @return {@code true} para pick-up, furgón o SUV
     */
    public boolean esCompatibleConCamioneta() {
        return this == PICKUP || this == FURGON || this == SUV;
    }
}

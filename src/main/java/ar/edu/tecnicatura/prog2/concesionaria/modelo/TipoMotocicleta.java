package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Tipo de motocicleta según su uso principal.
 *
 * <p>La consigna pide "carrocería o tipo de motocicleta"; para las motos se usa este
 * enumerativo en lugar de {@link TipoCarroceria} porque el criterio comercial es distinto
 * (calle, deportiva, scooter, etc.).</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public enum TipoMotocicleta implements Etiquetable {

    CALLE("Calle / urbana"),
    DEPORTIVA("Deportiva"),
    SCOOTER("Scooter"),
    ENDURO("Enduro / cross"),
    TRAIL("Trail / aventura"),
    CUSTOM("Custom / cruiser"),
    TRABAJO("Trabajo / reparto");

    private final String etiqueta;

    TipoMotocicleta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el nombre del tipo de moto para mostrar al usuario.
     *
     * @return etiqueta legible
     */
    public String getEtiqueta() {
        return etiqueta;
    }
}

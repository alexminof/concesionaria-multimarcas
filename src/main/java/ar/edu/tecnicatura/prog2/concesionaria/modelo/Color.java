package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Colores de pintura disponibles en el catálogo.
 *
 * <p>Se modela como enumerativo porque el conjunto de colores es cerrado: evita errores de
 * tipeo (por ejemplo "gris plata" contra "gris-plata") y permite mostrar una etiqueta
 * uniforme en consola y reportes.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public enum Color implements Etiquetable {

    NEGRO("Negro"),
    BLANCO("Blanco"),
    GRIS_PLATA("Gris plata"),
    GRIS_OSCURO("Gris oscuro"),
    ROJO("Rojo"),
    AZUL("Azul"),
    VERDE("Verde"),
    AMARILLO("Amarillo"),
    NARANJA("Naranja"),
    MARRON("Marrón"),
    BEIGE("Beige"),
    BORDO("Bordó");

    private final String etiqueta;

    Color(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el nombre del color para mostrar al usuario.
     *
     * @return etiqueta legible del color
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Convierte texto libre en un color del dominio.
     *
     * @param texto nombre técnico o etiqueta del color
     * @return el color encontrado, o {@code null} si no existe
     */
    public static Color desde(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        String buscado = texto.trim();
        for (Color color : values()) {
            if (color.name().equalsIgnoreCase(buscado) || color.etiqueta.equalsIgnoreCase(buscado)) {
                return color;
            }
        }
        return null;
    }
}

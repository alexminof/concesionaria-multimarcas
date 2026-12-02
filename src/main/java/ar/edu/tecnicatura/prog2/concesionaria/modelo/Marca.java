package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Marcas comerciales que distribuye la concesionaria.
 *
 * <p>Cada constante guarda una etiqueta "humana" que se muestra en consola y en los reportes,
 * de modo que el código interno no dependa de cómo se escribe la marca. El método
 * {@link #desde(String)} permite convertir texto libre (por ejemplo, lo que tipea un usuario)
 * en una constante segura del dominio.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public enum Marca implements Etiquetable {

    TOYOTA("Toyota"),
    VOLKSWAGEN("Volkswagen"),
    FORD("Ford"),
    CHEVROLET("Chevrolet"),
    RENAULT("Renault"),
    PEUGEOT("Peugeot"),
    FIAT("Fiat"),
    NISSAN("Nissan"),
    JEEP("Jeep"),
    HONDA("Honda"),
    YAMAHA("Yamaha"),
    BAJAJ("Bajaj");

    private final String etiqueta;

    Marca(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el nombre que se muestra al usuario.
     *
     * @return etiqueta legible de la marca
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Busca una marca por nombre técnico o por etiqueta, sin distinguir mayúsculas.
     *
     * @param texto texto ingresado por el usuario
     * @return la marca encontrada, o {@code null} si no existe
     */
    public static Marca desde(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        String buscado = texto.trim();
        for (Marca marca : values()) {
            if (marca.name().equalsIgnoreCase(buscado) || marca.etiqueta.equalsIgnoreCase(buscado)) {
                return marca;
            }
        }
        return null;
    }
}

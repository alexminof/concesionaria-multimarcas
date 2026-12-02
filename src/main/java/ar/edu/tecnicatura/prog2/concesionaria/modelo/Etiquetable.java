package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Contrato para todo valor del dominio que sabe mostrarse al usuario con un texto legible.
 *
 * <p><strong>Interfaces (unidad 3 de la cátedra):</strong> los menús de consola necesitan
 * mostrar una lista de opciones, pero no deberían saber si detrás hay una marca, un color o una
 * forma de pago. Con esta interfaz común, el menú pide {@link #getEtiqueta()} y cada tipo
 * responde lo suyo; si mañana se agrega un enumerativo nuevo, alcanza con que implemente
 * {@code Etiquetable} para poder elegirlo en un menú.</p>
 *
 * @author Cátedra Programación II
 * @version 2.0
 */
public interface Etiquetable {

    /**
     * @return texto que se muestra al usuario para representar este valor
     */
    String getEtiqueta();
}

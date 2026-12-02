package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Contrato comercial que cumple todo vehículo publicado en el catálogo.
 *
 * <p>Esta interfaz es el punto donde se "transmite el comportamiento": la consola y la capa
 * de negocio trabajan contra {@link VehiculoVendible} y no contra las subclases concretas.
 * Gracias a eso se pueden agregar nuevos tipos de vehículo (por ejemplo, un cuatriciclo) sin
 * tocar los menús, siempre que implementen este contrato.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public interface VehiculoVendible {

    /**
     * Devuelve el código interno único asignado por la concesionaria.
     *
     * @return código como {@code AUT-0001}, o {@code null} si todavía no fue registrado
     */
    String getCodigo();

    /**
     * Devuelve una descripción breve para listados.
     *
     * @return texto como "Toyota Corolla 2022"
     */
    String getDescripcionCorta();

    /**
     * Devuelve la ficha comercial completa, lista para imprimir en consola.
     *
     * @return ficha de varias líneas con todos los datos y el precio final
     */
    String getFichaComercial();

    /**
     * Calcula el precio de venta al público.
     *
     * @return importe final redondeado a dos decimales
     */
    double calcularPrecioVenta();

    /**
     * Indica si la unidad puede venderse.
     *
     * @return {@code true} cuando está disponible
     */
    boolean estaDisponible();

    /**
     * Marca la unidad como reservada.
     */
    void reservar();

    /**
     * Devuelve la unidad al estado disponible.
     */
    void liberarReserva();

    /**
     * Marca la unidad como vendida.
     */
    void vender();
}

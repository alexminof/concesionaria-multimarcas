package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Formas de pago aceptadas al registrar una venta.
 *
 * <p>Cada constante transporta sus propias reglas financieras: un recargo por financiación
 * o un descuento por transferencia. Así el total no se calcula con una cadena de {@code if}
 * repartida por el código, sino preguntándole al propio enumerativo.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public enum FormaDePago implements Etiquetable {

    EFECTIVO("Efectivo", 0.00, 0.00),
    TRANSFERENCIA("Transferencia bancaria", 0.00, 0.05),
    TARJETA_CREDITO("Tarjeta de crédito", 0.10, 0.00),
    FINANCIADO("Plan de financiación", 0.15, 0.00);

    private final String etiqueta;
    private final double recargo;
    private final double descuento;

    FormaDePago(String etiqueta, double recargo, double descuento) {
        this.etiqueta = etiqueta;
        this.recargo = recargo;
        this.descuento = descuento;
    }

    /**
     * Devuelve el nombre de la forma de pago para mostrar al usuario.
     *
     * @return etiqueta legible
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Calcula el total a pagar a partir del precio de venta del vehículo.
     *
     * @param precioVenta precio de lista ya calculado por el vehículo
     * @return total con descuento o recargo aplicado, redondeado a dos decimales
     */
    public double calcularTotal(double precioVenta) {
        double total = precioVenta * (1 + recargo) * (1 - descuento);
        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Describe el ajuste financiero de la forma de pago.
     *
     * @return texto como "5 % de descuento" o "sin ajustes"
     */
    public String describirAjuste() {
        if (descuento > 0) {
            return String.format("%.0f %% de descuento", descuento * 100);
        }
        if (recargo > 0) {
            return String.format("%.0f %% de recargo", recargo * 100);
        }
        return "sin ajustes";
    }
}

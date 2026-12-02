package ar.edu.tecnicatura.prog2.concesionaria.modelo;

import ar.edu.tecnicatura.prog2.concesionaria.util.Formato;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Comprobante inmutable de una venta concretada.
 *
 * <p><strong>Patrón POJO:</strong> a diferencia del {@link Cliente} (JavaBean), una venta no
 * necesita setters porque una vez emitida no debería modificarse. Es un objeto plano, sin
 * herencia ni dependencias de framework, que solo transporta datos y sabe presentarse.</p>
 *
 * <p>Los datos del vehículo se copian al momento de la venta: si mañana la unidad cambia de
 * precio o de estado, el comprobante histórico no se altera.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public final class Venta {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int numero;
    private final String codigoVehiculo;
    private final String descripcionVehiculo;
    private final Cliente comprador;
    private final FormaDePago formaDePago;
    private final double precioVenta;
    private final double total;
    private final LocalDateTime fecha;

    /**
     * Crea el comprobante de una venta.
     *
     * @param numero              número correlativo de la operación
     * @param vehiculo            unidad vendida
     * @param comprador           datos del comprador
     * @param formaDePago         medio de pago elegido
     * @param fecha               fecha y hora de la operación
     */
    public Venta(int numero, Vehiculo vehiculo, Cliente comprador, FormaDePago formaDePago, LocalDateTime fecha) {
        Objects.requireNonNull(vehiculo, "El vehículo es obligatorio");
        Objects.requireNonNull(comprador, "El comprador es obligatorio");
        this.numero = numero;
        this.codigoVehiculo = vehiculo.getCodigo();
        this.descripcionVehiculo = vehiculo.getDescripcionCorta() + " · " + vehiculo.getDetalleTecnico();
        this.comprador = comprador;
        this.formaDePago = Objects.requireNonNull(formaDePago, "La forma de pago es obligatoria");
        this.precioVenta = vehiculo.calcularPrecioVenta();
        this.total = formaDePago.calcularTotal(precioVenta);
        this.fecha = Objects.requireNonNull(fecha, "La fecha es obligatoria");
    }

    /**
     * Restaura un comprobante ya emitido, sin recalcular nada.
     *
     * <p>Se usa al leer las ventas guardadas en disco: el comprobante histórico debe conservar
     * el precio y el total del momento de la operación, aunque la unidad haya cambiado de precio
     * o ya no exista en el catálogo.</p>
     *
     * @param numero              número correlativo original
     * @param codigoVehiculo      código de la unidad vendida
     * @param descripcionVehiculo descripción copiada al momento de la venta
     * @param comprador           comprador original
     * @param formaDePago         medio de pago original
     * @param precioVenta         precio de lista original
     * @param total               total abonado original
     * @param fecha               fecha y hora originales
     * @return comprobante reconstruido
     */
    public static Venta restaurada(int numero, String codigoVehiculo, String descripcionVehiculo,
                                   Cliente comprador, FormaDePago formaDePago, double precioVenta,
                                   double total, LocalDateTime fecha) {
        return new Venta(numero, codigoVehiculo, descripcionVehiculo, comprador, formaDePago,
                precioVenta, total, fecha);
    }

    private Venta(int numero, String codigoVehiculo, String descripcionVehiculo, Cliente comprador,
                  FormaDePago formaDePago, double precioVenta, double total, LocalDateTime fecha) {
        this.numero = numero;
        this.codigoVehiculo = Objects.requireNonNull(codigoVehiculo, "El código del vehículo es obligatorio");
        this.descripcionVehiculo = Objects.requireNonNull(descripcionVehiculo, "La descripción es obligatoria");
        this.comprador = Objects.requireNonNull(comprador, "El comprador es obligatorio");
        this.formaDePago = Objects.requireNonNull(formaDePago, "La forma de pago es obligatoria");
        this.precioVenta = precioVenta;
        this.total = total;
        this.fecha = Objects.requireNonNull(fecha, "La fecha es obligatoria");
    }

    /**
     * @return número correlativo de la venta
     */
    public int getNumero() {
        return numero;
    }

    /**
     * @return código interno del vehículo vendido
     */
    public String getCodigoVehiculo() {
        return codigoVehiculo;
    }

    /**
     * @return descripción del vehículo al momento de la venta
     */
    public String getDescripcionVehiculo() {
        return descripcionVehiculo;
    }

    /**
     * @return datos del comprador
     */
    public Cliente getComprador() {
        return comprador;
    }

    /**
     * @return medio de pago elegido
     */
    public FormaDePago getFormaDePago() {
        return formaDePago;
    }

    /**
     * @return precio de lista del vehículo al momento de la venta
     */
    public double getPrecioVenta() {
        return precioVenta;
    }

    /**
     * @return total abonado con ajustes de la forma de pago
     */
    public double getTotal() {
        return total;
    }

    /**
     * @return fecha y hora de la operación
     */
    public LocalDateTime getFecha() {
        return fecha;
    }

    /**
     * Devuelve la fecha lista para mostrar.
     *
     * @return fecha en formato dd/MM/yyyy HH:mm
     */
    public String getFechaFormateada() {
        return fecha.format(FORMATO_FECHA);
    }

    /**
     * Arma el comprobante de venta que se imprime en consola.
     *
     * @return comprobante de varias líneas
     */
    public String getComprobante() {
        StringBuilder comprobante = new StringBuilder();
        comprobante.append("N° de operación : ").append(numero).append('\n');
        comprobante.append("Fecha           : ").append(getFechaFormateada()).append('\n');
        comprobante.append("Vehículo        : [").append(codigoVehiculo).append("] ").append(descripcionVehiculo).append('\n');
        comprobante.append("Comprador       : ").append(comprador).append('\n');
        comprobante.append("Forma de pago   : ").append(formaDePago.getEtiqueta())
                .append(" (").append(formaDePago.describirAjuste()).append(")").append('\n');
        comprobante.append("Precio de lista : ").append(Formato.moneda(precioVenta)).append('\n');
        comprobante.append("TOTAL A PAGAR   : ").append(Formato.moneda(total)).append('\n');
        return comprobante.toString();
    }

    /**
     * @return resumen de una línea para listados
     */
    @Override
    public String toString() {
        return "#" + numero + " · " + getFechaFormateada() + " · " + descripcionVehiculo
                + " · " + comprador.getNombre() + " · " + Formato.moneda(total);
    }
}

package ar.edu.tecnicatura.prog2.concesionaria.consola;

import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Venta;
import ar.edu.tecnicatura.prog2.concesionaria.util.Formato;

import java.util.List;
import java.util.Locale;

/**
 * Presentación tabular del catálogo y de las ventas.
 *
 * <p>La capa de negocio no sabe que existe una consola; esta clase traduce los objetos a texto
 * alineado. Se usa un ancho fijo con truncado para que la tabla no se desarme cuando un modelo
 * tiene un nombre largo, y {@link Formato} para que los importes se lean con separador de
 * miles.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public final class TablaVehiculos {

    private static final String FORMATO_FILA = "%-9s %-11s %-16s %-4s %-10s %-22s %-6s %-9s %-17s %-10s";

    private static final String ENCABEZADO = String.format(FORMATO_FILA,
            "CÓDIGO", "MARCA", "MODELO", "AÑO", "TIPO", "DETALLE", "COND.", "KM", "PRECIO", "ESTADO");

    private static final String SEPARADOR = Formato.repetir('-', 126);

    private TablaVehiculos() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Imprime una lista de vehículos como tabla.
     *
     * @param vehiculos unidades a mostrar
     * @param salida    consola de destino
     */
    public static void imprimirListado(List<Vehiculo> vehiculos, EntradaConsola salida) {
        if (vehiculos.isEmpty()) {
            salida.aviso("No hay vehículos que coincidan con el criterio.");
            return;
        }
        salida.escribirLinea(SEPARADOR);
        salida.escribirLinea(ENCABEZADO);
        salida.escribirLinea(SEPARADOR);
        for (Vehiculo vehiculo : vehiculos) {
            salida.escribirLinea(formatearFila(vehiculo));
        }
        salida.escribirLinea(SEPARADOR);
        salida.info("Total de unidades listadas: " + vehiculos.size());
    }

    /**
     * Imprime la ficha comercial de una unidad.
     *
     * @param vehiculo unidad a mostrar
     * @param salida   consola de destino
     */
    public static void imprimirFicha(Vehiculo vehiculo, EntradaConsola salida) {
        salida.escribirLinea("");
        salida.escribirLinea(SEPARADOR);
        salida.escribirLinea("[" + vehiculo.getCodigo() + "] " + vehiculo.getDescripcionCorta());
        salida.escribirLinea(SEPARADOR);
        salida.escribir(vehiculo.getFichaComercial());
        salida.escribirLinea(SEPARADOR);
    }

    /**
     * Imprime el historial de ventas.
     *
     * @param ventas operaciones registradas
     * @param salida consola de destino
     */
    public static void imprimirVentas(List<Venta> ventas, EntradaConsola salida) {
        if (ventas.isEmpty()) {
            salida.aviso("Todavía no hay ventas registradas.");
            return;
        }
        salida.escribirLinea(SEPARADOR);
        for (Venta venta : ventas) {
            salida.escribirLinea(String.format(Locale.ROOT,
                    "#%-3d %s  %-42s  %-24s %14s",
                    venta.getNumero(),
                    venta.getFechaFormateada(),
                    recortar(venta.getDescripcionVehiculo(), 42),
                    recortar(venta.getComprador().getNombre(), 24),
                    Formato.moneda(venta.getTotal())));
        }
        salida.escribirLinea(SEPARADOR);
        salida.info("Total de ventas: " + ventas.size());
    }

    /**
     * Arma una fila de la tabla para una unidad.
     *
     * @param vehiculo unidad a formatear
     * @return fila alineada
     */
    static String formatearFila(Vehiculo vehiculo) {
        return String.format(Locale.ROOT, FORMATO_FILA,
                vehiculo.getCodigo(),
                vehiculo.getMarca().getEtiqueta(),
                recortar(vehiculo.getModelo(), 16),
                vehiculo.getAnio(),
                vehiculo.getTipoVehiculo(),
                recortar(vehiculo.getDetalleTecnico(), 22),
                vehiculo.getCondicion().esNuevo() ? "0 KM" : "USADO",
                Formato.entero(vehiculo.getKilometraje()),
                Formato.moneda(vehiculo.calcularPrecioVenta()),
                vehiculo.getEstadoComercial().getEtiqueta());
    }

    /**
     * Recorta un texto para que no rompa el ancho de la columna.
     *
     * @param texto texto original
     * @param ancho ancho máximo
     * @return texto recortado con "..." cuando hace falta
     */
    static String recortar(String texto, int ancho) {
        String valor = texto == null ? "" : texto;
        if (valor.length() <= ancho) {
            return valor;
        }
        return valor.substring(0, ancho - 3) + "...";
    }
}

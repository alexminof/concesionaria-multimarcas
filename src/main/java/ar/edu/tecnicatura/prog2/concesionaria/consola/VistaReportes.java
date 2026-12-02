package ar.edu.tecnicatura.prog2.concesionaria.consola;

import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Venta;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.ReporteInventario;
import ar.edu.tecnicatura.prog2.concesionaria.util.Formato;

import java.util.List;
import java.util.Map;

/**
 * Presenta en consola los indicadores que pide la dirección.
 *
 * <p>Los números ya vienen calculados en {@link ReporteInventario}; esta clase solo los
 * ordena y les da formato, incluyendo barras de texto para comparar marcas de un vistazo.</p>
 *
 * @author Cátedra Programación II
 * @version 2.0
 */
public final class VistaReportes {

    private static final String SEPARADOR = Formato.repetir('-', 70);

    private VistaReportes() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Imprime el reporte completo.
     *
     * @param reporte indicadores calculados
     * @param salida  consola de destino
     */
    public static void imprimir(ReporteInventario reporte, EntradaConsola salida) {
        salida.titulo("Reporte de inventario");
        salida.escribirLinea(SEPARADOR);

        salida.escribirLinea(String.format(
                "Unidades: %d   |   Disponibles: %d   |   Reservadas: %d   |   Vendidas: %d",
                reporte.getTotalVehiculos(), reporte.getDisponibles(),
                reporte.getReservados(), reporte.getVendidos()));
        salida.escribirLinea(SEPARADOR);

        salida.escribirLinea("Por tipo de vehículo:");
        imprimirConBarra(reporte.getPorTipo(), salida);
        salida.escribirLinea("");

        salida.escribirLinea("Por marca (de mayor a menor):");
        imprimirConBarra(reporte.getPorMarca(), salida);
        salida.escribirLinea("");

        salida.escribirLinea("Por condición:");
        imprimirSimple(reporte.getPorCondicion(), salida);
        salida.escribirLinea("");

        salida.escribirLinea("Por estado comercial:");
        imprimirSimple(reporte.getPorEstado(), salida);
        salida.escribirLinea(SEPARADOR);

        salida.escribirLinea("Precio promedio disponible : " + Formato.moneda(reporte.getPromedioPrecioDisponible()));
        salida.escribirLinea("Valor del stock disponible : " + Formato.moneda(reporte.getValorInventarioDisponible()));
        if (reporte.getMasCaro() != null) {
            salida.escribirLinea("Unidad más cara            : " + resumen(reporte.getMasCaro()));
        }
        if (reporte.getMasBarato() != null) {
            salida.escribirLinea("Unidad más barata          : " + resumen(reporte.getMasBarato()));
        }
        salida.escribirLinea(SEPARADOR);

        salida.escribirLinea("Ventas registradas         : " + reporte.getTotalVentas());
        salida.escribirLinea("Facturación acumulada      : " + Formato.moneda(reporte.getIngresosTotales()));
        if (reporte.getUltimaVenta() != null) {
            salida.escribirLinea("Última operación           : " + reporte.getUltimaVenta());
        }
        salida.escribirLinea(SEPARADOR);
    }

    /**
     * Imprime el detalle de ventas y sus totales.
     *
     * @param reporte indicadores calculados
     * @param ventas  ventas registradas
     * @param salida  consola de destino
     */
    public static void imprimirVentas(ReporteInventario reporte, List<Venta> ventas, EntradaConsola salida) {
        salida.titulo("Ventas registradas");
        TablaVehiculos.imprimirVentas(ventas, salida);
        salida.escribirLinea("Facturación acumulada: " + Formato.moneda(reporte.getIngresosTotales()));
    }

    /**
     * Imprime cada renglón del mapa con una barra de comparación.
     */
    private static void imprimirConBarra(Map<String, Integer> conteo, EntradaConsola salida) {
        for (Map.Entry<String, Integer> fila : conteo.entrySet()) {
            salida.escribirLinea(String.format("  %-14s %3d  %s",
                    fila.getKey(), fila.getValue(), barra(fila.getValue())));
        }
    }

    /**
     * Imprime cada renglón del mapa sin barra.
     */
    private static void imprimirSimple(Map<String, Integer> conteo, EntradaConsola salida) {
        for (Map.Entry<String, Integer> fila : conteo.entrySet()) {
            salida.escribirLinea(String.format("  %-14s %3d", fila.getKey(), fila.getValue()));
        }
    }

    private static String resumen(Vehiculo vehiculo) {
        return "[" + vehiculo.getCodigo() + "] " + vehiculo.getDescripcionCorta()
                + " · " + Formato.moneda(vehiculo.calcularPrecioVenta());
    }

    /**
     * Dibuja una barra de hasta cuarenta almohadillas para comparar cantidades de un vistazo.
     */
    private static String barra(int cantidad) {
        return Formato.repetir('#', Math.min(cantidad, 40));
    }
}

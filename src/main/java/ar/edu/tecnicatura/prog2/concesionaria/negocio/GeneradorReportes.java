package ar.edu.tecnicatura.prog2.concesionaria.negocio;

import ar.edu.tecnicatura.prog2.concesionaria.modelo.Condicion;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.EstadoComercial;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Venta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula los indicadores que la dirección de la concesionaria pide ver.
 *
 * <p>Todo se resuelve recorriendo las listas con un {@code for} común y acumulando en variables
 * simples: contar, sumar y quedarse con el mayor o el menor. Es el mismo patrón en cada método,
 * así que alcanza con entender el primero para leer todos.</p>
 *
 * @author Cátedra Programación II
 * @version 2.0
 */
public final class GeneradorReportes {

    private GeneradorReportes() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Genera el reporte de inventario y ventas.
     *
     * @param catalogo unidades registradas
     * @param ventas   operaciones cerradas
     * @return reporte completo con conteos, promedios y extremos
     */
    public static ReporteInventario generar(List<Vehiculo> catalogo, List<Venta> ventas) {
        if (catalogo == null || ventas == null) {
            throw new IllegalArgumentException("El catálogo y las ventas son obligatorios");
        }

        ReporteInventario reporte = new ReporteInventario();
        reporte.setTotalVehiculos(catalogo.size());
        reporte.setDisponibles(contarEstado(catalogo, EstadoComercial.DISPONIBLE));
        reporte.setReservados(contarEstado(catalogo, EstadoComercial.RESERVADO));
        reporte.setVendidos(contarEstado(catalogo, EstadoComercial.VENDIDO));
        reporte.setPorTipo(contarPorTipo(catalogo));
        reporte.setPorMarca(contarPorMarca(catalogo));
        reporte.setPorCondicion(contarPorCondicion(catalogo));
        reporte.setPorEstado(contarPorEstado(catalogo));

        calcularPreciosDisponibles(catalogo, reporte);
        calcularVentas(ventas, reporte);
        return reporte;
    }

    /**
     * Recorre las unidades disponibles y calcula el promedio, el valor total y los extremos.
     *
     * <p>Se comparan los vehículos con {@code compareTo}, que en el modelo ordena por precio de
     * venta: así "el más caro" sale del orden natural sin escribir la fórmula de nuevo.</p>
     */
    private static void calcularPreciosDisponibles(List<Vehiculo> catalogo, ReporteInventario reporte) {
        int cantidad = 0;
        double suma = 0.0;
        Vehiculo masCaro = null;
        Vehiculo masBarato = null;

        for (Vehiculo vehiculo : catalogo) {
            if (!vehiculo.estaDisponible()) {
                continue;
            }
            cantidad++;
            suma = suma + vehiculo.calcularPrecioVenta();
            if (masCaro == null || vehiculo.compareTo(masCaro) > 0) {
                masCaro = vehiculo;
            }
            if (masBarato == null || vehiculo.compareTo(masBarato) < 0) {
                masBarato = vehiculo;
            }
        }

        reporte.setPromedioPrecioDisponible(cantidad == 0
                ? 0.0 : Vehiculo.redondear(suma / cantidad));
        reporte.setValorInventarioDisponible(Vehiculo.redondear(suma));
        reporte.setMasCaro(masCaro);
        reporte.setMasBarato(masBarato);
    }

    /**
     * Recorre las ventas y acumula la facturación y la última operación.
     */
    private static void calcularVentas(List<Venta> ventas, ReporteInventario reporte) {
        double ingresos = 0.0;
        Venta ultima = null;

        for (Venta venta : ventas) {
            ingresos = ingresos + venta.getTotal();
            if (ultima == null || venta.getNumero() > ultima.getNumero()) {
                ultima = venta;
            }
        }

        reporte.setTotalVentas(ventas.size());
        reporte.setIngresosTotales(Vehiculo.redondear(ingresos));
        reporte.setUltimaVenta(ultima);
    }

    /**
     * Cuenta cuántas unidades están en un estado comercial.
     */
    private static int contarEstado(List<Vehiculo> catalogo, EstadoComercial estado) {
        int cantidad = 0;
        for (Vehiculo vehiculo : catalogo) {
            if (vehiculo.getEstadoComercial() == estado) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Cuenta las unidades por tipo, arrancando con los tres tipos en cero para que siempre
     * aparezcan los mismos renglones en el reporte.
     */
    private static Map<String, Integer> contarPorTipo(List<Vehiculo> catalogo) {
        Map<String, Integer> conteo = new LinkedHashMap<String, Integer>();
        conteo.put("Automóvil", 0);
        conteo.put("Camioneta", 0);
        conteo.put("Motocicleta", 0);
        for (Vehiculo vehiculo : catalogo) {
            String tipo = vehiculo.getTipoVehiculo();
            conteo.put(tipo, conteo.get(tipo) + 1);
        }
        return conteo;
    }

    /**
     * Cuenta las unidades por marca y las ordena de mayor a menor cantidad; a igual cantidad,
     * alfabéticamente.
     */
    private static Map<String, Integer> contarPorMarca(List<Vehiculo> catalogo) {
        final Map<String, Integer> conteo = new LinkedHashMap<String, Integer>();
        List<String> marcas = new ArrayList<String>();

        for (Vehiculo vehiculo : catalogo) {
            String etiqueta = vehiculo.getMarca().getEtiqueta();
            if (!conteo.containsKey(etiqueta)) {
                conteo.put(etiqueta, 0);
                marcas.add(etiqueta);
            }
            conteo.put(etiqueta, conteo.get(etiqueta) + 1);
        }

        Comparator<String> porCantidad = new Comparator<String>() {
            @Override
            public int compare(String una, String otra) {
                int diferencia = conteo.get(otra) - conteo.get(una);
                if (diferencia != 0) {
                    return diferencia;
                }
                return una.compareTo(otra);
            }
        };
        Collections.sort(marcas, porCantidad);

        Map<String, Integer> ordenado = new LinkedHashMap<String, Integer>();
        for (String marca : marcas) {
            ordenado.put(marca, conteo.get(marca));
        }
        return ordenado;
    }

    /**
     * Cuenta las unidades por condición (nuevo / usado).
     */
    private static Map<String, Integer> contarPorCondicion(List<Vehiculo> catalogo) {
        Map<String, Integer> conteo = new LinkedHashMap<String, Integer>();
        for (Condicion condicion : Condicion.values()) {
            int cantidad = 0;
            for (Vehiculo vehiculo : catalogo) {
                if (vehiculo.getCondicion() == condicion) {
                    cantidad++;
                }
            }
            conteo.put(condicion.getEtiqueta(), cantidad);
        }
        return conteo;
    }

    /**
     * Cuenta las unidades por estado comercial.
     */
    private static Map<String, Integer> contarPorEstado(List<Vehiculo> catalogo) {
        Map<String, Integer> conteo = new LinkedHashMap<String, Integer>();
        for (EstadoComercial estado : EstadoComercial.values()) {
            conteo.put(estado.getEtiqueta(), contarEstado(catalogo, estado));
        }
        return conteo;
    }
}

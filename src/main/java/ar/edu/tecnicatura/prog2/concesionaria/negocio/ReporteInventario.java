package ar.edu.tecnicatura.prog2.concesionaria.negocio;

import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Venta;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Resultado del cálculo de indicadores del catálogo.
 *
 * <p><strong>Patrón POJO:</strong> es un objeto de transferencia, sin lógica de negocio ni
 * herencia, que solo agrupa números ya calculados para que la vista los imprima. Se mantiene
 * mutable con setters para que el generador lo complete paso a paso.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class ReporteInventario {

    private int totalVehiculos;
    private int disponibles;
    private int reservados;
    private int vendidos;
    private Map<String, Integer> porTipo = new LinkedHashMap<String, Integer>();
    private Map<String, Integer> porMarca = new LinkedHashMap<String, Integer>();
    private Map<String, Integer> porCondicion = new LinkedHashMap<String, Integer>();
    private Map<String, Integer> porEstado = new LinkedHashMap<String, Integer>();
    private double promedioPrecioDisponible;
    private double valorInventarioDisponible;
    private Vehiculo masCaro;
    private Vehiculo masBarato;
    private int totalVentas;
    private double ingresosTotales;
    private Venta ultimaVenta;

    /**
     * @return cantidad total de unidades en catálogo
     */
    public int getTotalVehiculos() {
        return totalVehiculos;
    }

    /**
     * @param totalVehiculos cantidad total de unidades
     */
    public void setTotalVehiculos(int totalVehiculos) {
        this.totalVehiculos = totalVehiculos;
    }

    /**
     * @return unidades disponibles
     */
    public int getDisponibles() {
        return disponibles;
    }

    /**
     * @param disponibles unidades disponibles
     */
    public void setDisponibles(int disponibles) {
        this.disponibles = disponibles;
    }

    /**
     * @return unidades reservadas
     */
    public int getReservados() {
        return reservados;
    }

    /**
     * @param reservados unidades reservadas
     */
    public void setReservados(int reservados) {
        this.reservados = reservados;
    }

    /**
     * @return unidades vendidas
     */
    public int getVendidos() {
        return vendidos;
    }

    /**
     * @param vendidos unidades vendidas
     */
    public void setVendidos(int vendidos) {
        this.vendidos = vendidos;
    }

    /**
     * @return conteo por tipo de vehículo
     */
    public Map<String, Integer> getPorTipo() {
        return porTipo;
    }

    /**
     * @param porTipo conteo por tipo de vehículo
     */
    public void setPorTipo(Map<String, Integer> porTipo) {
        this.porTipo = porTipo;
    }

    /**
     * @return conteo por marca, ordenado de mayor a menor
     */
    public Map<String, Integer> getPorMarca() {
        return porMarca;
    }

    /**
     * @param porMarca conteo por marca
     */
    public void setPorMarca(Map<String, Integer> porMarca) {
        this.porMarca = porMarca;
    }

    /**
     * @return conteo por condición (nuevo/usado)
     */
    public Map<String, Integer> getPorCondicion() {
        return porCondicion;
    }

    /**
     * @param porCondicion conteo por condición
     */
    public void setPorCondicion(Map<String, Integer> porCondicion) {
        this.porCondicion = porCondicion;
    }

    /**
     * @return conteo por estado comercial
     */
    public Map<String, Integer> getPorEstado() {
        return porEstado;
    }

    /**
     * @param porEstado conteo por estado comercial
     */
    public void setPorEstado(Map<String, Integer> porEstado) {
        this.porEstado = porEstado;
    }

    /**
     * @return precio promedio de las unidades disponibles
     */
    public double getPromedioPrecioDisponible() {
        return promedioPrecioDisponible;
    }

    /**
     * @param promedioPrecioDisponible precio promedio de las disponibles
     */
    public void setPromedioPrecioDisponible(double promedioPrecioDisponible) {
        this.promedioPrecioDisponible = promedioPrecioDisponible;
    }

    /**
     * @return suma de los precios de venta de las unidades disponibles
     */
    public double getValorInventarioDisponible() {
        return valorInventarioDisponible;
    }

    /**
     * @param valorInventarioDisponible valor del inventario disponible
     */
    public void setValorInventarioDisponible(double valorInventarioDisponible) {
        this.valorInventarioDisponible = valorInventarioDisponible;
    }

    /**
     * @return unidad disponible más cara, o {@code null} si no hay unidades disponibles
     */
    public Vehiculo getMasCaro() {
        return masCaro;
    }

    /**
     * @param masCaro unidad más cara
     */
    public void setMasCaro(Vehiculo masCaro) {
        this.masCaro = masCaro;
    }

    /**
     * @return unidad disponible más barata, o {@code null} si no hay unidades disponibles
     */
    public Vehiculo getMasBarato() {
        return masBarato;
    }

    /**
     * @param masBarato unidad más barata
     */
    public void setMasBarato(Vehiculo masBarato) {
        this.masBarato = masBarato;
    }

    /**
     * @return cantidad de ventas registradas
     */
    public int getTotalVentas() {
        return totalVentas;
    }

    /**
     * @param totalVentas cantidad de ventas
     */
    public void setTotalVentas(int totalVentas) {
        this.totalVentas = totalVentas;
    }

    /**
     * @return facturación acumulada por ventas
     */
    public double getIngresosTotales() {
        return ingresosTotales;
    }

    /**
     * @param ingresosTotales facturación acumulada
     */
    public void setIngresosTotales(double ingresosTotales) {
        this.ingresosTotales = ingresosTotales;
    }

    /**
     * @return última venta registrada, o {@code null} si todavía no hay ventas
     */
    public Venta getUltimaVenta() {
        return ultimaVenta;
    }

    /**
     * @param ultimaVenta última venta registrada
     */
    public void setUltimaVenta(Venta ultimaVenta) {
        this.ultimaVenta = ultimaVenta;
    }
}

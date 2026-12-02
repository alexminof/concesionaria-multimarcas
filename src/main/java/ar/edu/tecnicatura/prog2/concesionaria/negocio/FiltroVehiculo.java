package ar.edu.tecnicatura.prog2.concesionaria.negocio;

import ar.edu.tecnicatura.prog2.concesionaria.modelo.Condicion;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.EstadoComercial;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Marca;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;

import java.util.Locale;

/**
 * Criterio de búsqueda combinable para el catálogo.
 *
 * <p>Se usa un objeto de filtro en lugar de una lista de parámetros sueltos: cada criterio es
 * opcional, los métodos devuelven {@code this} para encadenar y la lógica de "coincide o no"
 * queda en un único lugar testeable.</p>
 *
 * <p>Ejemplo de uso:</p>
 * <pre>{@code
 * FiltroVehiculo filtro = new FiltroVehiculo()
 *         .conMarca(Marca.TOYOTA)
 *         .conCondicion(Condicion.USADO);
 * List<Vehiculo> resultado = concesionaria.filtrar(filtro);
 * }</pre>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class FiltroVehiculo {

    private Marca marca;
    private Class<? extends Vehiculo> tipo;
    private Condicion condicion;
    private EstadoComercial estado;
    private String texto;

    /**
     * Restringe la búsqueda a una marca.
     *
     * @param marca marca buscada
     * @return este filtro, para encadenar
     */
    public FiltroVehiculo conMarca(Marca marca) {
        this.marca = marca;
        return this;
    }

    /**
     * Restringe la búsqueda a un tipo de vehículo.
     *
     * @param tipo clase concreta ({@code Automovil.class}, etc.)
     * @return este filtro, para encadenar
     */
    public FiltroVehiculo conTipo(Class<? extends Vehiculo> tipo) {
        this.tipo = tipo;
        return this;
    }

    /**
     * Restringe la búsqueda a una condición.
     *
     * @param condicion nuevo o usado
     * @return este filtro, para encadenar
     */
    public FiltroVehiculo conCondicion(Condicion condicion) {
        this.condicion = condicion;
        return this;
    }

    /**
     * Restringe la búsqueda a un estado comercial.
     *
     * @param estado estado buscado
     * @return este filtro, para encadenar
     */
    public FiltroVehiculo conEstado(EstadoComercial estado) {
        this.estado = estado;
        return this;
    }

    /**
     * Busca texto libre en marca, modelo, código y dominio.
     *
     * @param texto texto a buscar (sin distinguir mayúsculas)
     * @return este filtro, para encadenar
     */
    public FiltroVehiculo conTexto(String texto) {
        this.texto = texto;
        return this;
    }

    /**
     * Evalúa si un vehículo cumple todos los criterios cargados.
     *
     * @param vehiculo vehículo a evaluar
     * @return {@code true} si coincide con todos los criterios no nulos
     */
    public boolean coincide(Vehiculo vehiculo) {
        if (vehiculo == null) {
            return false;
        }
        if (marca != null && vehiculo.getMarca() != marca) {
            return false;
        }
        if (tipo != null && !tipo.isInstance(vehiculo)) {
            return false;
        }
        if (condicion != null && vehiculo.getCondicion() != condicion) {
            return false;
        }
        if (estado != null && vehiculo.getEstadoComercial() != estado) {
            return false;
        }
        if (texto != null && !texto.trim().isEmpty()) {
            String buscado = texto.trim().toLowerCase(Locale.ROOT);
            String marcaTexto = vehiculo.getMarca() == null ? "" : vehiculo.getMarca().getEtiqueta();
            String modeloTexto = vehiculo.getModelo() == null ? "" : vehiculo.getModelo();
            String codigoTexto = vehiculo.getCodigo() == null ? "" : vehiculo.getCodigo();
            String dominioTexto = vehiculo.getDominio() == null ? "" : vehiculo.getDominio();
            boolean coincide = marcaTexto.toLowerCase(Locale.ROOT).contains(buscado)
                    || modeloTexto.toLowerCase(Locale.ROOT).contains(buscado)
                    || codigoTexto.toLowerCase(Locale.ROOT).contains(buscado)
                    || dominioTexto.toLowerCase(Locale.ROOT).contains(buscado);
            if (!coincide) {
                return false;
            }
        }
        return true;
    }
}

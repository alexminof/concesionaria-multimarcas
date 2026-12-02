package ar.edu.tecnicatura.prog2.concesionaria.negocio;

import ar.edu.tecnicatura.prog2.concesionaria.excepciones.DatosInvalidosException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.OperacionNoPermitidaException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.VehiculoDuplicadoException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.VehiculoNoDisponibleException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.VehiculoNoEncontradoException;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Cliente;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.EstadoComercial;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.FormaDePago;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Venta;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Corazón de la capa de negocio: mantiene el catálogo, aplica las reglas comerciales y
 * registra las ventas.
 *
 * <p><strong>Colecciones:</strong> el catálogo se guarda en un {@link ArrayList} porque el
 * acceso es secuencial y el orden importa para los listados; las ventas en otra lista. La
 * búsqueda por código se resuelve recorriendo la lista (el volumen de una concesionaria no
 * justifica un índice) y el resultado se devuelve siempre como lista inmutable para que la
 * consola no pueda modificar el inventario por accidente.</p>
 *
 * <p><strong>Separación Diseño/Negocio:</strong> esta clase no imprime nada ni lee del
 * teclado; solo recibe objetos, valida, modifica estado y devuelve resultados o lanza
 * excepciones propias. La consola decide cómo mostrarlos.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class Concesionaria {

    private final String nombre;
    private final List<Vehiculo> catalogo = new ArrayList<Vehiculo>();
    private final List<Venta> ventas = new ArrayList<Venta>();
    private GeneradorCodigos generadorCodigos = new GeneradorCodigos();
    private int contadorVentas;

    /**
     * Criterio de orden del catálogo: por código interno.
     *
     * <p>Se escribe como una clase anónima que implementa {@link Comparator} porque el orden
     * natural del vehículo es por precio y acá necesitamos otro: el código. Las unidades sin
     * código (no debería haberlas) se mandan al final.</p>
     */
    private static final Comparator<Vehiculo> ORDEN_POR_CODIGO = new Comparator<Vehiculo>() {
        @Override
        public int compare(Vehiculo uno, Vehiculo otro) {
            return clave(uno).compareTo(clave(otro));
        }
    };

    /**
     * Crea una concesionaria con su nombre comercial.
     *
     * @param nombre nombre de la concesionaria
     */
    public Concesionaria(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la concesionaria es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    /**
     * Código de un vehículo listo para comparar: nunca {@code null}.
     */
    private static String clave(Vehiculo vehiculo) {
        return vehiculo.getCodigo() == null ? "~" : vehiculo.getCodigo();
    }

    /**
     * @return nombre comercial
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Registra una unidad en el catálogo.
     *
     * <p>Valida los datos, controla que el dominio no esté repetido y recién entonces asigna
     * el código interno. Si algo falla, el catálogo queda intacto.</p>
     *
     * @param vehiculo unidad a registrar
     * @return la misma unidad, ya con código asignado
     * @throws DatosInvalidosException   si los datos no cumplen las reglas
     * @throws VehiculoDuplicadoException si el dominio ya existe
     */
    public Vehiculo registrar(Vehiculo vehiculo) throws DatosInvalidosException, VehiculoDuplicadoException {
        ValidadorVehiculo.validar(vehiculo);
        verificarDominioDuplicado(vehiculo);
        if (vehiculo.getCodigo() == null || vehiculo.getCodigo().trim().isEmpty()) {
            vehiculo.setCodigo(generadorCodigos.generar(vehiculo.getPrefijoCodigo()));
        }
        catalogo.add(vehiculo);
        return vehiculo;
    }

    /**
     * Devuelve el catálogo ordenado por código interno.
     *
     * @return lista inmutable de unidades
     */
    public List<Vehiculo> listar() {
        List<Vehiculo> copia = new ArrayList<Vehiculo>(catalogo);
        Collections.sort(copia, ORDEN_POR_CODIGO);
        return Collections.unmodifiableList(copia);
    }

    /**
     * Filtra el catálogo con un criterio combinado.
     *
     * @param filtro criterio de búsqueda
     * @return lista inmutable con las unidades que coinciden
     */
    public List<Vehiculo> filtrar(FiltroVehiculo filtro) {
        if (filtro == null) {
            return listar();
        }
        List<Vehiculo> resultado = new ArrayList<Vehiculo>();
        for (Vehiculo vehiculo : catalogo) {
            if (filtro.coincide(vehiculo)) {
                resultado.add(vehiculo);
            }
        }
        Collections.sort(resultado, ORDEN_POR_CODIGO);
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Busca una unidad por su código interno.
     *
     * @param codigo código buscado (sin distinguir mayúsculas)
     * @return la unidad encontrada
     * @throws VehiculoNoEncontradoException si no existe
     */
    public Vehiculo buscarPorCodigo(String codigo) throws VehiculoNoEncontradoException {
        String buscado = codigo == null ? "" : codigo.trim();
        for (Vehiculo vehiculo : catalogo) {
            if (buscado.equalsIgnoreCase(vehiculo.getCodigo())) {
                return vehiculo;
            }
        }
        throw VehiculoNoEncontradoException.porCodigo(buscado);
    }

    /**
     * Busca una unidad por dominio.
     *
     * @param dominio dominio buscado
     * @return la unidad encontrada, o {@code null} si no existe
     */
    public Vehiculo buscarPorDominio(String dominio) {
        String buscado = ValidadorVehiculo.normalizarDominio(dominio);
        if (buscado.length() == 0) {
            return null;
        }
        for (Vehiculo vehiculo : catalogo) {
            if (buscado.equals(vehiculo.getDominio())) {
                return vehiculo;
            }
        }
        return null;
    }

    /**
     * Cambia el precio base de una unidad que todavía no fue vendida.
     *
     * @param codigo      código de la unidad
     * @param nuevoPrecio nuevo precio de lista
     * @throws VehiculoNoEncontradoException si la unidad no existe
     * @throws DatosInvalidosException       si el precio no es válido
     * @throws OperacionNoPermitidaException si la unidad ya fue vendida
     */
    public void actualizarPrecio(String codigo, Double nuevoPrecio)
            throws VehiculoNoEncontradoException, DatosInvalidosException, OperacionNoPermitidaException {
        Vehiculo vehiculo = buscarPorCodigo(codigo);
        if (vehiculo.getEstadoComercial() == EstadoComercial.VENDIDO) {
            throw new OperacionNoPermitidaException(
                    "No se puede modificar el precio de la unidad " + vehiculo.getCodigo()
                            + " porque ya fue vendida");
        }
        ValidadorVehiculo.validarPrecio(nuevoPrecio);
        vehiculo.setPrecioBase(nuevoPrecio);
    }

    /**
     * Reserva una unidad disponible.
     *
     * @param codigo código de la unidad
     * @throws VehiculoNoEncontradoException si no existe
     * @throws VehiculoNoDisponibleException si no está disponible
     */
    public void reservar(String codigo) throws VehiculoNoEncontradoException, VehiculoNoDisponibleException {
        Vehiculo vehiculo = buscarPorCodigo(codigo);
        if (!vehiculo.estaDisponible()) {
            throw new VehiculoNoDisponibleException(vehiculo.getCodigo(), vehiculo.getEstadoComercial());
        }
        vehiculo.reservar();
    }

    /**
     * Libera la reserva de una unidad.
     *
     * @param codigo código de la unidad
     * @throws VehiculoNoEncontradoException si no existe
     * @throws VehiculoNoDisponibleException si la unidad no estaba reservada
     */
    public void liberarReserva(String codigo) throws VehiculoNoEncontradoException, VehiculoNoDisponibleException {
        Vehiculo vehiculo = buscarPorCodigo(codigo);
        if (vehiculo.getEstadoComercial() != EstadoComercial.RESERVADO) {
            throw new VehiculoNoDisponibleException(vehiculo.getCodigo(), vehiculo.getEstadoComercial());
        }
        vehiculo.liberarReserva();
    }

    /**
     * Registra la venta de una unidad disponible.
     *
     * <p>El comprobante copia los datos del vehículo y del comprador en el momento de la
     * operación, y la unidad pasa a estado vendido. La validación del comprador se hace antes
     * de modificar cualquier estado, para que una venta fallida no deje la unidad bloqueada.</p>
     *
     * @param codigoVehiculo código de la unidad
     * @param comprador      datos del comprador
     * @param formaDePago    medio de pago
     * @return comprobante de la venta
     * @throws VehiculoNoEncontradoException si la unidad no existe
     * @throws VehiculoNoDisponibleException si la unidad no está disponible
     * @throws DatosInvalidosException       si los datos del comprador no son válidos
     */
    public Venta registrarVenta(String codigoVehiculo, Cliente comprador, FormaDePago formaDePago)
            throws VehiculoNoEncontradoException, VehiculoNoDisponibleException, DatosInvalidosException {
        Vehiculo vehiculo = buscarPorCodigo(codigoVehiculo);
        if (!vehiculo.estaDisponible()) {
            throw new VehiculoNoDisponibleException(vehiculo.getCodigo(), vehiculo.getEstadoComercial());
        }
        ValidadorVehiculo.validarCliente(comprador);
        if (formaDePago == null) {
            throw new DatosInvalidosException("Forma de pago", "debe elegir un medio de pago");
        }
        contadorVentas++;
        Venta venta = new Venta(contadorVentas, vehiculo, comprador, formaDePago, LocalDateTime.now());
        vehiculo.vender();
        ventas.add(venta);
        return venta;
    }

    /**
     * Elimina una unidad del catálogo.
     *
     * @param codigo código de la unidad
     * @throws VehiculoNoEncontradoException si no existe
     * @throws OperacionNoPermitidaException si la unidad ya fue vendida
     */
    public void eliminar(String codigo) throws VehiculoNoEncontradoException, OperacionNoPermitidaException {
        Vehiculo vehiculo = buscarPorCodigo(codigo);
        if (vehiculo.getEstadoComercial() == EstadoComercial.VENDIDO) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar la unidad " + vehiculo.getCodigo()
                            + ": tiene una venta registrada");
        }
        catalogo.remove(vehiculo);
    }

    /**
     * Genera el reporte de inventario con los datos actuales.
     *
     * @return reporte listo para imprimir
     */
    public ReporteInventario generarReporte() {
        return GeneradorReportes.generar(catalogo, ventas);
    }

    /**
     * @return copia inmutable de las ventas registradas
     */
    public List<Venta> getVentas() {
        return Collections.unmodifiableList(new ArrayList<Venta>(ventas));
    }

    /**
     * @return cantidad de unidades registradas
     */
    public int cantidadVehiculos() {
        return catalogo.size();
    }

    /**
     * @return {@code true} si el catálogo no tiene unidades
     */
    public boolean estaVacio() {
        return catalogo.isEmpty();
    }

    /**
     * Vacía el catálogo, las ventas y los contadores.
     *
     * <p>Se usa al recargar los datos de demostración. La consola pide confirmación explícita
     * antes de invocarlo.</p>
     */
    public void reiniciar() {
        catalogo.clear();
        ventas.clear();
        contadorVentas = 0;
        generadorCodigos = new GeneradorCodigos();
    }

    /**
     * Reconstruye el catálogo y el historial a partir de datos guardados.
     *
     * <p>Se usa al arrancar con persistencia: las unidades llegan con su código y su estado ya
     * asignados, por eso se validan una por una y se cargan sin generar códigos nuevos. El
     * generador queda sincronizado con los códigos existentes, así el próximo alta continúa la
     * numeración en lugar de repetirla.</p>
     *
     * @param unidades    unidades guardadas
     * @param comprobantes ventas guardadas
     * @throws DatosInvalidosException    si una unidad no cumple las reglas vigentes
     * @throws VehiculoDuplicadoException si dos unidades comparten dominio
     */
    public void restaurar(List<Vehiculo> unidades, List<Venta> comprobantes)
            throws DatosInvalidosException, VehiculoDuplicadoException {
        if (unidades == null || comprobantes == null) {
            throw new IllegalArgumentException("Las listas de unidades y ventas son obligatorias");
        }
        reiniciar();
        for (Vehiculo vehiculo : unidades) {
            ValidadorVehiculo.validar(vehiculo);
            if (vehiculo.getCodigo() == null || vehiculo.getCodigo().trim().isEmpty()) {
                throw new DatosInvalidosException("Código interno",
                        "una unidad guardada no puede quedar sin código");
            }
            verificarDominioDuplicado(vehiculo);
            catalogo.add(vehiculo);
            generadorCodigos.registrar(vehiculo.getCodigo());
        }
        for (Venta comprobante : comprobantes) {
            ventas.add(comprobante);
            contadorVentas = Math.max(contadorVentas, comprobante.getNumero());
        }
    }

    private void verificarDominioDuplicado(Vehiculo vehiculo) throws VehiculoDuplicadoException {
        String dominio = vehiculo.getDominio();
        if (dominio == null || dominio.trim().isEmpty()) {
            return;
        }
        String normalizado = ValidadorVehiculo.normalizarDominio(dominio);
        for (Vehiculo existente : catalogo) {
            String dominioExistente = existente.getDominio();
            if (dominioExistente != null
                    && dominioExistente.equalsIgnoreCase(normalizado)) {
                throw new VehiculoDuplicadoException(normalizado, existente.getCodigo());
            }
        }
    }
}

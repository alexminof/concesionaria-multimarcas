package ar.edu.tecnicatura.prog2.concesionaria.consola;

import ar.edu.tecnicatura.prog2.concesionaria.excepciones.ConcesionariaException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.OperacionCanceladaException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.VehiculoNoDisponibleException;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Automovil;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Camioneta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Cliente;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Condicion;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.EstadoComercial;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Etiquetable;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.FormaDePago;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Marca;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Motocicleta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Venta;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.Concesionaria;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.DatosDemo;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.FiltroVehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.ReporteInventario;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.ValidadorVehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.persistencia.AlmacenConcesionaria;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.ErrorPersistenciaException;
import ar.edu.tecnicatura.prog2.concesionaria.util.Formato;

import java.util.Arrays;
import java.util.List;

/**
 * Menú principal de la aplicación de consola.
 *
 * <p>Es el único punto que conoce tanto la capa de negocio como la de presentación: traduce la
 * opción elegida a una llamada de {@link Concesionaria}, captura las excepciones propias del
 * negocio y muestra el resultado. Ninguna regla de precio o validación vive acá.</p>
 *
 * <p><strong>Manejo de errores:</strong> el bucle principal envuelve cada operación en
 * {@code try/catch}. Un error de datos nunca cierra el programa: se informa y se vuelve al
 * menú. La cancelación ({@code *}) y el fin de la entrada se tratan por separado para poder
 * salir limpiamente cuando la entrada se termina.</p>
 *
 * <p><strong>Persistencia:</strong> después de cada operación que modifica el estado (alta,
 * cambio de precio, reserva, venta, baja o recarga de datos de ejemplo) el menú llama al
 * almacén para guardar el catálogo completo. Si el guardado falla, el cambio sigue vigente en
 * memoria y se informa el problema sin interrumpir la sesión.</p>
 *
 * @author Cátedra Programación II
 * @version 2.0
 */
public class MenuPrincipal {

    private static final String SEPARADOR = Formato.repetir('=', 64);

    private final Concesionaria concesionaria;
    private final EntradaConsola entrada;
    private final AlmacenConcesionaria almacen;
    private final FormularioVehiculo formulario;

    /**
     * @param concesionaria modelo de negocio a operar
     * @param entrada       wrapper de consola
     */
    public MenuPrincipal(Concesionaria concesionaria, EntradaConsola entrada) {
        this(concesionaria, entrada, null);
    }

    /**
     * @param concesionaria modelo de negocio a operar
     * @param entrada       wrapper de consola
     * @param almacen       almacén donde guardar los cambios, o {@code null} para no persistir
     */
    public MenuPrincipal(Concesionaria concesionaria, EntradaConsola entrada,
                         AlmacenConcesionaria almacen) {
        this.concesionaria = concesionaria;
        this.entrada = entrada;
        this.almacen = almacen;
        this.formulario = new FormularioVehiculo(entrada);
    }

    /**
     * Ejecuta el bucle principal hasta que el operador elige salir.
     */
    public void iniciar() {
        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            try {
                int opcion = entrada.leerEntero("Opción", 0, 9);
                switch (opcion) {
                    case 1:
                        registrarVehiculo();
                        break;
                    case 2:
                        listarCatalogo();
                        break;
                    case 3:
                        buscarVehiculo();
                        break;
                    case 4:
                        actualizarPrecio();
                        break;
                    case 5:
                        gestionarReserva();
                        break;
                    case 6:
                        registrarVenta();
                        break;
                    case 7:
                        eliminarVehiculo();
                        break;
                    case 8:
                        mostrarReportes();
                        break;
                    case 9:
                        cargarDatosDemo();
                        break;
                    case 0:
                        salir = true;
                        break;
                    default:
                        entrada.aviso("Opción no válida.");
                }
            } catch (OperacionCanceladaException excepcion) {
                if (entrada.estaCerrada()) {
                    entrada.escribirLinea("");
                    break;
                }
                entrada.aviso(excepcion.getMessage());
            } catch (ConcesionariaException excepcion) {
                entrada.error(excepcion.getMessage());
            } catch (RuntimeException excepcion) {
                entrada.error("Ocurrió un fallo inesperado: " + excepcion.getMessage());
            }
            if (!salir && !entrada.estaCerrada()) {
                entrada.pausar();
            }
        }
        entrada.escribirLinea("");
        entrada.exito("Gracias por operar con " + concesionaria.getNombre() + ".");
    }

    // ------------------------------------------------------------------
    // Opciones del menú
    // ------------------------------------------------------------------

    private void registrarVehiculo() throws ConcesionariaException {
        Vehiculo vehiculo = formulario.pedirVehiculo();
        entrada.info("Va a registrar: " + vehiculo.getDescripcionCorta()
                + " · " + vehiculo.getDetalleTecnico()
                + " · " + Formato.moneda(vehiculo.calcularPrecioVenta()));
        if (!entrada.leerSiNo("¿Confirmar el alta?")) {
            entrada.aviso("Alta cancelada.");
            return;
        }
        Vehiculo registrado = concesionaria.registrar(vehiculo);
        entrada.exito("Vehículo registrado con el código " + registrado.getCodigo() + ".");
        TablaVehiculos.imprimirFicha(registrado, entrada);
        guardar();
    }

    private void listarCatalogo() throws ConcesionariaException {
        entrada.titulo("Listado de catálogo");
        entrada.opciones("¿Cómo desea filtrar el listado?",
                "1) Todos los vehículos",
                "2) Por tipo",
                "3) Por marca",
                "4) Por condición",
                "5) Por estado comercial",
                "6) Por texto",
                "0) Volver");
        int opcion = entrada.leerEntero("Opción", 0, 6);
        if (opcion == 0) {
            return;
        }
        FiltroVehiculo filtro = new FiltroVehiculo();
        if (opcion == 2) {
            filtro.conTipo(elegirTipo().getClase());
        } else if (opcion == 3) {
            filtro.conMarca(entrada.elegirOpcion("Marca", Arrays.asList(Marca.values())));
        } else if (opcion == 4) {
            filtro.conCondicion(entrada.elegirOpcion("Condición", Arrays.asList(Condicion.values())));
        } else if (opcion == 5) {
            filtro.conEstado(entrada.elegirOpcion("Estado comercial",
                    Arrays.asList(EstadoComercial.values())));
        } else if (opcion == 6) {
            filtro.conTexto(entrada.leerTexto("Texto a buscar (marca, modelo, código o dominio)"));
        }
        TablaVehiculos.imprimirListado(concesionaria.filtrar(filtro), entrada);
    }

    private void buscarVehiculo() throws ConcesionariaException {
        entrada.titulo("Buscar vehículo");
        entrada.opciones("¿Por dónde desea buscar?",
                "1) Por código interno",
                "2) Por dominio",
                "3) Por texto",
                "0) Volver");
        int opcion = entrada.leerEntero("Opción", 0, 3);
        if (opcion == 1) {
            TablaVehiculos.imprimirFicha(
                    concesionaria.buscarPorCodigo(entrada.leerTexto("Código interno")), entrada);
        } else if (opcion == 2) {
            String dominio = entrada.leerTexto("Dominio");
            Vehiculo encontrado = concesionaria.buscarPorDominio(dominio);
            if (encontrado == null) {
                entrada.aviso("No hay ninguna unidad con el dominio " + dominio + ".");
            } else {
                TablaVehiculos.imprimirFicha(encontrado, entrada);
            }
        } else if (opcion == 3) {
            TablaVehiculos.imprimirListado(
                    concesionaria.filtrar(new FiltroVehiculo()
                            .conTexto(entrada.leerTexto("Texto a buscar"))), entrada);
        }
    }

    private void actualizarPrecio() throws ConcesionariaException {
        entrada.titulo("Actualizar precio");
        Vehiculo vehiculo = concesionaria.buscarPorCodigo(entrada.leerTexto("Código interno"));
        TablaVehiculos.imprimirFicha(vehiculo, entrada);
        double nuevoPrecio = entrada.leerDecimal("Nuevo precio base",
                ValidadorVehiculo.PRECIO_MINIMO, ValidadorVehiculo.PRECIO_MAXIMO);
        if (!entrada.leerSiNo("¿Confirmar el nuevo precio de " + Formato.moneda(nuevoPrecio) + "?")) {
            entrada.aviso("Actualización cancelada.");
            return;
        }
        concesionaria.actualizarPrecio(vehiculo.getCodigo(), nuevoPrecio);
        entrada.exito("Precio actualizado. Nuevo precio de venta: "
                + Formato.moneda(vehiculo.calcularPrecioVenta()));
        guardar();
    }

    private void gestionarReserva() throws ConcesionariaException {
        entrada.titulo("Reservas");
        entrada.opciones("¿Qué desea hacer?",
                "1) Reservar una unidad",
                "2) Liberar una reserva",
                "0) Volver");
        int opcion = entrada.leerEntero("Opción", 0, 2);
        if (opcion == 0) {
            return;
        }
        String codigo = entrada.leerTexto("Código interno");
        if (opcion == 1) {
            concesionaria.reservar(codigo);
            entrada.exito("Unidad " + codigo + " reservada.");
        } else {
            concesionaria.liberarReserva(codigo);
            entrada.exito("Reserva liberada. La unidad " + codigo + " vuelve a estar disponible.");
        }
        guardar();
    }

    private void registrarVenta() throws ConcesionariaException {
        entrada.titulo("Registrar venta");
        Vehiculo vehiculo = concesionaria.buscarPorCodigo(entrada.leerTexto("Código de la unidad"));
        TablaVehiculos.imprimirFicha(vehiculo, entrada);
        if (!vehiculo.estaDisponible()) {
            throw new VehiculoNoDisponibleException(vehiculo.getCodigo(), vehiculo.getEstadoComercial());
        }

        Cliente comprador = new Cliente();
        comprador.setNombre(entrada.leerTextoDeLargo("Nombre y apellido del comprador", 3, 80,
                "El nombre debe tener entre 3 y 80 caracteres."));
        comprador.setDocumento(entrada.leerTextoConFormato(
                "Documento (7 a 11 dígitos, sin puntos)", "\\d{7,11}",
                "El documento debe contener solo dígitos (7 a 11)."));
        comprador.setTelefono(entrada.leerTextoOpcional("Teléfono de contacto", "no informado"));
        comprador.setEmail(entrada.leerTextoOpcional("Correo electrónico", "no informado"));

        FormaDePago formaDePago = entrada.elegirOpcion("Forma de pago",
                Arrays.asList(FormaDePago.values()));
        entrada.info("Ajuste de " + formaDePago.getEtiqueta() + ": "
                + formaDePago.describirAjuste());

        double total = formaDePago.calcularTotal(vehiculo.calcularPrecioVenta());
        entrada.info("Precio de lista: " + Formato.moneda(vehiculo.calcularPrecioVenta())
                + " · Total con " + formaDePago.getEtiqueta() + ": " + Formato.moneda(total));
        if (!entrada.leerSiNo("¿Confirmar la venta?")) {
            entrada.aviso("Venta cancelada.");
            return;
        }

        Venta venta = concesionaria.registrarVenta(
                vehiculo.getCodigo(), comprador, formaDePago);
        entrada.exito("Venta registrada.");
        entrada.titulo("Comprobante de venta");
        entrada.escribir(venta.getComprobante());
        entrada.escribirLinea(SEPARADOR);
        guardar();
    }

    private void eliminarVehiculo() throws ConcesionariaException {
        entrada.titulo("Eliminar vehículo");
        Vehiculo vehiculo = concesionaria.buscarPorCodigo(entrada.leerTexto("Código interno"));
        TablaVehiculos.imprimirFicha(vehiculo, entrada);
        if (!entrada.leerSiNo("¿Eliminar definitivamente la unidad " + vehiculo.getCodigo() + "?")) {
            entrada.aviso("Eliminación cancelada.");
            return;
        }
        concesionaria.eliminar(vehiculo.getCodigo());
        entrada.exito("Unidad eliminada del catálogo.");
        guardar();
    }

    private void mostrarReportes() {
        ReporteInventario reporte = concesionaria.generarReporte();
        VistaReportes.imprimir(reporte, entrada);
        VistaReportes.imprimirVentas(reporte, concesionaria.getVentas(), entrada);
    }

    private void cargarDatosDemo() throws ConcesionariaException {
        if (!concesionaria.estaVacio()) {
            entrada.aviso("Esto reemplaza el catálogo actual y borra las ventas registradas.");
        }
        if (!entrada.leerSiNo("¿Cargar el catálogo de ejemplo?")) {
            entrada.aviso("Carga cancelada.");
            return;
        }
        concesionaria.reiniciar();
        DatosDemo.cargar(concesionaria);
        entrada.exito("Catálogo de ejemplo cargado: " + concesionaria.cantidadVehiculos()
                + " unidades y " + concesionaria.getVentas().size() + " ventas.");
        entrada.info("Sugerencia: use la opción 8 para ver los reportes.");
        guardar();
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    private void guardar() {
        if (almacen == null) {
            return;
        }
        try {
            almacen.guardar(concesionaria);
        } catch (ErrorPersistenciaException excepcion) {
            entrada.error("El cambio se aplicó en memoria, pero no se pudo guardar en disco: "
                    + excepcion.getMessage());
        }
    }

    private void mostrarMenu() {
        try {
            entrada.escribirLinea("");
            entrada.escribirLinea(SEPARADOR);
            entrada.escribirLinea("  " + concesionaria.getNombre().toUpperCase());
            entrada.escribirLinea("  Sistema de catálogo y ventas · v2.0.0");
            entrada.escribirLinea(SEPARADOR);
            entrada.escribirLinea(String.format("  Unidades: %-4d Ventas: %-4d Disponibles: %d",
                    concesionaria.cantidadVehiculos(),
                    concesionaria.getVentas().size(),
                    concesionaria.generarReporte().getDisponibles()));
            entrada.escribirLinea("");
            imprimirOpcionesDelMenu();
            entrada.escribirLinea("");
            entrada.escribirLinea(SEPARADOR);
            entrada.info("Escriba '*' en cualquier paso para cancelar la operación en curso.");
        } catch (RuntimeException excepcion) {
            entrada.error("No se pudo mostrar el menú: " + excepcion.getMessage());
        }
    }

    /**
     * Imprime las diez opciones del menú principal en dos columnas alineadas.
     *
     * <p>El ancho de la primera columna se calcula a partir de la etiqueta más larga, así
     * ninguna opción se monta sobre la de al lado.</p>
     */
    private void imprimirOpcionesDelMenu() {
        String[][] filas = {
                {"1) Registrar vehículo", "6) Registrar venta"},
                {"2) Listar catálogo", "7) Eliminar vehículo"},
                {"3) Buscar vehículo", "8) Reportes y ventas"},
                {"4) Actualizar precio", "9) Cargar datos de ejemplo"},
                {"5) Reservar o liberar reserva", "0) Salir"}
        };
        int ancho = 0;
        for (String[] fila : filas) {
            ancho = Math.max(ancho, fila[0].length());
        }
        ancho += 4;
        for (String[] fila : filas) {
            entrada.escribirLinea("  " + String.format("%-" + ancho + "s", fila[0]) + fila[1]);
        }
    }

    private TipoSeleccionado elegirTipo() throws OperacionCanceladaException {
        List<TipoSeleccionado> tipos = Arrays.asList(
                new TipoSeleccionado("Automóvil", Automovil.class),
                new TipoSeleccionado("Camioneta", Camioneta.class),
                new TipoSeleccionado("Motocicleta", Motocicleta.class));
        return entrada.elegirOpcion("Tipo de vehículo", tipos);
    }

    /**
     * Tipo de vehículo elegido en un filtro, junto con su clase para {@link FiltroVehiculo}.
     *
     * <p>Es una clase chica con dos datos y sus accesores: la etiqueta que se muestra en el
     * menú y la clase concreta que el filtro usa para reconocer el tipo.</p>
     */
    private static final class TipoSeleccionado implements Etiquetable {

        private final String etiqueta;
        private final Class<? extends Vehiculo> clase;

        private TipoSeleccionado(String etiqueta, Class<? extends Vehiculo> clase) {
            this.etiqueta = etiqueta;
            this.clase = clase;
        }

        @Override
        public String getEtiqueta() {
            return etiqueta;
        }

        public Class<? extends Vehiculo> getClase() {
            return clase;
        }
    }
}

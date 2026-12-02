package ar.edu.tecnicatura.prog2.concesionaria;

import ar.edu.tecnicatura.prog2.concesionaria.consola.EntradaConsola;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.DatosInvalidosException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.ErrorPersistenciaException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.OperacionCanceladaException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.OperacionNoPermitidaException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.VehiculoDuplicadoException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.VehiculoNoDisponibleException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.VehiculoNoEncontradoException;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Automovil;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Camioneta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Cliente;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Color;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Condicion;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.EstadoComercial;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.FormaDePago;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Marca;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Motocicleta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.TipoCarroceria;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.TipoMotocicleta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Venta;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.Concesionaria;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.DatosDemo;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.FiltroVehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.ReporteInventario;
import ar.edu.tecnicatura.prog2.concesionaria.persistencia.AlmacenConcesionaria;

import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Suite de pruebas del trabajo integrador, sin dependencias externas.
 *
 * <p>Se ejecuta con {@code java} puro porque la cátedra no exige Maven ni JUnit. Cada caso
 * llama a los métodos públicos reales —los mismos que usa la consola— y comprueba efectos
 * observables: precios, estados, colecciones, mensajes de excepción y controles de entrada.</p>
 *
 * <p>Cada prueba se registra como una clase anónima que implementa la interfaz {@link Caso}:
 * así el mismo archivo se lee sin conocer lambdas ni referencias de método.</p>
 *
 * <p>El programa termina con código 0 si todo pasa y 1 si alguna prueba falla, lo que permite
 * usarlo en un script de compilación.</p>
 *
 * @author Cátedra Programación II
 * @version 2.0
 */
public final class PruebasConcesionaria {

    private static int ejecutadas;
    private static int fallidas;

    private PruebasConcesionaria() {
    }

    /**
     * Ejecuta todas las pruebas.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        correr("Un 0 km suma 3 % de gastos de entrega", new Caso() {
            @Override
            public void ejecutar() {
                precioCeroKm();
            }
        });
        correr("Un usado aplica depreciación por años y kilómetros", new Caso() {
            @Override
            public void ejecutar() {
                precioUsado();
            }
        });
        correr("La depreciación nunca supera el tope del tipo", new Caso() {
            @Override
            public void ejecutar() {
                topeDepreciacion();
            }
        });
        correr("Un 0 km con kilómetros es rechazado", new Caso() {
            @Override
            public void ejecutar() {
                nuevoConKilometros();
            }
        });
        correr("Un usado sin kilometraje es rechazado", new Caso() {
            @Override
            public void ejecutar() {
                usadoSinKilometros();
            }
        });
        correr("Un año fuera de rango es rechazado", new Caso() {
            @Override
            public void ejecutar() {
                anioFueraDeRango();
            }
        });
        correr("Un usado necesita dominio válido", new Caso() {
            @Override
            public void ejecutar() {
                dominioObligatorioYFormato();
            }
        });
        correr("El dominio no puede repetirse", new Caso() {
            @Override
            public void ejecutar() {
                dominioDuplicado();
            }
        });
        correr("Buscar un código inexistente lanza excepción propia", new Caso() {
            @Override
            public void ejecutar() {
                codigoInexistente();
            }
        });
        correr("Una venta cambia el estado y se guarda en el historial", new Caso() {
            @Override
            public void ejecutar() {
                ventaExitosa();
            }
        });
        correr("No se puede vender dos veces la misma unidad", new Caso() {
            @Override
            public void ejecutar() {
                ventaDuplicada();
            }
        });
        correr("La forma de pago ajusta el total", new Caso() {
            @Override
            public void ejecutar() {
                totalFinanciado();
            }
        });
        correr("No se elimina una unidad vendida", new Caso() {
            @Override
            public void ejecutar() {
                eliminarVendido();
            }
        });
        correr("equals y hashCode usan el código interno", new Caso() {
            @Override
            public void ejecutar() {
                igualdadPorCodigo();
            }
        });
        correr("El orden natural es por precio de venta", new Caso() {
            @Override
            public void ejecutar() {
                ordenPorPrecio();
            }
        });
        correr("Los filtros combinan marca y condición", new Caso() {
            @Override
            public void ejecutar() {
                filtrosCombinados();
            }
        });
        correr("El reporte calcula totales y valor de stock", new Caso() {
            @Override
            public void ejecutar() {
                reporteInventario();
            }
        });
        correr("El listado devuelto es inmutable", new Caso() {
            @Override
            public void ejecutar() {
                listadoInmutable();
            }
        });
        correr("Los datos de ejemplo cargan 12 unidades y 2 ventas", new Caso() {
            @Override
            public void ejecutar() {
                datosDemo();
            }
        });
        correr("La entrada repite la pregunta ante un dato inválido", new Caso() {
            @Override
            public void ejecutar() throws Exception {
                entradaReintenta();
            }
        });
        correr("La entrada acepta coma decimal y separador de miles", new Caso() {
            @Override
            public void ejecutar() throws Exception {
                entradaImportes();
            }
        });
        correr("La entrada cancela con asterisco", new Caso() {
            @Override
            public void ejecutar() throws Exception {
                entradaCancelar();
            }
        });
        correr("Los argumentos de color mandan sobre la detección automática", new Caso() {
            @Override
            public void ejecutar() {
                opcionesDeColor();
            }
        });
        correr("El estado se guarda y se recupera completo desde disco", new Caso() {
            @Override
            public void ejecutar() throws Exception {
                idaYVueltaPersistencia();
            }
        });
        correr("Un archivo con una línea corrupta se informa con excepción propia", new Caso() {
            @Override
            public void ejecutar() {
                lineaCorrupta();
            }
        });

        System.out.println();
        System.out.printf("Pruebas ejecutadas: %d · fallidas: %d%n", ejecutadas, fallidas);
        if (fallidas > 0) {
            System.out.println("RESULTADO: FALLA");
            System.exit(1);
        }
        System.out.println("RESULTADO: TODO OK");
    }

    // ------------------------------------------------------------------
    // Casos
    // ------------------------------------------------------------------

    private static void precioCeroKm() {
        Automovil auto = new Automovil(Marca.FIAT, "Cronos", 2026, Color.ROJO,
                10_000_000.0, Condicion.NUEVO, 0, null,
                TipoCarroceria.SEDAN, 4);
        casi(10_300_000.0, auto.calcularPrecioVenta(), 0.001,
                "10.000.000 más 3 % de gastos de entrega");
        igual(0.0, auto.getPorcentajeDepreciacion(), "un 0 km no se deprecia");
    }

    private static void precioUsado() {
        Automovil auto = corollaUsado();
        // 4 años * 6 % + 45.000 km * 0,25 %/10.000 km = 25,125 %
        casi(0.25125, auto.getPorcentajeDepreciacion(), 0.00001, "depreciación esperada");
        casi(11_231_250.0, auto.calcularPrecioVenta(), 0.001, "precio de venta del usado");
    }

    private static void topeDepreciacion() {
        Motocicleta moto = new Motocicleta(Marca.HONDA, "CG 150", 2010, Color.NEGRO,
                10_000_000.0, Condicion.USADO, 500_000, "AAA111",
                TipoMotocicleta.TRABAJO, 150);
        casi(0.55, moto.getPorcentajeDepreciacion(), 0.00001, "tope de 55 % para motos");
        casi(4_500_000.0, moto.calcularPrecioVenta(), 0.001, "precio con depreciación topada");
    }

    private static void nuevoConKilometros() {
        final Automovil auto = new Automovil(Marca.FIAT, "Cronos", 2026, Color.ROJO,
                10_000_000.0, Condicion.NUEVO, 500, null, TipoCarroceria.SEDAN, 4);
        DatosInvalidosException error = esperar(DatosInvalidosException.class, new Caso() {
            @Override
            public void ejecutar() throws Exception {
                concesionariaVacia().registrar(auto);
            }
        });
        igual("Kilometraje", error.getCampo(), "campo señalado por la excepción");
    }

    private static void usadoSinKilometros() {
        final Automovil auto = new Automovil(Marca.FIAT, "Cronos", 2022, Color.ROJO,
                10_000_000.0, Condicion.USADO, 0, "AB123CD", TipoCarroceria.SEDAN, 4);
        esperar(DatosInvalidosException.class, new Caso() {
            @Override
            public void ejecutar() throws Exception {
                concesionariaVacia().registrar(auto);
            }
        });
    }

    private static void anioFueraDeRango() {
        final Automovil auto = new Automovil(Marca.FIAT, "Cronos", 1970, Color.ROJO,
                10_000_000.0, Condicion.USADO, 1000, "AB123CD", TipoCarroceria.SEDAN, 4);
        DatosInvalidosException error = esperar(DatosInvalidosException.class, new Caso() {
            @Override
            public void ejecutar() throws Exception {
                concesionariaVacia().registrar(auto);
            }
        });
        igual("Año", error.getCampo(), "campo señalado");
    }

    private static void dominioObligatorioYFormato() {
        final Automovil sinDominio = new Automovil(Marca.FIAT, "Cronos", 2022, Color.ROJO,
                10_000_000.0, Condicion.USADO, 1000, null, TipoCarroceria.SEDAN, 4);
        esperar(DatosInvalidosException.class, new Caso() {
            @Override
            public void ejecutar() throws Exception {
                concesionariaVacia().registrar(sinDominio);
            }
        });

        final Automovil malFormado = new Automovil(Marca.FIAT, "Cronos", 2022, Color.ROJO,
                10_000_000.0, Condicion.USADO, 1000, "123ABC", TipoCarroceria.SEDAN, 4);
        esperar(DatosInvalidosException.class, new Caso() {
            @Override
            public void ejecutar() throws Exception {
                concesionariaVacia().registrar(malFormado);
            }
        });

        Concesionaria concesionaria = concesionariaVacia();
        Automovil conFormatoViejo = new Automovil(Marca.FIAT, "Cronos", 2022, Color.ROJO,
                10_000_000.0, Condicion.USADO, 1000, "abc-123", TipoCarroceria.SEDAN, 4);
        try {
            concesionaria.registrar(conFormatoViejo);
        } catch (Exception excepcion) {
            throw new AssertionError("El dominio ABC-123 debería normalizarse y aceptarse", excepcion);
        }
        igual("ABC123", conFormatoViejo.getDominio(), "dominio normalizado");
    }

    private static void dominioDuplicado() {
        final Concesionaria concesionaria = concesionariaVacia();
        try {
            concesionaria.registrar(corollaUsado());
        } catch (Exception excepcion) {
            throw new AssertionError("El primer alta no debería fallar", excepcion);
        }
        final Automovil repetido = corollaUsado();
        repetido.setModelo("Corolla repetido");
        VehiculoDuplicadoException error = esperar(VehiculoDuplicadoException.class, new Caso() {
            @Override
            public void ejecutar() throws Exception {
                concesionaria.registrar(repetido);
            }
        });
        igual("AB123CD", error.getDominio(), "dominio informado en el error");
        igual(1, concesionaria.cantidadVehiculos(), "el duplicado no se agrega");
    }

    private static void codigoInexistente() {
        VehiculoNoEncontradoException error = esperar(VehiculoNoEncontradoException.class, new Caso() {
            @Override
            public void ejecutar() throws Exception {
                concesionariaVacia().buscarPorCodigo("AUT-9999");
            }
        });
        igual("AUT-9999", error.getValor(), "código buscado");
    }

    private static void ventaExitosa() {
        Concesionaria concesionaria = concesionariaVacia();
        Vehiculo auto = registrar(concesionaria, corollaUsado());
        try {
            Venta venta = concesionaria.registrarVenta(auto.getCodigo(),
                    new Cliente("Ana Gómez", "31222333"), FormaDePago.EFECTIVO);
            igual(1, concesionaria.getVentas().size(), "venta guardada");
            igual(EstadoComercial.VENDIDO, auto.getEstadoComercial(), "unidad marcada como vendida");
            casi(auto.calcularPrecioVenta(), venta.getTotal(), 0.001, "efectivo no ajusta el total");
            igual(auto.getCodigo(), venta.getCodigoVehiculo(), "código copiado al comprobante");
        } catch (Exception excepcion) {
            throw new AssertionError("La venta debería concretarse", excepcion);
        }
    }

    private static void ventaDuplicada() {
        final Concesionaria concesionaria = concesionariaVacia();
        final Vehiculo auto = registrar(concesionaria, corollaUsado());
        try {
            concesionaria.registrarVenta(auto.getCodigo(),
                    new Cliente("Ana Gómez", "31222333"), FormaDePago.EFECTIVO);
        } catch (Exception excepcion) {
            throw new AssertionError("La primera venta debería concretarse", excepcion);
        }
        esperar(VehiculoNoDisponibleException.class, new Caso() {
            @Override
            public void ejecutar() throws Exception {
                concesionaria.registrarVenta(auto.getCodigo(),
                        new Cliente("Luis Díaz", "29999888"), FormaDePago.EFECTIVO);
            }
        });
        igual(1, concesionaria.getVentas().size(), "no se duplica el comprobante");
    }

    private static void totalFinanciado() {
        double precio = 10_000_000.0;
        casi(11_500_000.0, FormaDePago.FINANCIADO.calcularTotal(precio), 0.001,
                "15 % de recargo por financiación");
        casi(9_500_000.0, FormaDePago.TRANSFERENCIA.calcularTotal(precio), 0.001,
                "5 % de descuento por transferencia");
    }

    private static void eliminarVendido() {
        final Concesionaria concesionaria = concesionariaVacia();
        final Vehiculo auto = registrar(concesionaria, corollaUsado());
        try {
            concesionaria.registrarVenta(auto.getCodigo(),
                    new Cliente("Ana Gómez", "31222333"), FormaDePago.EFECTIVO);
        } catch (Exception excepcion) {
            throw new AssertionError("La venta debería concretarse", excepcion);
        }
        esperar(OperacionNoPermitidaException.class, new Caso() {
            @Override
            public void ejecutar() throws Exception {
                concesionaria.eliminar(auto.getCodigo());
            }
        });
        igual(1, concesionaria.cantidadVehiculos(), "la unidad sigue en el catálogo");
    }

    private static void igualdadPorCodigo() {
        Automovil uno = corollaUsado();
        uno.setCodigo("AUT-0001");
        Automovil dos = corollaUsado();
        dos.setCodigo("AUT-0001");
        dos.setColor(Color.ROJO);
        afirmar(uno.equals(dos), "mismo código implica igualdad");
        igual(uno.hashCode(), dos.hashCode(), "hashCode coherente");
        afirmar(!uno.equals(null), "no es igual a null");
        Automovil tres = corollaUsado();
        tres.setCodigo("AUT-0002");
        afirmar(!uno.equals(tres), "otro código implica desigualdad");
    }

    private static void ordenPorPrecio() {
        Automovil barato = autoNuevo("Cronos", 8_000_000.0);
        Automovil caro = autoNuevo("Corolla", 20_000_000.0);
        afirmar(barato.compareTo(caro) < 0, "el barato va primero");
        afirmar(caro.compareTo(barato) > 0, "el caro va después");
    }

    private static void filtrosCombinados() {
        Concesionaria concesionaria = concesionariaVacia();
        registrar(concesionaria, corollaUsado());
        registrar(concesionaria, autoNuevo("Cronos", 10_000_000.0));
        registrar(concesionaria, new Camioneta(Marca.FORD, "Ranger", 2023, Color.NEGRO,
                30_000_000.0, Condicion.USADO, 20_000, "ZZ999ZZ",
                TipoCarroceria.PICKUP, 1_000.0, Boolean.TRUE));

        List<Vehiculo> toyotaUsados = concesionaria.filtrar(new FiltroVehiculo()
                .conMarca(Marca.TOYOTA)
                .conCondicion(Condicion.USADO));
        igual(1, toyotaUsados.size(), "solo el Corolla cumple ambos filtros");

        List<Vehiculo> camionetas = concesionaria.filtrar(new FiltroVehiculo()
                .conTipo(Camioneta.class));
        igual(1, camionetas.size(), "solo la Ranger es camioneta");

        List<Vehiculo> porTexto = concesionaria.filtrar(new FiltroVehiculo().conTexto("corolla"));
        igual(1, porTexto.size(), "la búsqueda por texto ignora mayúsculas");
    }

    private static void reporteInventario() {
        Concesionaria concesionaria = concesionariaVacia();
        Vehiculo usado = registrar(concesionaria, corollaUsado());
        Vehiculo nuevo = registrar(concesionaria, autoNuevo("Cronos", 10_000_000.0));
        registrar(concesionaria, new Camioneta(Marca.FORD, "Ranger", 2023, Color.NEGRO,
                30_000_000.0, Condicion.USADO, 20_000, "ZZ999ZZ",
                TipoCarroceria.PICKUP, 1_000.0, Boolean.TRUE));
        try {
            concesionaria.reservar(nuevo.getCodigo());
        } catch (Exception excepcion) {
            throw new AssertionError("La reserva debería funcionar", excepcion);
        }

        ReporteInventario reporte = concesionaria.generarReporte();
        igual(3, reporte.getTotalVehiculos(), "total de unidades");
        igual(2, reporte.getDisponibles(), "disponibles tras reservar");
        igual(1, reporte.getReservados(), "reservadas");
        igual(0, reporte.getVendidos(), "vendidas");
        casi(usado.calcularPrecioVenta() + 30_000_000.0 * (1 - 0.045 * 3 - 0.0015 * 2)
                        + 0.0, reporte.getValorInventarioDisponible(), 1.0,
                "valor del stock disponible");
        igual(1, reporte.getPorTipo().get("Camioneta"), "conteo de camionetas");
        igual(2, reporte.getPorTipo().get("Automóvil"), "conteo de automóviles");
        afirmar(reporte.getMasCaro() != null, "hay una unidad más cara");
        afirmar(reporte.getMasBarato() != null, "hay una unidad más barata");
    }

    private static void listadoInmutable() {
        Concesionaria concesionaria = concesionariaVacia();
        registrar(concesionaria, corollaUsado());
        List<Vehiculo> listado = concesionaria.listar();
        try {
            listado.add(autoNuevo("Intruso", 1_000_000.0));
            throw new AssertionError("La lista devuelta debería ser inmutable");
        } catch (UnsupportedOperationException esperada) {
            // Comportamiento correcto.
        }
    }

    private static void datosDemo() {
        Concesionaria concesionaria = concesionariaVacia();
        DatosDemo.cargar(concesionaria);
        igual(12, concesionaria.cantidadVehiculos(), "unidades de ejemplo");
        igual(2, concesionaria.getVentas().size(), "ventas de ejemplo");
        igual(1, concesionaria.generarReporte().getReservados(), "una unidad reservada");
        try {
            igual(EstadoComercial.RESERVADO,
                    concesionaria.buscarPorCodigo("CAM-0001").getEstadoComercial(),
                    "la Ranger queda reservada");
            igual(EstadoComercial.VENDIDO,
                    concesionaria.buscarPorCodigo("AUT-0002").getEstadoComercial(),
                    "el Gol queda vendido");
        } catch (VehiculoNoEncontradoException excepcion) {
            throw new AssertionError("Los códigos de ejemplo deberían existir", excepcion);
        }
    }

    private static void entradaReintenta() throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(buffer, true, "UTF-8");
        try (Scanner scanner = new Scanner("abc\n5\n");
             EntradaConsola entrada = new EntradaConsola(scanner, salida, false)) {
            int valor = entrada.leerEntero("Cantidad", 1, 10);
            igual(5, valor, "el segundo intento es válido");
        } catch (OperacionCanceladaException excepcion) {
            throw new AssertionError("No debería cancelarse", excepcion);
        }
        String texto = buffer.toString("UTF-8");
        afirmar(texto.contains("no es un número entero válido"),
                "se informa el error del primer intento");
    }

    private static void entradaImportes() throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(buffer, true, "UTF-8");
        try (Scanner scanner = new Scanner("15.000.000,50\n");
             EntradaConsola entrada = new EntradaConsola(scanner, salida, false)) {
            double valor = entrada.leerDecimal("Precio", 1, 100_000_000);
            casi(15_000_000.50, valor, 0.001, "coma decimal y punto de miles");
        } catch (OperacionCanceladaException excepcion) {
            throw new AssertionError("No debería cancelarse", excepcion);
        }

        try (Scanner scanner = new Scanner("1500000.50\n");
             EntradaConsola entrada = new EntradaConsola(scanner, salida, false)) {
            double valor = entrada.leerDecimal("Precio", 1, 100_000_000);
            casi(1_500_000.50, valor, 0.001, "punto como separador decimal");
        } catch (OperacionCanceladaException excepcion) {
            throw new AssertionError("No debería cancelarse", excepcion);
        }
    }

    private static void entradaCancelar() throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(buffer, true, "UTF-8");
        final EntradaConsola entrada = new EntradaConsola(new Scanner("*\n"), salida, false);
        try {
            esperar(OperacionCanceladaException.class, new Caso() {
                @Override
                public void ejecutar() throws Exception {
                    entrada.leerTexto("Modelo");
                }
            });
        } finally {
            entrada.close();
        }
    }

    private static void opcionesDeColor() {
        afirmar(!Aplicacion.resolverColores(new String[]{"--sin-color"}),
                "--sin-color desactiva el color");
        afirmar(Aplicacion.resolverColores(new String[]{"--color"}),
                "--color lo activa aunque la terminal no lo detecte");
        afirmar(!Aplicacion.resolverColores(new String[]{"--color", "--sin-color"}),
                "si se piden los dos, gana el texto limpio");
        afirmar(Aplicacion.resolverColores(new String[]{"--sin-demo", "--color"}),
                "--sin-demo no interfiere con la opción de color");
    }

    private static void idaYVueltaPersistencia() throws Exception {
        File carpeta = carpetaTemporal("concesionaria-persistencia");
        try {
            AlmacenConcesionaria almacen = new AlmacenConcesionaria(carpeta);
            afirmar(!almacen.getArchivoVehiculos().exists(),
                    "una carpeta nueva no tiene datos guardados");

            Concesionaria original = concesionariaVacia();
            DatosDemo.cargar(original);
            try {
                almacen.guardar(original);
            } catch (ErrorPersistenciaException excepcion) {
                throw new AssertionError("El guardado debería funcionar", excepcion);
            }
            afirmar(almacen.getArchivoVehiculos().exists(), "se crea el archivo de vehículos");
            afirmar(almacen.getArchivoVentas().exists(), "se crea el archivo de ventas");

            Concesionaria recuperada = concesionariaVacia();
            try {
                almacen.cargar(recuperada);
            } catch (Exception excepcion) {
                throw new AssertionError("La carga debería funcionar", excepcion);
            }
            igual(12, recuperada.cantidadVehiculos(), "se recuperan las 12 unidades");
            igual(2, recuperada.getVentas().size(), "se recuperan las 2 ventas");
            igual(12, recuperada.listar().size(), "el listado coincide con el guardado");
            igual(EstadoComercial.RESERVADO,
                    recuperada.buscarPorCodigo("CAM-0001").getEstadoComercial(),
                    "la reserva se conserva");
            igual(EstadoComercial.VENDIDO,
                    recuperada.buscarPorCodigo("AUT-0002").getEstadoComercial(),
                    "la venta se conserva");

            Venta antes = original.getVentas().get(0);
            Venta despues = recuperada.getVentas().get(0);
            igual(antes.getNumero(), despues.getNumero(), "el número de comprobante se conserva");
            igual(antes.getCodigoVehiculo(), despues.getCodigoVehiculo(), "el código vendido se conserva");
            igual(antes.getDescripcionVehiculo(), despues.getDescripcionVehiculo(),
                    "la descripción histórica se conserva");
            casi(antes.getPrecioVenta(), despues.getPrecioVenta(), 0.001, "el precio de venta se conserva");
            casi(antes.getTotal(), despues.getTotal(), 0.001, "el total abonado se conserva");
            igual(antes.getFecha(), despues.getFecha(), "la fecha de la venta se conserva");
            igual(antes.getComprador().getDocumento(), despues.getComprador().getDocumento(),
                    "el comprador se conserva");

            Vehiculo nuevo = registrar(recuperada, autoNuevo("Nuevo tras reinicio", 12_000_000.0));
            igual("AUT-0007", nuevo.getCodigo(), "la numeración continúa después de restaurar");
        } finally {
            borrarCarpeta(carpeta);
        }
    }

    private static void lineaCorrupta() {
        File carpeta = carpetaTemporal("concesionaria-corrupta");
        try {
            escribirArchivo(new File(carpeta, "vehiculos.txt"),
                    "# archivo de prueba\nesto|no|es|un|vehiculo\n");
            final AlmacenConcesionaria almacen = new AlmacenConcesionaria(carpeta);
            final Concesionaria concesionaria = concesionariaVacia();
            ErrorPersistenciaException excepcion = esperar(ErrorPersistenciaException.class, new Caso() {
                @Override
                public void ejecutar() throws Exception {
                    almacen.cargar(concesionaria);
                }
            });
            afirmar(excepcion.getMessage().contains("línea inválida"),
                    "el mensaje explica que hay una línea inválida");
            igual(0, concesionaria.cantidadVehiculos(),
                    "el catálogo no queda a medio cargar");
        } finally {
            borrarCarpeta(carpeta);
        }
    }

    // ------------------------------------------------------------------
    // Archivos temporales
    // ------------------------------------------------------------------

    /**
     * Crea una carpeta temporal para las pruebas de persistencia.
     */
    private static File carpetaTemporal(String nombre) {
        File carpeta = new File(System.getProperty("java.io.tmpdir"),
                nombre + "-" + System.nanoTime());
        carpeta.mkdirs();
        return carpeta;
    }

    /**
     * Escribe un archivo de texto de prueba.
     */
    private static void escribirArchivo(File archivo, String contenido) {
        BufferedWriter escritor = null;
        try {
            escritor = new BufferedWriter(new FileWriter(archivo));
            escritor.write(contenido);
        } catch (IOException excepcion) {
            throw new AssertionError("No se pudo preparar el archivo de prueba", excepcion);
        } finally {
            if (escritor != null) {
                try {
                    escritor.close();
                } catch (IOException excepcion) {
                    // Si no se puede cerrar, el contenido ya se escribió.
                }
            }
        }
    }

    /**
     * Borra una carpeta y todo lo que contiene.
     */
    private static void borrarCarpeta(File carpeta) {
        if (carpeta == null || !carpeta.exists()) {
            return;
        }
        File[] hijos = carpeta.listFiles();
        if (hijos != null) {
            for (int i = 0; i < hijos.length; i++) {
                if (hijos[i].isDirectory()) {
                    borrarCarpeta(hijos[i]);
                } else {
                    hijos[i].delete();
                }
            }
        }
        carpeta.delete();
    }

    // ------------------------------------------------------------------
    // Infraestructura
    // ------------------------------------------------------------------

    private static void correr(String nombre, Caso caso) {
        ejecutadas++;
        try {
            caso.ejecutar();
            System.out.println("[ OK ]   " + nombre);
        } catch (Throwable fallo) {
            fallidas++;
            System.out.println("[FALLA]  " + nombre);
            System.out.println("         " + fallo.getMessage());
        }
    }

    private static void afirmar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("Se esperaba que fuera verdadero: " + mensaje);
        }
    }

    private static void igual(Object esperado, Object real, String mensaje) {
        if (esperado == null ? real != null : !esperado.equals(real)) {
            throw new AssertionError(mensaje + " (esperado: " + esperado + ", real: " + real + ")");
        }
    }

    private static void casi(double esperado, double real, double tolerancia, String mensaje) {
        if (Math.abs(esperado - real) > tolerancia) {
            throw new AssertionError(mensaje + " (esperado: " + esperado + ", real: " + real + ")");
        }
    }

    private static <T extends Throwable> T esperar(Class<T> tipo, Caso caso) {
        try {
            caso.ejecutar();
        } catch (Throwable lanzada) {
            if (tipo.isInstance(lanzada)) {
                return tipo.cast(lanzada);
            }
            throw new AssertionError("Se esperaba " + tipo.getSimpleName()
                    + " pero se lanzó " + lanzada.getClass().getSimpleName()
                    + ": " + lanzada.getMessage(), lanzada);
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName()
                + " y no se lanzó ninguna excepción");
    }

    private static Concesionaria concesionariaVacia() {
        return new Concesionaria("Concesionaria de prueba");
    }

    private static Vehiculo registrar(Concesionaria concesionaria, Vehiculo vehiculo) {
        try {
            return concesionaria.registrar(vehiculo);
        } catch (Exception excepcion) {
            throw new AssertionError("El alta de prueba falló: " + excepcion.getMessage(), excepcion);
        }
    }

    private static Automovil corollaUsado() {
        return new Automovil(Marca.TOYOTA, "Corolla", 2022, Color.GRIS_PLATA,
                15_000_000.0, Condicion.USADO, 45_000, "AB123CD",
                TipoCarroceria.SEDAN, 4);
    }

    private static Automovil autoNuevo(String modelo, double precio) {
        return new Automovil(Marca.FIAT, modelo, 2026, Color.BLANCO,
                precio, Condicion.NUEVO, 0, null, TipoCarroceria.SEDAN, 4);
    }

    /**
     * Caso de prueba ejecutable: una interfaz con un solo método, igual que un botón con un
     * único "hacer". Cada prueba del archivo la implementa con una clase anónima.
     */
    private interface Caso {

        /**
         * Ejecuta el caso.
         *
         * @throws Exception cualquier fallo
         */
        void ejecutar() throws Exception;
    }
}

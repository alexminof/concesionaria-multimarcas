package ar.edu.tecnicatura.prog2.concesionaria;

import ar.edu.tecnicatura.prog2.concesionaria.consola.EntradaConsola;
import ar.edu.tecnicatura.prog2.concesionaria.consola.MenuPrincipal;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.ConcesionariaException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.ErrorPersistenciaException;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.Concesionaria;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.DatosDemo;
import ar.edu.tecnicatura.prog2.concesionaria.persistencia.AlmacenConcesionaria;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.io.File;
import java.util.Scanner;

/**
 * Punto de entrada de la aplicación de consola.
 *
 * <p>Arma las cuatro piezas del sistema —entrada/salida, almacenamiento, negocio y menú— y
 * arranca el bucle principal. También se ocupa de que la salida use UTF-8, para que los acentos
 * y símbolos se vean bien en terminales modernas (Windows Terminal, PowerShell 7, Linux o
 * macOS).</p>
 *
 * <p><strong>Arranque con persistencia:</strong> al iniciar se leen la carpeta {@code datos/}. Si
 * el catálogo guardado tiene unidades, se trabaja con él tal cual estaba al cerrar la última
 * sesión. Si está vacío (primera ejecución), se cargan los doce vehículos de ejemplo (salvo que
 * se pida {@code --sin-demo}) y se guardan de inmediato, para que el archivo exista desde el
 * primer arranque.</p>
 *
 * <p>Argumentos opcionales:</p>
 * <ul>
 *   <li>{@code --sin-demo}: no carga los datos de ejemplo.</li>
 *   <li>{@code --sin-persistencia}: trabaja solo en memoria, sin leer ni escribir archivos.</li>
 *   <li>{@code --color} / {@code --sin-color}: fuerza o desactiva el color.</li>
 * </ul>
 *
 * @author Cátedra Programación II
 * @version 2.0
 */
public final class Aplicacion {

    /** Versión mostrada en la bienvenida y el menú. */
    public static final String VERSION = "2.0.0";

    private Aplicacion() {
        // Clase de arranque: no se instancia.
    }

    /**
     * Inicia la aplicación.
     *
     * @param args argumentos de línea de comandos, todos opcionales
     */
    public static void main(String[] args) {
        PrintStream salida;
        Scanner scanner;
        try {
            // Se fuerza UTF-8 para que acentos y símbolos se vean bien en cualquier terminal.
            salida = new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8");
            scanner = new Scanner(new InputStreamReader(System.in, "UTF-8"));
        } catch (UnsupportedEncodingException excepcion) {
            System.out.println("No se pudo preparar la consola en UTF-8.");
            return;
        }

        try (EntradaConsola entrada = new EntradaConsola(scanner, salida, resolverColores(args))) {
            Concesionaria concesionaria = new Concesionaria("Concesionaria Multimarcas del Sur");
            entrada.titulo("Bienvenido");
            entrada.info("Trabajo Final Integrador · Programación II · versión " + VERSION);

            AlmacenConcesionaria almacen = crearAlmacen(args, entrada);
            boolean cargado = cargarEstadoGuardado(almacen, concesionaria, entrada);
            if (!cargado) {
                iniciarCatalogo(almacen, concesionaria, entrada, args);
            }

            new MenuPrincipal(concesionaria, entrada, almacen).iniciar();
        } catch (RuntimeException excepcion) {
            salida.println("No se pudo iniciar la aplicación: " + excepcion.getMessage());
        }
    }

    /**
     * Crea el almacén de datos según los argumentos.
     *
     * @param args   argumentos de línea de comandos
     * @param entrada consola para informar el modo
     * @return almacén configurado, o {@code null} si la persistencia está desactivada
     */
    private static AlmacenConcesionaria crearAlmacen(String[] args, EntradaConsola entrada) {
        if (tieneArgumento(args, "--sin-persistencia")) {
            entrada.aviso("Persistencia desactivada: los cambios se pierden al cerrar.");
            return null;
        }
        return new AlmacenConcesionaria(new File(AlmacenConcesionaria.CARPETA_POR_DEFECTO));
    }

    /**
     * Indica si un argumento de línea de comandos está presente, sin distinguir mayúsculas.
     *
     * @param args    argumentos recibidos
     * @param buscado argumento buscado
     * @return {@code true} si aparece
     */
    private static boolean tieneArgumento(String[] args, String buscado) {
        for (String argumento : args) {
            if (argumento.equalsIgnoreCase(buscado)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Intenta cargar el estado guardado.
     *
     * <p>Si los archivos no existían, la concesionaria queda vacía y el método devuelve
     * {@code false}: en ese caso el programa arranca con los datos de ejemplo.</p>
     *
     * @return {@code true} si se recuperó un catálogo con unidades
     */
    private static boolean cargarEstadoGuardado(AlmacenConcesionaria almacen,
                                                Concesionaria concesionaria,
                                                EntradaConsola entrada) {
        if (almacen == null) {
            return false;
        }
        try {
            almacen.cargar(concesionaria);
        } catch (ErrorPersistenciaException excepcion) {
            entrada.error("No se pudieron leer los datos guardados: " + excepcion.getMessage());
            entrada.info("El archivo se deja intacto para revisarlo; se arranca con datos nuevos.");
            return false;
        } catch (ConcesionariaException excepcion) {
            entrada.error("Los datos guardados no son válidos: " + excepcion.getMessage());
            entrada.info("Se arranca con datos nuevos; el archivo anterior queda como estaba.");
            return false;
        }
        if (concesionaria.estaVacio()) {
            return false;
        }
        entrada.exito("Datos recuperados de " + almacen.getCarpeta() + ": "
                + concesionaria.cantidadVehiculos() + " unidades y "
                + concesionaria.getVentas().size() + " ventas.");
        return true;
    }

    /**
     * Arranca con datos de ejemplo o con el catálogo vacío, y guarda el estado inicial.
     */
    private static void iniciarCatalogo(AlmacenConcesionaria almacen, Concesionaria concesionaria,
                                        EntradaConsola entrada, String[] args) {
        boolean cargarDemo = !tieneArgumento(args, "--sin-demo");
        if (cargarDemo) {
            DatosDemo.cargar(concesionaria);
            entrada.info("Catálogo de ejemplo cargado: " + concesionaria.cantidadVehiculos()
                    + " unidades y " + concesionaria.getVentas().size() + " ventas.");
            entrada.info("La opción 9 del menú vuelve a cargarlo cuando lo necesite.");
        } else {
            entrada.info("Inicio sin datos de ejemplo: el catálogo está vacío.");
        }
        if (almacen != null) {
            try {
                almacen.guardar(concesionaria);
                entrada.info("Estado guardado en " + almacen.getCarpeta() + ".");
            } catch (ErrorPersistenciaException excepcion) {
                entrada.error("No se pudo guardar el estado inicial: " + excepcion.getMessage());
            }
        }
    }

    /**
     * Resuelve si la sesión usa colores: los argumentos mandan sobre la detección automática.
     *
     * <p>Si se piden las dos cosas, gana {@code --sin-color}: es más seguro quedarse con texto
     * limpio que llenar la pantalla de códigos cuando la terminal no los interpreta.</p>
     *
     * @param args argumentos de línea de comandos
     * @return {@code true} si corresponde emitir secuencias ANSI
     */
    static boolean resolverColores(String[] args) {
        for (String argumento : args) {
            if ("--sin-color".equalsIgnoreCase(argumento)) {
                return false;
            }
        }
        for (String argumento : args) {
            if ("--color".equalsIgnoreCase(argumento)) {
                return true;
            }
        }
        return EntradaConsola.detectarColores();
    }
}

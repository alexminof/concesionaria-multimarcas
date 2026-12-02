package ar.edu.tecnicatura.prog2.concesionaria.consola;

import ar.edu.tecnicatura.prog2.concesionaria.excepciones.OperacionCanceladaException;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Etiquetable;

import java.io.PrintStream;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Wrapper de entrada y salida por consola.
 *
 * <p><strong>Wrapper:</strong> envuelve un {@link Scanner} y un {@link PrintStream} detrás de
 * una API pensada para la aplicación ({@code leerEntero}, {@code leerSiNo},
 * {@code elegirOpcion}). Ningún menú manipula el {@code Scanner} directamente: si mañana se
 * cambia la entrada (por ejemplo, a una interfaz gráfica o a un archivo), se reemplaza esta
 * clase y el resto del sistema queda igual.</p>
 *
 * <p><strong>Controles de data-entry:</strong> los métodos numéricos repiten la pregunta
 * hasta obtener un valor dentro del rango, informan el error con el texto tipeado y aceptan
 * coma o punto como separador decimal. El operador puede escribir {@code *} para cancelar la
 * operación en curso ({@link OperacionCanceladaException}).</p>
 *
 * <p><strong>Colores:</strong> las secuencias ANSI solo se emiten cuando la consola las
 * interpreta. La consola clásica de Windows (por ejemplo, al abrir {@code cmd.exe}) muestra
 * los códigos como texto raro ({@code ←[36m}), así que ahí se desactivan solas. Se activan en
 * Windows Terminal, VS Code y demás terminales que anuncian soporte, y se pueden forzar con
 * {@code --color} / {@code --sin-color} o con la variable de entorno {@code CONSOLA_COLOR=1|0}.
 * La variable estándar {@code NO_COLOR} también los desactiva.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class EntradaConsola implements AutoCloseable {

    /** Texto que el operador escribe para cancelar la operación en curso. */
    public static final String CANCELAR = "*";

    /** Variable de entorno para forzar los colores ({@code 1}) o desactivarlos ({@code 0}). */
    public static final String VARIABLE_COLOR = "CONSOLA_COLOR";

    private static final String RESET = "\u001B[0m";
    private static final String NEGRITA = "\u001B[1m";
    private static final String ROJO = "\u001B[31m";
    private static final String VERDE = "\u001B[32m";
    private static final String AMARILLO = "\u001B[33m";
    private static final String CIAN = "\u001B[36m";
    private static final String GRIS = "\u001B[90m";

    private final Scanner scanner;
    private final PrintStream salida;
    private final boolean colores;
    private boolean cerrada;

    /**
     * Crea el wrapper detectando si la terminal interpreta secuencias ANSI.
     *
     * @param scanner lector de entrada
     * @param salida  flujo de salida
     */
    public EntradaConsola(Scanner scanner, PrintStream salida) {
        this(scanner, salida, detectarColores());
    }

    /**
     * Crea el wrapper forzando el uso (o no) de colores. Se usa en pruebas automatizadas.
     *
     * @param scanner lector de entrada
     * @param salida  flujo de salida
     * @param colores {@code true} para emitir secuencias ANSI
     */
    public EntradaConsola(Scanner scanner, PrintStream salida, boolean colores) {
        this.scanner = scanner;
        this.salida = salida;
        this.colores = colores;
    }

    /**
     * Decide si conviene emitir secuencias ANSI en esta terminal.
     *
     * <p>Orden de decisión: la variable {@value #VARIABLE_COLOR} manda; después
     * {@code NO_COLOR}; después se pregunta a la propia terminal. En Windows solo se confirma
     * cuando el proceso corre dentro de una terminal que interpreta ANSI (Windows Terminal,
     * VS Code, ConEmu o ANSICON); la consola clásica de {@code cmd.exe} no lo hace y por eso
     * recibe texto limpio.</p>
     *
     * @return {@code true} si la salida puede llevar colores
     */
    public static boolean detectarColores() {
        String forzado = System.getenv(VARIABLE_COLOR);
        if (forzado != null) {
            String valor = forzado.trim().toLowerCase();
            if (valor.equals("1") || valor.equals("si") || valor.equals("sí") || valor.equals("true")) {
                return true;
            }
            if (valor.equals("0") || valor.equals("no") || valor.equals("false")) {
                return false;
            }
        }
        if (System.getenv("NO_COLOR") != null) {
            return false;
        }
        if (System.console() == null) {
            return false;
        }
        String sistema = System.getProperty("os.name", "").toLowerCase();
        if (sistema.contains("win")) {
            return System.getenv("WT_SESSION") != null
                    || System.getenv("TERM_PROGRAM") != null
                    || System.getenv("ANSICON") != null
                    || "ON".equalsIgnoreCase(System.getenv("ConEmuANSI"));
        }
        String terminal = System.getenv("TERM");
        return terminal != null && !terminal.isEmpty() && !terminal.equalsIgnoreCase("dumb");
    }

    // ------------------------------------------------------------------
    // Entrada de datos
    // ------------------------------------------------------------------

    /**
     * Lee un texto obligatorio, rechazando cadenas vacías.
     *
     * @param etiqueta pregunta a mostrar
     * @return texto ingresado, sin espacios en los extremos
     * @throws OperacionCanceladaException si el operador cancela o se cierra la entrada
     */
    public String leerTexto(String etiqueta) throws OperacionCanceladaException {
        while (true) {
            String linea = leerLinea(etiqueta);
            if (!linea.isEmpty()) {
                return linea;
            }
            aviso("Este dato es obligatorio.");
        }
    }

    /**
     * Lee un texto opcional.
     *
     * @param etiqueta        pregunta a mostrar
     * @param valorPorDefecto valor que se devuelve si el operador presiona ENTER
     * @return texto ingresado o el valor por defecto
     * @throws OperacionCanceladaException si el operador cancela
     */
    public String leerTextoOpcional(String etiqueta, String valorPorDefecto)
            throws OperacionCanceladaException {
        String linea = leerLinea(etiqueta + " [ENTER = " + valorPorDefecto + "]");
        return linea.isEmpty() ? valorPorDefecto : linea;
    }

    /**
     * Lee un texto que debe tener una cantidad de caracteres dentro de un rango.
     *
     * @param etiqueta     pregunta a mostrar
     * @param minimo       cantidad mínima de caracteres
     * @param maximo       cantidad máxima de caracteres
     * @param mensajeError mensaje a mostrar cuando no cumple el largo
     * @return texto válido
     * @throws OperacionCanceladaException si el operador cancela
     */
    public String leerTextoDeLargo(String etiqueta, int minimo, int maximo, String mensajeError)
            throws OperacionCanceladaException {
        while (true) {
            String linea = leerLinea(etiqueta);
            if (linea.length() >= minimo && linea.length() <= maximo) {
                return linea;
            }
            aviso(mensajeError);
        }
    }

    /**
     * Lee un texto que debe respetar una expresión regular.
     *
     * <p>La expresión se recibe como texto (por ejemplo {@code "\\d{7,11}"} para un documento
     * de 7 a 11 dígitos) y se verifica con {@code matches}.</p>
     *
     * @param etiqueta     pregunta a mostrar
     * @param expresion    expresión regular que debe cumplir el texto
     * @param mensajeError mensaje a mostrar cuando no la cumple
     * @return texto válido
     * @throws OperacionCanceladaException si el operador cancela
     */
    public String leerTextoConFormato(String etiqueta, String expresion, String mensajeError)
            throws OperacionCanceladaException {
        while (true) {
            String linea = leerLinea(etiqueta);
            if (linea.matches(expresion)) {
                return linea;
            }
            aviso(mensajeError);
        }
    }

    /**
     * Lee un número entero dentro de un rango, repitiendo la pregunta si hace falta.
     *
     * @param etiqueta pregunta a mostrar
     * @param minimo   valor mínimo aceptado
     * @param maximo   valor máximo aceptado
     * @return entero validado
     * @throws OperacionCanceladaException si el operador cancela
     */
    public int leerEntero(String etiqueta, int minimo, int maximo) throws OperacionCanceladaException {
        while (true) {
            String texto = leerLinea(etiqueta + " (" + minimo + " a " + maximo + ")");
            try {
                Integer valor = Integer.valueOf(texto);
                if (valor < minimo || valor > maximo) {
                    aviso("Debe ingresar un número entre " + minimo + " y " + maximo + ".");
                    continue;
                }
                return valor;
            } catch (NumberFormatException excepcion) {
                aviso("'" + texto + "' no es un número entero válido.");
            }
        }
    }

    /**
     * Lee un importe decimal dentro de un rango.
     *
     * <p>Acepta tanto coma como punto como separador decimal, porque en Argentina se escribe
     * {@code 1.500.000,50} pero muchos teclados numéricos producen {@code 1500000.50}.</p>
     *
     * @param etiqueta pregunta a mostrar
     * @param minimo   valor mínimo aceptado
     * @param maximo   valor máximo aceptado
     * @return decimal validado
     * @throws OperacionCanceladaException si el operador cancela
     */
    public double leerDecimal(String etiqueta, double minimo, double maximo)
            throws OperacionCanceladaException {
        while (true) {
            String texto = leerLinea(etiqueta);
            try {
                Double valor = Double.valueOf(normalizarImporte(texto));
                if (valor < minimo || valor > maximo) {
                    aviso("Debe ingresar un importe entre " + minimo + " y " + maximo + ".");
                    continue;
                }
                return valor;
            } catch (NumberFormatException excepcion) {
                aviso("'" + texto + "' no es un importe válido. Ejemplo: 15000000 o 15.000.000,50");
            }
        }
    }

    /**
     * Lee una confirmación S/N.
     *
     * @param etiqueta pregunta a mostrar
     * @return {@code true} si el operador confirma
     * @throws OperacionCanceladaException si el operador cancela
     */
    public boolean leerSiNo(String etiqueta) throws OperacionCanceladaException {
        while (true) {
            String texto = leerLinea(etiqueta + " (S/N)").toLowerCase();
            if (texto.equals("s") || texto.equals("si") || texto.equals("sí")) {
                return true;
            }
            if (texto.equals("n") || texto.equals("no")) {
                return false;
            }
            aviso("Responda S para sí o N para no.");
        }
    }

    /**
     * Muestra una lista numerada y devuelve la opción elegida.
     *
     * <p>Cualquier enumerativo del modelo que implemente {@link Etiquetable} se puede elegir
     * con este método: la consola muestra su etiqueta sin conocer el tipo concreto.</p>
     *
     * @param titulo   encabezado de la lista
     * @param opciones valores posibles, en orden de presentación
     * @param <E>      tipo de las opciones
     * @return opción elegida por el operador
     * @throws OperacionCanceladaException si el operador cancela
     */
    public <E extends Etiquetable> E elegirOpcion(String titulo, List<E> opciones)
            throws OperacionCanceladaException {
        if (opciones == null || opciones.isEmpty()) {
            throw new IllegalArgumentException("La lista de opciones no puede estar vacía");
        }
        escribirLinea("");
        escribirLinea(estilo(titulo, NEGRITA));
        for (int i = 0; i < opciones.size(); i++) {
            escribirLinea(String.format("  %2d) %s", i + 1, opciones.get(i).getEtiqueta()));
        }
        int indice = leerEntero("Opción", 1, opciones.size());
        return opciones.get(indice - 1);
    }

    /**
     * Muestra un bloque de opciones, una por línea, con una sangría común.
     *
     * <p>Se usa para los submenús, donde las opciones no son valores de un enum. Los textos
     * llegan ya numerados para que el orden visible sea exactamente el que se escribe
     * ({@code "1) Todos"}, {@code "0) Volver"}).</p>
     *
     * @param encabezado pregunta o título del bloque
     * @param opciones   textos de cada opción, en orden de presentación
     */
    public void opciones(String encabezado, String... opciones) {
        escribirLinea("");
        escribirLinea(estilo(encabezado, NEGRITA));
        for (String opcion : opciones) {
            escribirLinea("    " + opcion);
        }
    }

    // ------------------------------------------------------------------
    // Avance y mensajes
    // ------------------------------------------------------------------

    /**
     * Espera a que el operador presione ENTER.
     */
    public void pausar() {
        escribir("Presione ENTER para continuar... ");
        try {
            if (!scanner.hasNextLine()) {
                cerrada = true;
                return;
            }
            scanner.nextLine();
        } catch (NoSuchElementException excepcion) {
            cerrada = true;
        }
    }

    /**
     * Imprime un título de sección.
     *
     * @param texto título a mostrar
     */
    public void titulo(String texto) {
        escribirLinea("");
        escribirLinea(estilo("=== " + texto.toUpperCase() + " ===", CIAN + NEGRITA));
    }

    /**
     * Imprime un mensaje informativo.
     *
     * @param texto mensaje
     */
    public void info(String texto) {
        escribirLinea(estilo(texto, GRIS));
    }

    /**
     * Imprime un mensaje de éxito.
     *
     * @param texto mensaje
     */
    public void exito(String texto) {
        escribirLinea(estilo("OK: " + texto, VERDE));
    }

    /**
     * Imprime una advertencia.
     *
     * @param texto mensaje
     */
    public void aviso(String texto) {
        escribirLinea(estilo("Aviso: " + texto, AMARILLO));
    }

    /**
     * Imprime un error de negocio.
     *
     * @param texto mensaje
     */
    public void error(String texto) {
        escribirLinea(estilo("Error: " + texto, ROJO));
    }

    /**
     * Imprime un texto tal cual, sin color.
     *
     * @param texto texto a mostrar
     */
    public void escribirLinea(String texto) {
        salida.println(texto == null ? "" : texto);
        salida.flush();
    }

    /**
     * Imprime un texto sin salto de línea.
     *
     * @param texto texto a mostrar
     */
    public void escribir(String texto) {
        salida.print(texto == null ? "" : texto);
        salida.flush();
    }

    /**
     * Indica si la entrada se cerró (fin de archivo o proceso sin más datos).
     *
     * @return {@code true} cuando no hay más líneas disponibles
     */
    public boolean estaCerrada() {
        return cerrada;
    }

    /**
     * Cierra el scanner subyacente.
     */
    @Override
    public void close() {
        scanner.close();
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    private String leerLinea(String etiqueta) throws OperacionCanceladaException {
        escribir(estilo(etiqueta + ": ", NEGRITA));
        if (!scanner.hasNextLine()) {
            cerrada = true;
            throw new OperacionCanceladaException("se cerró la entrada de datos");
        }
        try {
            String linea = scanner.nextLine().trim();
            if (CANCELAR.equals(linea)) {
                throw new OperacionCanceladaException("el operador canceló la operación");
            }
            return linea;
        } catch (NoSuchElementException excepcion) {
            cerrada = true;
            throw new OperacionCanceladaException("se cerró la entrada de datos");
        }
    }

    private String estilo(String texto, String codigo) {
        return colores ? codigo + texto + RESET : texto;
    }

    /**
     * Interpreta un importe escrito por el operador.
     *
     * <p>Resuelve los tres formatos habituales: "15000000", "15.000.000,50" (Argentina) y
     * "15000000.50" (teclado numérico). Cuando aparecen punto y coma juntos, el punto es
     * separador de miles y la coma es decimal.</p>
     *
     * @param texto importe tipeado
     * @return el mismo importe con punto decimal, listo para {@link Double#valueOf(String)}
     */
    static String normalizarImporte(String texto) {
        String limpio = texto.replace(" ", "").replace("$", "");
        boolean tieneComa = limpio.indexOf(',') >= 0;
        boolean tienePunto = limpio.indexOf('.') >= 0;
        if (tieneComa && tienePunto) {
            return limpio.replace(".", "").replace(',', '.');
        }
        if (tieneComa) {
            return limpio.replace(',', '.');
        }
        if (tienePunto && limpio.matches("\\d{1,3}(\\.\\d{3})+")) {
            return limpio.replace(".", "");
        }
        return limpio;
    }
}

package ar.edu.tecnicatura.prog2.concesionaria.persistencia;

import ar.edu.tecnicatura.prog2.concesionaria.excepciones.ErrorPersistenciaException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio genérico que guarda un elemento por línea de un archivo de texto.
 *
 * <p>Es la única clase del programa que toca el disco, y usa las clases de la unidad de
 * Entrada/Salida de la cátedra: {@link File} para el archivo, {@link FileReader} y
 * {@link BufferedReader} para leer línea por línea, {@link FileWriter} y
 * {@link BufferedWriter} para escribir, y {@link IOException} para los errores del disco.</p>
 *
 * <p><strong>Por qué es abstracta:</strong> leer y escribir un archivo es siempre igual; lo
 * único que cambia es cómo se representa un objeto como texto. Por eso esta clase deja dos
 * métodos abstractos —{@link #leerLinea(String)} y {@link #escribirLinea(Object)}— y cada
 * subclase solo aporta esa traducción. Es herencia para no repetir código.</p>
 *
 * <p>Las líneas vacías y las que empiezan con {@code #} se saltean al leer, así el archivo puede
 * tener un encabezado que lo explique a quien lo abra con el Bloc de notas.</p>
 *
 * @param <T> tipo de elemento que se guarda
 * @author Cátedra Programación II
 * @version 2.1
 */
public abstract class RepositorioArchivo<T> implements RepositorioGenerico<T> {

    /** Archivo donde viven los datos. */
    private final File archivo;

    /** Líneas de comentario que se escriben al principio del archivo. */
    private final String[] encabezado;

    /**
     * Prepara el repositorio sobre un archivo.
     *
     * @param archivo    archivo de datos
     * @param encabezado líneas de comentario para el principio del archivo
     */
    protected RepositorioArchivo(File archivo, String... encabezado) {
        if (archivo == null) {
            throw new IllegalArgumentException("El archivo de datos es obligatorio");
        }
        this.archivo = archivo;
        this.encabezado = encabezado;
    }

    /**
     * Convierte una línea del archivo en un objeto del dominio.
     *
     * @param linea texto de una línea (ya sin espacios en los extremos)
     * @return objeto reconstruido
     */
    protected abstract T leerLinea(String linea);

    /**
     * Convierte un objeto del dominio en la línea que se va a escribir.
     *
     * @param elemento objeto a guardar
     * @return línea, sin salto de línea
     */
    protected abstract String escribirLinea(T elemento);

    /**
     * @return archivo de datos
     */
    public File getArchivo() {
        return archivo;
    }

    /**
     * Lee el archivo completo y devuelve la lista de objetos.
     *
     * <p>Se lee con {@code FileReader} (que entrega caracteres) envuelto en
     * {@code BufferedReader}, que aporta {@code readLine()}. El {@code finally} cierra el
     * archivo pase lo que pase, igual que en el ejemplo de la cátedra: si no se cierra, el
     * archivo queda tomado por el programa.</p>
     *
     * @return elementos leídos, en el orden del archivo
     * @throws ErrorPersistenciaException si el archivo no se puede leer
     */
    @Override
    public ArrayList<T> cargar() throws ErrorPersistenciaException {
        ArrayList<T> elementos = new ArrayList<T>();
        if (!archivo.exists()) {
            // Todavía no hay datos guardados: es una lista vacía, no un error.
            return elementos;
        }
        BufferedReader lector = null;
        try {
            lector = new BufferedReader(new FileReader(archivo));
            String linea = lector.readLine();
            int numero = 1;
            while (linea != null) {
                String texto = linea.trim();
                if (!texto.equals("") && !texto.startsWith("#")) {
                    elementos.add(convertir(texto, numero));
                }
                linea = lector.readLine();
                numero++;
            }
        } catch (IOException excepcion) {
            throw new ErrorPersistenciaException(
                    "No se pudo leer el archivo " + archivo.getName() + ": " + excepcion.getMessage(),
                    archivo, excepcion);
        } finally {
            cerrar(lector);
        }
        return elementos;
    }

    /**
     * Escribe el archivo completo: primero el encabezado y después una línea por elemento.
     *
     * <p>{@code FileWriter} crea el archivo si no existe y, si existe, lo pisa desde el
     * principio: por eso siempre se escribe la lista completa, nunca "un pedazo".</p>
     *
     * @param elementos elementos a guardar
     * @throws ErrorPersistenciaException si el archivo no se puede escribir
     */
    @Override
    public void guardar(List<T> elementos) throws ErrorPersistenciaException {
        if (elementos == null) {
            throw new IllegalArgumentException("La lista a guardar es obligatoria");
        }
        File carpeta = archivo.getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        BufferedWriter escritor = null;
        try {
            escritor = new BufferedWriter(new FileWriter(archivo));
            for (int i = 0; i < encabezado.length; i++) {
                escritor.write(encabezado[i]);
                escritor.newLine();
            }
            for (int i = 0; i < elementos.size(); i++) {
                escritor.write(escribirLinea(elementos.get(i)));
                escritor.newLine();
            }
        } catch (IOException excepcion) {
            throw new ErrorPersistenciaException(
                    "No se pudo guardar el archivo " + archivo.getName() + ": " + excepcion.getMessage(),
                    archivo, excepcion);
        } finally {
            cerrar(escritor);
        }
    }

    /**
     * Traduce una línea y, si el formato es inválido, avisa en qué número de línea está el
     * problema para que se pueda corregir el archivo a mano.
     */
    private T convertir(String texto, int numero) throws ErrorPersistenciaException {
        try {
            return leerLinea(texto);
        } catch (RuntimeException excepcion) {
            String detalle = excepcion.getMessage() == null ? "formato desconocido" : excepcion.getMessage();
            throw ErrorPersistenciaException.lineaInvalida(archivo, numero, detalle);
        }
    }

    /**
     * Cierra el archivo sin importar qué pasó antes. Un error al cerrar no se informa porque el
     * dato importante (el que se leyó o se escribió) ya está resuelto.
     */
    private void cerrar(Closeable recurso) {
        if (recurso == null) {
            return;
        }
        try {
            recurso.close();
        } catch (IOException excepcion) {
            // El error real ya se informó en el catch del método que llamó a cerrar.
        }
    }
}

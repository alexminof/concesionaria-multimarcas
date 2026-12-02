package ar.edu.tecnicatura.prog2.concesionaria.excepciones;

import java.io.File;

/**
 * Se lanza cuando el almacenamiento permanente no puede leerse o escribirse.
 *
 * <p>La persistencia trabaja con archivos del disco, y el disco falla: puede faltar un
 * permiso, puede haber un archivo tomado por otro programa o una línea corrupta porque alguien
 * editó el archivo a mano. Ninguna de esas situaciones debe cerrar la aplicación ni hacer
 * perder lo que ya está cargado en memoria, por eso se informan con una excepción propia que la
 * consola captura y muestra como un mensaje de error común.</p>
 *
 * @author Cátedra Programación II
 * @version 2.1
 */
public class ErrorPersistenciaException extends ConcesionariaException {

    private static final long serialVersionUID = 1L;

    private final transient File archivo;

    /**
     * Crea la excepción sin un archivo asociado.
     *
     * @param mensaje descripción del problema
     */
    public ErrorPersistenciaException(String mensaje) {
        super(mensaje);
        this.archivo = null;
    }

    /**
     * Crea la excepción indicando el archivo que causó el problema.
     *
     * @param mensaje descripción del problema
     * @param archivo archivo involucrado
     * @param causa   error original de entrada/salida
     */
    public ErrorPersistenciaException(String mensaje, File archivo, Throwable causa) {
        super(mensaje + (archivo == null ? "" : " (" + archivo.getName() + ")"), causa);
        this.archivo = archivo;
    }

    /**
     * Crea la excepción para una línea con formato inválido.
     *
     * @param archivo archivo leído
     * @param numero  número de línea (base 1)
     * @param detalle explicación del problema
     * @return excepción lista para lanzar
     */
    public static ErrorPersistenciaException lineaInvalida(File archivo, int numero, String detalle) {
        return new ErrorPersistenciaException(
                "El archivo " + archivo.getName() + " tiene una línea inválida en la posición "
                        + numero + ": " + detalle,
                archivo,
                null);
    }

    /**
     * @return archivo involucrado, o {@code null} si no aplica
     */
    public File getArchivo() {
        return archivo;
    }
}

package ar.edu.tecnicatura.prog2.concesionaria.persistencia;

import ar.edu.tecnicatura.prog2.concesionaria.excepciones.ErrorPersistenciaException;

import java.util.ArrayList;
import java.util.List;

/**
 * Contrato genérico de un repositorio: cargar y guardar una lista de elementos.
 *
 * <p><strong>Genéricos (unidad 5 de la cátedra):</strong> la letra {@code T} es el tipo de
 * objeto que se guarda. Con un solo contrato escribimos código que sirve para vehículos, para
 * ventas o para cualquier entidad futura, sin repetir la clase y sin perder el tipado: el
 * compilador sabe que un {@code RepositorioGenerico<Vehiculo>} devuelve vehículos.</p>
 *
 * <p>La interfaz no nombra archivos. Eso es a propósito: el negocio solo conoce este contrato,
 * y mañana podría cumplirlo una clase que guarde en una base de datos sin tocar el resto del
 * programa.</p>
 *
 * @param <T> tipo de elemento que se guarda
 * @author Cátedra Programación II
 * @version 2.1
 */
public interface RepositorioGenerico<T> {

    /**
     * Lee el almacenamiento y devuelve todos los elementos.
     *
     * @return lista con los elementos guardados (vacía si todavía no hay nada)
     * @throws ErrorPersistenciaException si el archivo no se puede leer
     */
    ArrayList<T> cargar() throws ErrorPersistenciaException;

    /**
     * Reemplaza todo el contenido del almacenamiento con la lista recibida.
     *
     * @param elementos elementos a guardar, en orden
     * @throws ErrorPersistenciaException si el archivo no se puede escribir
     */
    void guardar(List<T> elementos) throws ErrorPersistenciaException;
}

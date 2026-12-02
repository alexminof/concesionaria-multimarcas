package ar.edu.tecnicatura.prog2.concesionaria.persistencia;

import ar.edu.tecnicatura.prog2.concesionaria.excepciones.DatosInvalidosException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.ErrorPersistenciaException;
import ar.edu.tecnicatura.prog2.concesionaria.excepciones.VehiculoDuplicadoException;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Venta;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.Concesionaria;

import java.io.File;
import java.util.ArrayList;

/**
 * Guarda y recupera todo el estado de una {@link Concesionaria} en una carpeta de archivos de
 * texto.
 *
 * <p><strong>Por qué esta clase existe:</strong> ni el modelo ni las reglas de negocio deben
 * saber que hay archivos. {@code Concesionaria} sigue siendo lógica pura; este almacén es el
 * único punto que conoce las rutas y el momento de guardar. Si mañana se pidiera una base de
 * datos, se reemplaza esta clase y nada más.</p>
 *
 * <p>Trabaja con dos repositorios, uno por archivo:</p>
 * <pre>
 * datos/
 *   vehiculos.txt   ->  una línea por unidad del catálogo
 *   ventas.txt      ->  una línea por comprobante de venta
 * </pre>
 *
 * <p>Al cargar, el estado se reconstruye en una sola operación: si un archivo está corrupto se
 * lanza {@link ErrorPersistenciaException} y la consola decide qué hacer, sin dejar el catálogo a
 * medio cargar.</p>
 *
 * @author Cátedra Programación II
 * @version 2.1
 */
public final class AlmacenConcesionaria {

    /** Carpeta usada por defecto, relativa al directorio de ejecución. */
    public static final String CARPETA_POR_DEFECTO = "datos";

    private final File carpeta;
    private final RepositorioVehiculos vehiculos;
    private final RepositorioVentas ventas;

    /**
     * Crea el almacén sobre una carpeta.
     *
     * <p>{@code new File(carpeta, nombre)} arma la ruta del archivo dentro de la carpeta sin
     * tener que concatenar textos a mano (y funciona igual en Windows y en Linux).</p>
     *
     * @param carpeta carpeta donde viven los archivos de datos
     */
    public AlmacenConcesionaria(File carpeta) {
        if (carpeta == null) {
            throw new IllegalArgumentException("La carpeta de datos es obligatoria");
        }
        this.carpeta = carpeta;
        this.vehiculos = new RepositorioVehiculos(
                new File(carpeta, RepositorioVehiculos.NOMBRE_ARCHIVO));
        this.ventas = new RepositorioVentas(
                new File(carpeta, RepositorioVentas.NOMBRE_ARCHIVO));
    }

    /**
     * @return carpeta de datos
     */
    public File getCarpeta() {
        return carpeta;
    }

    /**
     * Carga el estado guardado dentro de una concesionaria vacía.
     *
     * <p>Si los archivos todavía no existen, cada repositorio devuelve una lista vacía y la
     * concesionaria queda como estaba: vacía.</p>
     *
     * @param concesionaria destino del estado
     * @throws ErrorPersistenciaException si un archivo no puede leerse o tiene líneas inválidas
     * @throws DatosInvalidosException    si una unidad guardada ya no cumple las reglas
     * @throws VehiculoDuplicadoException si el archivo repite un dominio
     */
    public void cargar(Concesionaria concesionaria)
            throws ErrorPersistenciaException, DatosInvalidosException, VehiculoDuplicadoException {
        ArrayList<Vehiculo> unidades = vehiculos.cargar();
        ArrayList<Venta> comprobantes = ventas.cargar();
        concesionaria.restaurar(unidades, comprobantes);
    }

    /**
     * Guarda el estado completo: primero el catálogo y después las ventas.
     *
     * @param concesionaria concesionaria a persistir
     * @throws ErrorPersistenciaException si algún archivo no puede escribirse
     */
    public void guardar(Concesionaria concesionaria) throws ErrorPersistenciaException {
        vehiculos.guardar(concesionaria.listar());
        ventas.guardar(concesionaria.getVentas());
    }

    /**
     * @return archivo de vehículos
     */
    public File getArchivoVehiculos() {
        return vehiculos.getArchivo();
    }

    /**
     * @return archivo de ventas
     */
    public File getArchivoVentas() {
        return ventas.getArchivo();
    }
}

package ar.edu.tecnicatura.prog2.concesionaria.persistencia;

import ar.edu.tecnicatura.prog2.concesionaria.modelo.Automovil;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Camioneta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Color;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Condicion;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.EstadoComercial;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Marca;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Motocicleta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.TipoCarroceria;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.TipoMotocicleta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;

import java.io.File;

/**
 * Repositorio de vehículos: un archivo de texto con una unidad por línea.
 *
 * <p>Hereda de {@link RepositorioArchivo} toda la mecánica de abrir, leer y cerrar el archivo, y
 * solo aporta las dos traducciones: de objeto a línea ({@link #escribirLinea(Vehiculo)}) y de
 * línea a objeto ({@link #leerLinea(String)}).</p>
 *
 * <p><strong>Formato de cada línea:</strong> catorce campos separados por {@code |}, en este
 * orden:</p>
 * <pre>
 * tipo | codigo | marca | modelo | anio | color | precioBase | condicion |
 * kilometraje | dominio | estado | detalle1 | detalle2 | detalle3
 * </pre>
 *
 * <p>Ejemplo real de una línea del archivo {@code datos/vehiculos.txt}:</p>
 * <pre>
 * AUTOMOVIL|AUT-0001|TOYOTA|Corolla|2022|GRIS_PLATA|1.5E7|USADO|45000|AB123CD|DISPONIBLE|SEDAN|4|
 * </pre>
 *
 * <p>Los tres últimos campos cambian según el tipo de unidad; los que no se usan quedan vacíos:</p>
 * <ul>
 *   <li>Automóvil: carrocería, cantidad de puertas, (vacío).</li>
 *   <li>Camioneta: carrocería, capacidad de carga, doble cabina.</li>
 *   <li>Motocicleta: tipo de moto, cilindrada, (vacío).</li>
 * </ul>
 *
 * <p><strong>Polimorfismo al reconstruir:</strong> el primer campo dice qué subclase hay que
 * crear. A partir de ahí el resto del programa vuelve a trabajar con {@link Vehiculo} sin saber
 * que hubo un archivo en el medio.</p>
 *
 * @author Cátedra Programación II
 * @version 2.1
 */
public class RepositorioVehiculos extends RepositorioArchivo<Vehiculo> {

    /** Nombre del archivo dentro de la carpeta de datos. */
    public static final String NOMBRE_ARCHIVO = "vehiculos.txt";

    /** Separador de campos dentro de la línea. */
    private static final String SEPARADOR = "|";

    /** Cantidad de campos que debe tener una línea válida. */
    private static final int CAMPOS = 14;

    /** Texto que identifica a cada subclase en la primera columna. */
    private static final String AUTOMOVIL = "AUTOMOVIL";
    private static final String CAMIONETA = "CAMIONETA";
    private static final String MOTOCICLETA = "MOTOCICLETA";

    /**
     * Crea el repositorio sobre un archivo.
     *
     * @param archivo archivo de vehículos
     */
    public RepositorioVehiculos(File archivo) {
        super(archivo,
                "# Concesionaria Multimarcas del Sur - catalogo de unidades",
                "# Una unidad por linea. Formato:",
                "# tipo|codigo|marca|modelo|anio|color|precioBase|condicion|kilometraje|dominio|estado|detalle1|detalle2|detalle3",
                "# tipo: AUTOMOVIL | CAMIONETA | MOTOCICLETA",
                "# Las lineas que empiezan con # se ignoran al leer.");
    }

    // ------------------------------------------------------------------
    // Objeto -> línea
    // ------------------------------------------------------------------

    /**
     * Arma la línea que representa a un vehículo.
     *
     * <p>Los datos comunes se escriben siempre en el mismo orden; después se agregan los tres
     * campos propios del tipo.</p>
     *
     * @param vehiculo unidad a guardar
     * @return línea con los catorce campos
     */
    @Override
    protected String escribirLinea(Vehiculo vehiculo) {
        StringBuilder linea = new StringBuilder();
        linea.append(tipoDe(vehiculo)).append(SEPARADOR);
        linea.append(texto(vehiculo.getCodigo())).append(SEPARADOR);
        linea.append(nombreDe(vehiculo.getMarca())).append(SEPARADOR);
        linea.append(texto(vehiculo.getModelo())).append(SEPARADOR);
        linea.append(texto(vehiculo.getAnio())).append(SEPARADOR);
        linea.append(nombreDe(vehiculo.getColor())).append(SEPARADOR);
        linea.append(texto(vehiculo.getPrecioBase())).append(SEPARADOR);
        linea.append(nombreDe(vehiculo.getCondicion())).append(SEPARADOR);
        linea.append(texto(vehiculo.getKilometraje())).append(SEPARADOR);
        linea.append(texto(vehiculo.getDominio())).append(SEPARADOR);
        linea.append(vehiculo.getEstadoComercial() == null
                ? EstadoComercial.DISPONIBLE.name()
                : vehiculo.getEstadoComercial().name());

        String[] detalles = detallesDe(vehiculo);
        for (int i = 0; i < detalles.length; i++) {
            linea.append(SEPARADOR).append(detalles[i]);
        }
        return linea.toString();
    }

    /**
     * Devuelve los tres campos propios del tipo de unidad.
     */
    private static String[] detallesDe(Vehiculo vehiculo) {
        if (vehiculo instanceof Automovil) {
            Automovil automovil = (Automovil) vehiculo;
            return new String[]{
                    nombreDe(automovil.getCarroceria()),
                    texto(automovil.getCantidadPuertas()),
                    ""};
        }
        if (vehiculo instanceof Camioneta) {
            Camioneta camioneta = (Camioneta) vehiculo;
            return new String[]{
                    nombreDe(camioneta.getCarroceria()),
                    texto(camioneta.getCapacidadCargaKg()),
                    camioneta.getDobleCabina() == null
                            ? "false" : camioneta.getDobleCabina().toString()};
        }
        if (vehiculo instanceof Motocicleta) {
            Motocicleta motocicleta = (Motocicleta) vehiculo;
            return new String[]{
                    nombreDe(motocicleta.getTipo()),
                    texto(motocicleta.getCilindradaCc()),
                    ""};
        }
        throw new IllegalArgumentException(
                "No hay formato de archivo para " + vehiculo.getClass().getSimpleName());
    }

    // ------------------------------------------------------------------
    // Línea -> objeto
    // ------------------------------------------------------------------

    /**
     * Reconstruye un vehículo leyendo los catorce campos de la línea.
     *
     * <p>Siempre se crea el objeto con el constructor completo de la subclase y, al final, se le
     * asignan el código interno y el estado comercial, que no forman parte de ese constructor.</p>
     *
     * @param linea una línea del archivo
     * @return vehículo reconstruido
     */
    @Override
    protected Vehiculo leerLinea(String linea) {
        String[] campos = linea.split("\\|", -1);
        if (campos.length != CAMPOS) {
            throw new IllegalArgumentException(
                    "se esperaban " + CAMPOS + " campos y llegaron " + campos.length);
        }
        String tipo = campos[0].trim().toUpperCase();
        Marca marca = Marca.valueOf(campos[2].trim());
        String modelo = campos[3].trim();
        Integer anio = Integer.valueOf(campos[4].trim());
        Color color = Color.valueOf(campos[5].trim());
        Double precioBase = Double.valueOf(campos[6].trim());
        Condicion condicion = Condicion.valueOf(campos[7].trim());
        Integer kilometraje = enteroOpcional(campos[8]);
        String dominio = campos[9].trim();
        if (dominio.length() == 0) {
            dominio = null;
        }
        EstadoComercial estado = EstadoComercial.valueOf(campos[10].trim());

        Vehiculo vehiculo;
        if (AUTOMOVIL.equals(tipo)) {
            vehiculo = new Automovil(marca, modelo, anio, color, precioBase, condicion,
                    kilometraje, dominio,
                    TipoCarroceria.valueOf(campos[11].trim()),
                    enteroOpcional(campos[12]));
        } else if (CAMIONETA.equals(tipo)) {
            vehiculo = new Camioneta(marca, modelo, anio, color, precioBase, condicion,
                    kilometraje, dominio,
                    TipoCarroceria.valueOf(campos[11].trim()),
                    decimalOpcional(campos[12]),
                    Boolean.valueOf(campos[13].trim()));
        } else if (MOTOCICLETA.equals(tipo)) {
            vehiculo = new Motocicleta(marca, modelo, anio, color, precioBase, condicion,
                    kilometraje, dominio,
                    TipoMotocicleta.valueOf(campos[11].trim()),
                    enteroOpcional(campos[12]));
        } else {
            throw new IllegalArgumentException("tipo de vehículo desconocido: " + tipo);
        }

        vehiculo.setCodigo(campos[1].trim());
        vehiculo.setEstadoComercial(estado);
        return vehiculo;
    }

    // ------------------------------------------------------------------
    // Ayudas de conversión
    // ------------------------------------------------------------------

    /**
     * @return el identificador de tipo que se escribe en la primera columna
     */
    private static String tipoDe(Vehiculo vehiculo) {
        if (vehiculo instanceof Automovil) {
            return AUTOMOVIL;
        }
        if (vehiculo instanceof Camioneta) {
            return CAMIONETA;
        }
        if (vehiculo instanceof Motocicleta) {
            return MOTOCICLETA;
        }
        throw new IllegalArgumentException(
                "No hay formato de archivo para " + vehiculo.getClass().getSimpleName());
    }

    /**
     * Convierte un valor enum en texto, o en cadena vacía si no está cargado.
     */
    private static String nombreDe(Enum<?> valor) {
        return valor == null ? "" : valor.name();
    }

    /**
     * Convierte cualquier dato en texto y limpia los caracteres que romperían la línea.
     *
     * <p>El separador {@code |} se reemplaza por {@code /} y los saltos de línea por espacios,
     * así un modelo escrito por el usuario nunca parte una línea al medio.</p>
     */
    private static String texto(Object valor) {
        if (valor == null) {
            return "";
        }
        return valor.toString().replace(SEPARADOR, "/").replace("\n", " ").trim();
    }

    /**
     * Lee un campo entero que puede venir vacío.
     */
    private static Integer enteroOpcional(String campo) {
        String limpio = campo.trim();
        return limpio.length() == 0 ? null : Integer.valueOf(limpio);
    }

    /**
     * Lee un campo decimal que puede venir vacío.
     */
    private static Double decimalOpcional(String campo) {
        String limpio = campo.trim();
        return limpio.length() == 0 ? null : Double.valueOf(limpio);
    }
}

package ar.edu.tecnicatura.prog2.concesionaria.negocio;

import ar.edu.tecnicatura.prog2.concesionaria.excepciones.DatosInvalidosException;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Automovil;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Camioneta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Cliente;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Condicion;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Motocicleta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Reglas de validación de datos del dominio.
 *
 * <p>La validación vive en la capa de negocio y no en el modelo por una razón de diseño: el
 * modelo protege invariantes mínimas (nulos y negativos) con excepciones de programación,
 * mientras que el validador produce mensajes pensados para el operador de la concesionaria,
 * en una excepción propia del negocio ({@link DatosInvalidosException}).</p>
 *
 * <p>Todo alta, modificación de precio o venta pasa por acá antes de tocar las colecciones,
 * de modo que el catálogo nunca queda con datos inconsistentes.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public final class ValidadorVehiculo {

    /** Año más antiguo que la concesionaria acepta. */
    public static final int ANIO_MINIMO = 1980;

    /** Año más nuevo aceptado (se permite un modelo del año siguiente). */
    public static final int ANIO_MAXIMO = Vehiculo.ANIO_REFERENCIA + 1;

    /** Precio base mínimo aceptado. */
    public static final double PRECIO_MINIMO = 1_000.0;

    /** Precio base máximo aceptado (evita errores de tipeo con ceros de más). */
    public static final double PRECIO_MAXIMO = 500_000_000.0;

    /** Kilometraje máximo aceptado para un usado. */
    public static final int KILOMETRAJE_MAXIMO = 1_000_000;

    /** Patente Mercosur: dos letras, tres dígitos y dos letras (AA123BB). */
    private static final Pattern DOMINIO_MERCOSUR = Pattern.compile("^[A-Z]{2}[0-9]{3}[A-Z]{2}$");

    /** Patente anterior al Mercosur: tres letras y tres dígitos (AAA123). */
    private static final Pattern DOMINIO_ANTERIOR = Pattern.compile("^[A-Z]{3}[0-9]{3}$");

    /** Patente de motocicleta: una letra, tres dígitos y tres letras (A123BCD). */
    private static final Pattern DOMINIO_MOTO = Pattern.compile("^[A-Z][0-9]{3}[A-Z]{3}$");

    /** Documento del comprador: entre 7 y 11 dígitos. */
    private static final Pattern DOCUMENTO = Pattern.compile("^[0-9]{7,11}$");

    private ValidadorVehiculo() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Valida un vehículo completo antes de registrarlo.
     *
     * <p>Verifica datos comunes (marca, modelo, año, color, precio), la coherencia entre
     * condición y kilometraje, el formato del dominio y los datos propios de cada subtipo.
     * Si todo está bien, normaliza el dominio a mayúsculas y sin separadores.</p>
     *
     * @param vehiculo vehículo a validar
     * @throws DatosInvalidosException si cualquier regla se incumple
     */
    public static void validar(Vehiculo vehiculo) throws DatosInvalidosException {
        if (vehiculo == null) {
            throw new DatosInvalidosException("Vehículo", "no se recibió el vehículo a registrar");
        }
        if (vehiculo.getMarca() == null) {
            throw new DatosInvalidosException("Marca", "la marca es obligatoria");
        }
        validarModelo(vehiculo.getModelo());
        validarAnio(vehiculo.getAnio());
        if (vehiculo.getColor() == null) {
            throw new DatosInvalidosException("Color", "el color es obligatorio");
        }
        validarPrecio(vehiculo.getPrecioBase());
        validarCondicionYKilometraje(vehiculo);
        validarDominio(vehiculo);
        validarSubtipo(vehiculo);
    }

    /**
     * Valida el nombre del modelo.
     *
     * @param modelo texto a validar
     * @throws DatosInvalidosException si está vacío o excede el largo permitido
     */
    public static void validarModelo(String modelo) throws DatosInvalidosException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new DatosInvalidosException("Modelo", "el modelo es obligatorio");
        }
        String limpio = modelo.trim();
        if (limpio.length() < 2 || limpio.length() > 40) {
            throw new DatosInvalidosException("Modelo", "debe tener entre 2 y 40 caracteres");
        }
    }

    /**
     * Valida el año del modelo.
     *
     * @param anio año a validar
     * @throws DatosInvalidosException si es nulo o está fuera del rango permitido
     */
    public static void validarAnio(Integer anio) throws DatosInvalidosException {
        if (anio == null) {
            throw new DatosInvalidosException("Año", "el año es obligatorio");
        }
        if (anio < ANIO_MINIMO || anio > ANIO_MAXIMO) {
            throw new DatosInvalidosException("Año",
                    "debe estar entre " + ANIO_MINIMO + " y " + ANIO_MAXIMO);
        }
    }

    /**
     * Valida un precio base.
     *
     * @param precio precio a validar
     * @throws DatosInvalidosException si es nulo o está fuera del rango permitido
     */
    public static void validarPrecio(Double precio) throws DatosInvalidosException {
        if (precio == null) {
            throw new DatosInvalidosException("Precio", "el precio base es obligatorio");
        }
        if (precio < PRECIO_MINIMO || precio > PRECIO_MAXIMO) {
            throw new DatosInvalidosException("Precio",
                    "debe estar entre " + (long) PRECIO_MINIMO + " y " + (long) PRECIO_MAXIMO);
        }
    }

    /**
     * Valida la coherencia entre condición, kilometraje y año.
     *
     * <p>Un 0 km no puede tener kilómetros recorridos y un usado debe tener al menos uno. Un
     * usado tampoco puede ser de un año posterior al de referencia.</p>
     *
     * @param vehiculo vehículo a validar
     * @throws DatosInvalidosException si hay incoherencias
     */
    private static void validarCondicionYKilometraje(Vehiculo vehiculo) throws DatosInvalidosException {
        Condicion condicion = vehiculo.getCondicion();
        if (condicion == null) {
            throw new DatosInvalidosException("Condición", "debe indicar si es nuevo o usado");
        }
        Integer km = vehiculo.getKilometraje();
        if (km == null) {
            throw new DatosInvalidosException("Kilometraje", "el kilometraje es obligatorio (0 para un 0 km)");
        }
        if (condicion.esNuevo() && km != 0) {
            throw new DatosInvalidosException("Kilometraje",
                    "un vehículo 0 km no puede tener kilometraje recorrido");
        }
        if (!condicion.esNuevo() && km <= 0) {
            throw new DatosInvalidosException("Kilometraje",
                    "un vehículo usado debe tener kilometraje mayor que cero");
        }
        if (km > KILOMETRAJE_MAXIMO) {
            throw new DatosInvalidosException("Kilometraje",
                    "no puede superar " + KILOMETRAJE_MAXIMO + " km");
        }
        if (!condicion.esNuevo() && vehiculo.getAnio() != null
                && vehiculo.getAnio() > Vehiculo.ANIO_REFERENCIA) {
            throw new DatosInvalidosException("Año",
                    "un vehículo usado no puede ser de un año posterior a " + Vehiculo.ANIO_REFERENCIA);
        }
    }

    /**
     * Valida y normaliza el dominio.
     *
     * @param vehiculo vehículo a validar
     * @throws DatosInvalidosException si un usado no tiene dominio o el formato es inválido
     */
    private static void validarDominio(Vehiculo vehiculo) throws DatosInvalidosException {
        String dominio = vehiculo.getDominio();
        if (dominio == null || dominio.trim().isEmpty()) {
            if (!vehiculo.getCondicion().esNuevo()) {
                throw new DatosInvalidosException("Dominio", "un vehículo usado debe tener dominio");
            }
            vehiculo.setDominio(null);
            return;
        }
        String normalizado = normalizarDominio(dominio);
        if (!esDominioValido(normalizado)) {
            throw new DatosInvalidosException("Dominio",
                    "formato inválido; se espera AA123BB, AAA123 o A123BCD");
        }
        vehiculo.setDominio(normalizado);
    }

    /**
     * Indica si un dominio cumple alguno de los formatos argentinos aceptados.
     *
     * @param dominio texto a revisar
     * @return {@code true} si es Mercosur (AA123BB), anterior (AAA123) o moto (A123BCD)
     */
    public static boolean esDominioValido(String dominio) {
        String normalizado = normalizarDominio(dominio);
        return DOMINIO_MERCOSUR.matcher(normalizado).matches()
                || DOMINIO_ANTERIOR.matcher(normalizado).matches()
                || DOMINIO_MOTO.matcher(normalizado).matches();
    }

    /**
     * Valida los datos propios de cada subtipo mediante polimorfismo.
     *
     * @param vehiculo vehículo a validar
     * @throws DatosInvalidosException si el detalle técnico es inconsistente
     */
    private static void validarSubtipo(Vehiculo vehiculo) throws DatosInvalidosException {
        if (vehiculo instanceof Automovil) {
            Automovil automovil = (Automovil) vehiculo;
            if (automovil.getCarroceria() == null) {
                throw new DatosInvalidosException("Carrocería", "debe elegir un tipo de carrocería");
            }
            if (!automovil.getCarroceria().esCompatibleConAutomovil()) {
                throw new DatosInvalidosException("Carrocería",
                        "'" + automovil.getCarroceria().getEtiqueta() + "' no corresponde a un automóvil");
            }
            Integer puertas = automovil.getCantidadPuertas();
            if (puertas == null || puertas < 2 || puertas > 5) {
                throw new DatosInvalidosException("Puertas", "debe tener entre 2 y 5 puertas");
            }
        } else if (vehiculo instanceof Camioneta) {
            Camioneta camioneta = (Camioneta) vehiculo;
            if (camioneta.getCarroceria() == null) {
                throw new DatosInvalidosException("Carrocería", "debe elegir un tipo de carrocería");
            }
            if (!camioneta.getCarroceria().esCompatibleConCamioneta()) {
                throw new DatosInvalidosException("Carrocería",
                        "'" + camioneta.getCarroceria().getEtiqueta() + "' no corresponde a una camioneta");
            }
            Double carga = camioneta.getCapacidadCargaKg();
            if (carga == null || carga < 500 || carga > 20_000) {
                throw new DatosInvalidosException("Capacidad de carga",
                        "debe estar entre 500 y 20.000 kg");
            }
            if (camioneta.getDobleCabina() == null) {
                throw new DatosInvalidosException("Cabina", "debe indicar si es doble cabina");
            }
        } else if (vehiculo instanceof Motocicleta) {
            Motocicleta motocicleta = (Motocicleta) vehiculo;
            if (motocicleta.getTipo() == null) {
                throw new DatosInvalidosException("Tipo de moto", "debe elegir un tipo de motocicleta");
            }
            Integer cilindrada = motocicleta.getCilindradaCc();
            if (cilindrada == null || cilindrada < 50 || cilindrada > 2_000) {
                throw new DatosInvalidosException("Cilindrada", "debe estar entre 50 y 2.000 cc");
            }
        }
    }

    /**
     * Valida los datos mínimos del comprador.
     *
     * @param cliente comprador a validar
     * @throws DatosInvalidosException si el nombre o el documento no son válidos
     */
    public static void validarCliente(Cliente cliente) throws DatosInvalidosException {
        if (cliente == null) {
            throw new DatosInvalidosException("Comprador", "faltan los datos del comprador");
        }
        String nombre = cliente.getNombre() == null ? "" : cliente.getNombre().trim();
        if (nombre.length() < 3 || nombre.length() > 80) {
            throw new DatosInvalidosException("Nombre del comprador",
                    "debe tener entre 3 y 80 caracteres");
        }
        String documento = cliente.getDocumento() == null ? "" : cliente.getDocumento().trim();
        if (!DOCUMENTO.matcher(documento).matches()) {
            throw new DatosInvalidosException("Documento",
                    "debe contener entre 7 y 11 dígitos, sin puntos ni guiones");
        }
        cliente.setNombre(nombre);
        cliente.setDocumento(documento);
    }

    /**
     * Normaliza un dominio a mayúsculas y sin espacios, puntos ni guiones.
     *
     * @param dominio texto original
     * @return dominio normalizado
     */
    public static String normalizarDominio(String dominio) {
        if (dominio == null) {
            return "";
        }
        return dominio.trim().toUpperCase(Locale.ROOT)
                .replace(" ", "")
                .replace("-", "")
                .replace(".", "");
    }
}

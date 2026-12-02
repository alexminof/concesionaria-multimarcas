package ar.edu.tecnicatura.prog2.concesionaria.persistencia;

import ar.edu.tecnicatura.prog2.concesionaria.modelo.Cliente;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.FormaDePago;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Venta;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Repositorio de ventas: un comprobante por línea.
 *
 * <p>Es el mismo repositorio genérico que el de vehículos, pero con otro tipo de elemento
 * ({@link Venta} en lugar de {@code Vehiculo}). Esa reutilización es la ventaja de parametrizar
 * la clase base con genéricos: la lógica de archivos se escribe una sola vez.</p>
 *
 * <p><strong>Formato de cada línea:</strong> once campos separados por {@code |}:</p>
 * <pre>
 * numero | codigoVehiculo | descripcion | nombre | documento |
 * telefono | email | formaDePago | precioVenta | total | fechaIso
 * </pre>
 *
 * <p>Ejemplo real de una línea del archivo {@code datos/ventas.txt}:</p>
 * <pre>
 * 1|AUT-0002|Volkswagen Gol Trend 2021 · Hatchback · 5 puertas|María López|30111222|11 4455-6677||EFECTIVO|6668900.0|6668900.0|2026-11-20T13:17:50.511426400
 * </pre>
 *
 * <p>Se guardan también la descripción y los importes copiados en el momento de la venta, no
 * solo el código del vehículo: así el comprobante histórico sigue siendo fiel aunque la unidad
 * cambie de precio o se elimine del catálogo.</p>
 *
 * @author Cátedra Programación II
 * @version 2.1
 */
public class RepositorioVentas extends RepositorioArchivo<Venta> {

    /** Nombre del archivo dentro de la carpeta de datos. */
    public static final String NOMBRE_ARCHIVO = "ventas.txt";

    /** Separador de campos dentro de la línea. */
    private static final String SEPARADOR = "|";

    /** Cantidad de campos que debe tener una línea válida. */
    private static final int CAMPOS = 11;

    /** Texto que se usa cuando el comprador no dejó un dato de contacto. */
    private static final String SIN_DATO = "no informado";

    /**
     * Crea el repositorio sobre un archivo.
     *
     * @param archivo archivo de ventas
     */
    public RepositorioVentas(File archivo) {
        super(archivo,
                "# Concesionaria Multimarcas del Sur - ventas registradas",
                "# Un comprobante por linea. Formato:",
                "# numero|codigoVehiculo|descripcion|nombre|documento|telefono|email|formaDePago|precioVenta|total|fechaIso",
                "# Las lineas que empiezan con # se ignoran al leer.");
    }

    // ------------------------------------------------------------------
    // Objeto -> línea
    // ------------------------------------------------------------------

    /**
     * Arma la línea que representa a una venta.
     *
     * @param venta comprobante a guardar
     * @return línea con los once campos
     */
    @Override
    protected String escribirLinea(Venta venta) {
        Cliente comprador = venta.getComprador();
        StringBuilder linea = new StringBuilder();
        linea.append(venta.getNumero()).append(SEPARADOR);
        linea.append(texto(venta.getCodigoVehiculo())).append(SEPARADOR);
        linea.append(texto(venta.getDescripcionVehiculo())).append(SEPARADOR);
        linea.append(texto(comprador.getNombre())).append(SEPARADOR);
        linea.append(texto(comprador.getDocumento())).append(SEPARADOR);
        linea.append(texto(comprador.getTelefono())).append(SEPARADOR);
        linea.append(texto(comprador.getEmail())).append(SEPARADOR);
        linea.append(venta.getFormaDePago().name()).append(SEPARADOR);
        linea.append(venta.getPrecioVenta()).append(SEPARADOR);
        linea.append(venta.getTotal()).append(SEPARADOR);
        linea.append(venta.getFecha().toString());
        return linea.toString();
    }

    // ------------------------------------------------------------------
    // Línea -> objeto
    // ------------------------------------------------------------------

    /**
     * Reconstruye una venta leyendo los once campos de la línea.
     *
     * <p>Se usa {@link Venta#restaurada} y no el constructor normal: el comprobante se reproduce
     * tal como se emitió, sin volver a calcular precios ni totales.</p>
     *
     * @param linea una línea del archivo
     * @return venta reconstruida
     */
    @Override
    protected Venta leerLinea(String linea) {
        String[] campos = linea.split("\\|", -1);
        if (campos.length != CAMPOS) {
            throw new IllegalArgumentException(
                    "se esperaban " + CAMPOS + " campos y llegaron " + campos.length);
        }

        Cliente comprador = new Cliente(campos[3].trim(), campos[4].trim());
        String telefono = campos[5].trim();
        comprador.setTelefono(telefono.length() == 0 ? SIN_DATO : telefono);
        String email = campos[6].trim();
        comprador.setEmail(email.length() == 0 ? SIN_DATO : email);

        LocalDateTime fecha;
        try {
            fecha = LocalDateTime.parse(campos[10].trim());
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException(
                    "la fecha '" + campos[10] + "' no está en formato ISO");
        }

        return Venta.restaurada(
                Integer.parseInt(campos[0].trim()),
                campos[1].trim(),
                campos[2].trim(),
                comprador,
                FormaDePago.valueOf(campos[7].trim()),
                Double.parseDouble(campos[8].trim()),
                Double.parseDouble(campos[9].trim()),
                fecha);
    }

    // ------------------------------------------------------------------
    // Ayudas de conversión
    // ------------------------------------------------------------------

    /**
     * Convierte cualquier dato en texto y limpia los caracteres que romperían la línea.
     */
    private static String texto(Object valor) {
        if (valor == null) {
            return "";
        }
        return valor.toString().replace(SEPARADOR, "/").replace("\n", " ").trim();
    }
}

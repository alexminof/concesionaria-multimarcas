package ar.edu.tecnicatura.prog2.concesionaria.negocio;

import java.util.HashMap;
import java.util.Map;

/**
 * Genera los códigos internos correlativos del catálogo.
 *
 * <p>El código es la identidad de la unidad: no cambia aunque se corrija el precio o el color.
 * Se arma con un prefijo por tipo ({@code AUT}, {@code CAM}, {@code MOT}) y cuatro dígitos,
 * por ejemplo {@code AUT-0007}.</p>
 *
 * <p>Los contadores se guardan en un {@link HashMap} para no repetir código aunque se mezclen
 * altas y bajas: cada prefijo recuerda el último número entregado.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class GeneradorCodigos {

    private final Map<String, Integer> contadores = new HashMap<String, Integer>();

    /**
     * Genera el siguiente código para un prefijo.
     *
     * @param prefijo prefijo del tipo de vehículo ("AUT", "CAM" o "MOT")
     * @return código con formato {@code PREFIJO-0000}
     * @throws IllegalArgumentException si el prefijo es nulo o vacío
     */
    public String generar(String prefijo) {
        if (prefijo == null || prefijo.trim().isEmpty()) {
            throw new IllegalArgumentException("El prefijo del código es obligatorio");
        }
        String clave = prefijo.trim().toUpperCase();
        Integer ultimo = contadores.get(clave);
        int numero = ultimo == null ? 1 : ultimo.intValue() + 1;
        contadores.put(clave, Integer.valueOf(numero));
        return String.format("%s-%04d", clave, numero);
    }

    /**
     * Reinicia todos los contadores (se usa al recargar los datos de demostración).
     */
    public void reiniciar() {
        contadores.clear();
    }

    /**
     * Registra un código ya existente para que el generador continúe desde ahí.
     *
     * <p>Se usa al restaurar los datos guardados: si el catálogo tiene {@code AUT-0007}, el
     * próximo alta de automóvil debe ser {@code AUT-0008} y no volver a {@code AUT-0001}.</p>
     *
     * @param codigo código existente con formato {@code PREFIJO-0000}
     * @throws IllegalArgumentException si el código no respeta el formato
     */
    public void registrar(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código es obligatorio");
        }
        String[] partes = codigo.trim().toUpperCase().split("-");
        if (partes.length != 2) {
            throw new IllegalArgumentException("El código '" + codigo + "' no tiene formato PREFIJO-0000");
        }
        int numero;
        try {
            numero = Integer.parseInt(partes[1]);
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException("El código '" + codigo + "' no termina en un número");
        }
        Integer ultimo = contadores.get(partes[0]);
        if (ultimo == null || ultimo.intValue() < numero) {
            contadores.put(partes[0], Integer.valueOf(numero));
        }
    }}

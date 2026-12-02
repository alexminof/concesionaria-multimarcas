package ar.edu.tecnicatura.prog2.concesionaria.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilidades de formato para que todos los textos numéricos de la aplicación se vean igual.
 *
 * <p>Se centraliza el {@link Locale} de Argentina en un único lugar: si mañana la
 * concesionaria opera en otro país, se cambia acá y no en cada mensaje de consola.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public final class Formato {

    /** Configuración regional usada en toda la aplicación. */
    public static final Locale LOCALE_AR = Locale.forLanguageTag("es-AR");

    private Formato() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Formatea un importe como moneda argentina.
     *
     * @param valor importe a mostrar
     * @return texto con separador de miles y dos decimales
     */
    public static String moneda(double valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(LOCALE_AR);
        return formato.format(valor);
    }

    /**
     * Formatea un número entero con separador de miles.
     *
     * @param valor número a mostrar
     * @return texto con separador de miles
     */
    public static String entero(long valor) {
        NumberFormat formato = NumberFormat.getIntegerInstance(LOCALE_AR);
        return formato.format(valor);
    }

    /**
     * Formatea una fracción como porcentaje.
     *
     * @param fraccion valor entre 0 y 1 (por ejemplo 0.125)
     * @return texto como "12,50 %"
     */
    public static String porcentaje(double fraccion) {
        NumberFormat formato = NumberFormat.getNumberInstance(LOCALE_AR);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        return formato.format(fraccion * 100) + " %";
    }

    /**
     * Formatea un decimal con dos posiciones.
     *
     * @param valor número a mostrar
     * @return texto con dos decimales
     */
    public static String decimal(double valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(LOCALE_AR);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        return formato.format(valor);
    }

    /**
     * Repite un carácter una cantidad de veces, para dibujar separadores.
     *
     * <p>Se arma con un {@link StringBuilder} porque unir textos con {@code +} dentro de un
     * bucle crea un objeto nuevo en cada vuelta.</p>
     *
     * @param simbolo carácter a repetir
     * @param largo   cantidad de repeticiones
     * @return texto con el carácter repetido
     */
    public static String repetir(char simbolo, int largo) {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < largo; i++) {
            texto.append(simbolo);
        }
        return texto.toString();
    }
}

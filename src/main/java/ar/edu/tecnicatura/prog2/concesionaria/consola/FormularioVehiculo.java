package ar.edu.tecnicatura.prog2.concesionaria.consola;

import ar.edu.tecnicatura.prog2.concesionaria.excepciones.OperacionCanceladaException;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Automovil;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Camioneta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Color;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Condicion;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Etiquetable;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Marca;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Motocicleta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.TipoCarroceria;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.TipoMotocicleta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Vehiculo;
import ar.edu.tecnicatura.prog2.concesionaria.negocio.ValidadorVehiculo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Formulario de alta de vehículos por consola.
 *
 * <p>Pide los datos en el orden en que los conoce el operador y valida cada campo en el
 * momento, para no hacerle completar todo un formulario solo para descubrir al final que el
 * año estaba mal. La validación definitiva de reglas cruzadas (condición contra kilometraje,
 * compatibilidad de carrocería) la hace {@link ValidadorVehiculo} al registrar.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class FormularioVehiculo {

    private final EntradaConsola entrada;

    /**
     * @param entrada wrapper de consola a utilizar
     */
    public FormularioVehiculo(EntradaConsola entrada) {
        this.entrada = entrada;
    }

    /**
     * Guía al operador por todos los datos de un vehículo nuevo.
     *
     * @return vehículo armado, todavía sin código interno
     * @throws OperacionCanceladaException si el operador escribe {@code *}
     */
    public Vehiculo pedirVehiculo() throws OperacionCanceladaException {
        entrada.titulo("Alta de vehículo");
        entrada.info("Escriba '*' en cualquier paso para cancelar.");

        TipoVehiculo tipo = entrada.elegirOpcion("Tipo de vehículo",
                Arrays.asList(TipoVehiculo.values()));

        Marca marca = entrada.elegirOpcion("Marca", Arrays.asList(Marca.values()));

        String modelo = entrada.leerTextoDeLargo("Modelo", 2, 40,
                "El modelo debe tener entre 2 y 40 caracteres.");

        int anio = entrada.leerEntero("Año",
                ValidadorVehiculo.ANIO_MINIMO, ValidadorVehiculo.ANIO_MAXIMO);

        Color color = entrada.elegirOpcion("Color", Arrays.asList(Color.values()));

        Condicion condicion = entrada.elegirOpcion("Condición", Arrays.asList(Condicion.values()));

        int kilometraje = 0;
        if (condicion.esNuevo()) {
            entrada.info("Vehículo 0 km: se registra con 0 kilómetros.");
        } else {
            kilometraje = entrada.leerEntero("Kilometraje",
                    1, ValidadorVehiculo.KILOMETRAJE_MAXIMO);
        }

        String dominio = pedirDominio(condicion);
        double precioBase = entrada.leerDecimal(
                "Precio base (sin ajustes, en pesos)",
                ValidadorVehiculo.PRECIO_MINIMO,
                ValidadorVehiculo.PRECIO_MAXIMO);

        Vehiculo vehiculo;
        switch (tipo) {
            case AUTOMOVIL:
                vehiculo = pedirAutomovil(marca, modelo, anio, color, condicion,
                        kilometraje, dominio, precioBase);
                break;
            case CAMIONETA:
                vehiculo = pedirCamioneta(marca, modelo, anio, color, condicion,
                        kilometraje, dominio, precioBase);
                break;
            case MOTOCICLETA:
                vehiculo = pedirMotocicleta(marca, modelo, anio, color, condicion,
                        kilometraje, dominio, precioBase);
                break;
            default:
                throw new IllegalStateException("Tipo de vehículo desconocido: " + tipo);
        }
        return vehiculo;
    }

    /**
     * Pide el dominio según la condición del vehículo.
     *
     * @param condicion nuevo o usado
     * @return dominio normalizado, o {@code null} si es un 0 km sin patentar
     * @throws OperacionCanceladaException si el operador cancela
     */
    private String pedirDominio(Condicion condicion) throws OperacionCanceladaException {
        if (condicion.esNuevo()) {
            String dominio = entrada.leerTextoOpcional(
                    "Dominio (opcional para 0 km, AA123BB o AAA123)", "sin dominio");
            if (dominio.equalsIgnoreCase("sin dominio")) {
                return null;
            }
            return dominio;
        }
        return pedirDominioObligatorio();
    }

    /**
     * Pide un dominio para un vehículo usado, repitiendo la pregunta hasta que el formato sea
     * válido. Se apoya en la misma validación que usa el alta, así no hay dos reglas distintas.
     */
    private String pedirDominioObligatorio() throws OperacionCanceladaException {
        while (true) {
            String texto = entrada.leerTexto("Dominio (obligatorio, AA123BB, AAA123 o A123BCD)");
            if (ValidadorVehiculo.esDominioValido(texto)) {
                return texto;
            }
            entrada.aviso("Formato inválido. Ejemplos válidos: AB123CD, ABC123 o A123BCD.");
        }
    }

    private Automovil pedirAutomovil(Marca marca, String modelo, int anio, Color color,
                                     Condicion condicion, int kilometraje, String dominio,
                                     double precioBase) throws OperacionCanceladaException {
        List<TipoCarroceria> carrocerias = carroceriasCompatibles(true);
        TipoCarroceria carroceria = entrada.elegirOpcion("Carrocería", carrocerias);
        int puertas = entrada.leerEntero("Cantidad de puertas", 2, 5);
        return new Automovil(marca, modelo, anio, color, precioBase, condicion,
                kilometraje, dominio, carroceria, puertas);
    }

    private Camioneta pedirCamioneta(Marca marca, String modelo, int anio, Color color,
                                     Condicion condicion, int kilometraje, String dominio,
                                     double precioBase) throws OperacionCanceladaException {
        List<TipoCarroceria> carrocerias = carroceriasCompatibles(false);
        TipoCarroceria carroceria = entrada.elegirOpcion("Carrocería", carrocerias);
        double capacidad = entrada.leerDecimal("Capacidad de carga en kg", 500, 20_000);
        boolean dobleCabina = entrada.leerSiNo("¿Tiene doble cabina?");
        return new Camioneta(marca, modelo, anio, color, precioBase, condicion,
                kilometraje, dominio, carroceria, capacidad, dobleCabina);
    }

    /**
     * Arma la lista de carrocerías que corresponden al tipo de unidad.
     *
     * <p>Un automóvil solo admite sedán, hatchback, SUV, etc.; una camioneta solo pick-up,
     * furgón o SUV. Se recorre el enumerativo completo y se descartan las que no aplican.</p>
     *
     * @param paraAutomovil {@code true} para automóvil, {@code false} para camioneta
     */
    private static List<TipoCarroceria> carroceriasCompatibles(boolean paraAutomovil) {
        List<TipoCarroceria> compatibles = new ArrayList<TipoCarroceria>();
        TipoCarroceria[] todas = TipoCarroceria.values();
        for (int i = 0; i < todas.length; i++) {
            boolean compatible = paraAutomovil
                    ? todas[i].esCompatibleConAutomovil()
                    : todas[i].esCompatibleConCamioneta();
            if (compatible) {
                compatibles.add(todas[i]);
            }
        }
        return compatibles;
    }

    private Motocicleta pedirMotocicleta(Marca marca, String modelo, int anio, Color color,
                                         Condicion condicion, int kilometraje, String dominio,
                                         double precioBase) throws OperacionCanceladaException {
        TipoMotocicleta tipo = entrada.elegirOpcion("Tipo de motocicleta",
                Arrays.asList(TipoMotocicleta.values()));
        int cilindrada = entrada.leerEntero("Cilindrada en cc", 50, 2_000);
        return new Motocicleta(marca, modelo, anio, color, precioBase, condicion,
                kilometraje, dominio, tipo, cilindrada);
    }

    /**
     * Tipos de vehículo que el formulario sabe cargar.
     */
    private enum TipoVehiculo implements Etiquetable {

        AUTOMOVIL("Automóvil"),
        CAMIONETA("Camioneta"),
        MOTOCICLETA("Motocicleta");

        private final String etiqueta;

        TipoVehiculo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        /**
         * @return nombre para mostrar
         */
        public String getEtiqueta() {
            return etiqueta;
        }
    }
}

package ar.edu.tecnicatura.prog2.concesionaria.negocio;

import ar.edu.tecnicatura.prog2.concesionaria.modelo.Automovil;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Camioneta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Cliente;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Color;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Condicion;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.FormaDePago;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Marca;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.Motocicleta;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.TipoCarroceria;
import ar.edu.tecnicatura.prog2.concesionaria.modelo.TipoMotocicleta;

/**
 * Carga un catálogo de demostración para que la aplicación no arranque vacía.
 *
 * <p>Los datos son realistas pero ficticios: sirven para mostrar listados, filtros, ventas y
 * reportes sin tener que cargar doce vehículos a mano cada vez que se prueba el programa.
 * Se cargan pasando por las mismas reglas de negocio que usa el operador, así que si una
 * unidad de ejemplo quedara inconsistente, la aplicación lo detectaría al iniciar.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public final class DatosDemo {

    private DatosDemo() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Carga doce unidades, registra dos ventas y deja una camioneta reservada.
     *
     * @param concesionaria concesionaria destino (debe estar vacía)
     */
    public static void cargar(Concesionaria concesionaria) {
        try {
            concesionaria.registrar(new Automovil(
                    Marca.TOYOTA, "Corolla", 2022, Color.GRIS_PLATA,
                    15_000_000.0, Condicion.USADO, 45_000, "AB123CD",
                    TipoCarroceria.SEDAN, 4));

            concesionaria.registrar(new Automovil(
                    Marca.VOLKSWAGEN, "Gol Trend", 2021, Color.BLANCO,
                    9_800_000.0, Condicion.USADO, 78_000, "AC456EF",
                    TipoCarroceria.HATCHBACK, 5));

            concesionaria.registrar(new Camioneta(
                    Marca.FORD, "Ranger", 2023, Color.NEGRO,
                    32_000_000.0, Condicion.USADO, 32_000, "AD789GH",
                    TipoCarroceria.PICKUP, 1_000.0, Boolean.TRUE));

            concesionaria.registrar(new Automovil(
                    Marca.FIAT, "Cronos", 2026, Color.ROJO,
                    18_500_000.0, Condicion.NUEVO, 0, null,
                    TipoCarroceria.SEDAN, 4));

            concesionaria.registrar(new Automovil(
                    Marca.JEEP, "Renegade", 2026, Color.AZUL,
                    28_900_000.0, Condicion.NUEVO, 0, null,
                    TipoCarroceria.SUV, 5));

            concesionaria.registrar(new Motocicleta(
                    Marca.HONDA, "CB 500F", 2024, Color.ROJO,
                    8_400_000.0, Condicion.USADO, 12_000, "A123BCD",
                    TipoMotocicleta.CALLE, 471));

            concesionaria.registrar(new Motocicleta(
                    Marca.YAMAHA, "FZ 25", 2026, Color.NEGRO,
                    5_900_000.0, Condicion.NUEVO, 0, null,
                    TipoMotocicleta.CALLE, 249));

            concesionaria.registrar(new Camioneta(
                    Marca.CHEVROLET, "S10", 2020, Color.BLANCO,
                    26_500_000.0, Condicion.USADO, 95_000, "AE321ZZ",
                    TipoCarroceria.PICKUP, 1_200.0, Boolean.TRUE));

            concesionaria.registrar(new Automovil(
                    Marca.RENAULT, "Sandero", 2024, Color.BEIGE,
                    13_200_000.0, Condicion.USADO, 20_000, "AF654GH",
                    TipoCarroceria.HATCHBACK, 5));

            concesionaria.registrar(new Motocicleta(
                    Marca.BAJAJ, "Rouser NS 200", 2025, Color.NARANJA,
                    4_300_000.0, Condicion.USADO, 8_000, "AG987HI",
                    TipoMotocicleta.DEPORTIVA, 199));

            concesionaria.registrar(new Automovil(
                    Marca.PEUGEOT, "208", 2026, Color.GRIS_OSCURO,
                    21_400_000.0, Condicion.NUEVO, 0, null,
                    TipoCarroceria.HATCHBACK, 5));

            concesionaria.registrar(new Camioneta(
                    Marca.NISSAN, "Frontier", 2019, Color.GRIS_OSCURO,
                    22_000_000.0, Condicion.USADO, 130_000, "AH111AA",
                    TipoCarroceria.PICKUP, 1_100.0, Boolean.FALSE));

            // Una unidad reservada para mostrar el estado intermedio del circuito comercial.
            concesionaria.reservar("CAM-0001");

            // Dos ventas cerradas: una en efectivo y otra financiada.
            Cliente primeraCompradora = new Cliente("María López", "30111222");
            primeraCompradora.setTelefono("11 4455-6677");
            concesionaria.registrarVenta("AUT-0002", primeraCompradora, FormaDePago.EFECTIVO);

            Cliente segundoComprador = new Cliente("Juan Pérez", "28999888");
            segundoComprador.setEmail("juan.perez@correo.com");
            concesionaria.registrarVenta("MOT-0002", segundoComprador, FormaDePago.FINANCIADO);
        } catch (Exception excepcion) {
            throw new IllegalStateException(
                    "Los datos de demostración no cumplen las reglas de negocio: " + excepcion.getMessage(),
                    excepcion);
        }
    }
}

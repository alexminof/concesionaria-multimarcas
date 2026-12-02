package ar.edu.tecnicatura.prog2.concesionaria.modelo;

import ar.edu.tecnicatura.prog2.concesionaria.util.Formato;

import java.io.Serializable;
import java.util.Objects;

/**
 * Clase base abstracta de todos los vehículos que comercializa la concesionaria.
 *
 * <p><strong>Abstracción:</strong> reúne los datos que la dirección quiere ver de cualquier
 * unidad (marca, modelo, año, color, precio, condición y estado) y deja en manos de cada
 * subclase lo que cambia según el tipo: la carrocería o tipo de moto, el detalle técnico y la
 * forma de depreciarse.</p>
 *
 * <p><strong>Polimorfismo:</strong> {@link #calcularPrecioVenta()} es un método plantilla
 * ({@code final}) que aplica la regla común y delega en {@link #calcularDepreciacion()} la
 * parte variable. La consola llama siempre al mismo método y obtiene el precio correcto para
 * un auto, una camioneta o una moto.</p>
 *
 * <p><strong>JavaBean:</strong> la clase cumple la convención (constructor sin argumentos,
 * atributos privados y pares getter/setter) y además implementa {@link Serializable} para
 * poder persistirse en el futuro sin cambiar el modelo.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 * @see Automovil
 * @see Camioneta
 * @see Motocicleta
 */
public abstract class Vehiculo implements VehiculoVendible, Comparable<Vehiculo>, Serializable {

    /** Identificador de versión para la serialización. */
    private static final long serialVersionUID = 1L;

    /** Año que la concesionaria toma como referencia para calcular antigüedad. */
    public static final int ANIO_REFERENCIA = 2026;

    /** Recargo aplicado a los vehículos 0 km por gastos de entrega y patentamiento. */
    public static final double ALICUOTA_GASTOS_ENTREGA = 0.03;

    private String codigo;
    private Marca marca;
    private String modelo;
    private Integer anio;
    private Color color;
    private Double precioBase;
    private Condicion condicion;
    private Integer kilometraje;
    private String dominio;
    private EstadoComercial estadoComercial;

    /**
     * Constructor sin argumentos requerido por la convención JavaBean y por la serialización.
     */
    protected Vehiculo() {
        this.estadoComercial = EstadoComercial.DISPONIBLE;
    }

    /**
     * Constructor completo usado por las subclases y por los datos de demostración.
     *
     * @param marca       marca comercial
     * @param modelo      nombre comercial del modelo
     * @param anio        año del modelo
     * @param color       color de pintura
     * @param precioBase  precio de lista informado por la terminal
     * @param condicion   nuevo o usado
     * @param kilometraje kilómetros recorridos (0 para 0 km)
     * @param dominio     dominio/patente, puede ser {@code null} en un 0 km
     */
    protected Vehiculo(Marca marca, String modelo, Integer anio, Color color, Double precioBase,
                       Condicion condicion, Integer kilometraje, String dominio) {
        this();
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.color = color;
        this.precioBase = precioBase;
        this.condicion = condicion;
        this.kilometraje = kilometraje;
        this.dominio = dominio;
    }

    // ------------------------------------------------------------------
    // Comportamiento que cada subclase debe definir
    // ------------------------------------------------------------------

    /**
     * Devuelve el tipo comercial del vehículo.
     *
     * @return "Automóvil", "Camioneta" o "Motocicleta"
     */
    public abstract String getTipoVehiculo();

    /**
     * Devuelve el detalle técnico que distingue al tipo (carrocería, carga, cilindrada).
     *
     * @return texto breve para listados y fichas
     */
    public abstract String getDetalleTecnico();

    /**
     * Devuelve el prefijo que usa el generador de códigos internos.
     *
     * @return "AUT", "CAM" o "MOT"
     */
    public abstract String getPrefijoCodigo();

    /**
     * Calcula la depreciación propia del tipo de vehículo.
     *
     * @return fracción entre 0 y 1 (por ejemplo 0.21 para 21 %)
     */
    protected abstract double calcularDepreciacion();

    /**
     * Devuelve el tope de depreciación aceptado para el tipo de vehículo.
     *
     * @return fracción máxima entre 0 y 1
     */
    protected abstract double getDepreciacionMaxima();

    // ------------------------------------------------------------------
    // Reglas de precio (plantilla + polimorfismo)
    // ------------------------------------------------------------------

    /**
     * Calcula el precio de venta al público.
     *
     * <p>Un vehículo 0 km suma {@value #ALICUOTA_GASTOS_ENTREGA} (3 %) de gastos de entrega.
     * Un usado resta la depreciación por antigüedad y kilometraje, limitada por el tope de su
     * tipo. El resultado se redondea a dos decimales para que coincida con lo que se factura.</p>
     *
     * @return precio final de venta
     * @throws IllegalStateException si el vehículo no tiene precio base cargado
     */
    @Override
    public final double calcularPrecioVenta() {
        if (precioBase == null) {
            throw new IllegalStateException("El vehículo no tiene precio base cargado");
        }
        double precio;
        if (condicion != null && condicion.esNuevo()) {
            precio = precioBase * (1 + ALICUOTA_GASTOS_ENTREGA);
        } else {
            precio = precioBase * (1 - getPorcentajeDepreciacion());
        }
        return redondear(precio);
    }

    /**
     * Redondea un importe a dos decimales (redondeo comercial).
     *
     * @param valor importe a redondear
     * @return importe con dos decimales
     */
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /**
     * Devuelve la depreciación efectivamente aplicada al precio.
     *
     * @return fracción entre 0 y 1; 0 para un vehículo 0 km
     */
    public double getPorcentajeDepreciacion() {
        if (condicion == null || condicion.esNuevo()) {
            return 0.0;
        }
        return Math.min(getDepreciacionMaxima(), Math.max(0.0, calcularDepreciacion()));
    }

    /**
     * Cantidad de años transcurridos desde el año del modelo, con mínimo de 1.
     *
     * @return años de antigüedad usados en el cálculo
     */
    protected int antiguedad() {
        int anioModelo = anio == null ? ANIO_REFERENCIA : anio;
        return Math.max(1, ANIO_REFERENCIA - anioModelo);
    }

    /**
     * Kilometraje seguro para los cálculos (nunca {@code null}).
     *
     * @return kilómetros recorridos, o 0 si el dato no está cargado
     */
    protected int kilometrosRecorridos() {
        return kilometraje == null ? 0 : kilometraje;
    }

    // ------------------------------------------------------------------
    // Contrato VehiculoVendible
    // ------------------------------------------------------------------

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean estaDisponible() {
        return estadoComercial == EstadoComercial.DISPONIBLE;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalStateException si la unidad no está disponible
     */
    @Override
    public void reservar() {
        if (!estaDisponible()) {
            throw new IllegalStateException("Solo se puede reservar una unidad disponible");
        }
        this.estadoComercial = EstadoComercial.RESERVADO;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void liberarReserva() {
        if (estadoComercial == EstadoComercial.RESERVADO) {
            this.estadoComercial = EstadoComercial.DISPONIBLE;
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalStateException si la unidad ya fue vendida
     */
    @Override
    public void vender() {
        if (estadoComercial == EstadoComercial.VENDIDO) {
            throw new IllegalStateException("La unidad ya fue vendida");
        }
        this.estadoComercial = EstadoComercial.VENDIDO;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDescripcionCorta() {
        String etiquetaMarca = marca == null ? "Sin marca" : marca.getEtiqueta();
        return etiquetaMarca + " " + modelo + " " + anio;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getFichaComercial() {
        StringBuilder ficha = new StringBuilder();
        ficha.append("Código interno : ").append(texto(codigo)).append('\n');
        ficha.append("Tipo           : ").append(getTipoVehiculo()).append(" · ").append(getDetalleTecnico()).append('\n');
        ficha.append("Marca / Modelo : ").append(marca == null ? "-" : marca.getEtiqueta())
                .append(' ').append(texto(modelo)).append('\n');
        ficha.append("Año / Color    : ").append(anio).append(" · ").append(color == null ? "-" : color.getEtiqueta()).append('\n');
        ficha.append("Condición      : ").append(condicion == null ? "-" : condicion.getEtiqueta()).append('\n');
        ficha.append("Kilometraje    : ").append(getKilometrajeFormateado()).append('\n');
        ficha.append("Dominio        : ").append(getDominioMostrado()).append('\n');
        ficha.append("Estado         : ").append(estadoComercial.getEtiqueta()).append('\n');
        ficha.append("Precio base    : ").append(Formato.moneda(precioBase == null ? 0.0 : precioBase)).append('\n');
        ficha.append("Precio de venta: ").append(Formato.moneda(calcularPrecioVenta())).append('\n');
        if (condicion != null && !condicion.esNuevo()) {
            ficha.append("Depreciación   : ").append(Formato.porcentaje(getPorcentajeDepreciacion()))
                    .append(" (").append(antiguedad()).append(" año/s, ")
                    .append(Formato.entero(kilometrosRecorridos())).append(" km)").append('\n');
        } else {
            ficha.append("Gastos de entrega: ").append(Formato.porcentaje(ALICUOTA_GASTOS_ENTREGA)).append('\n');
        }
        return ficha.toString();
    }

    // ------------------------------------------------------------------
    // Presentación
    // ------------------------------------------------------------------

    /**
     * Devuelve el kilometraje listo para mostrar.
     *
     * @return texto como "45.000 km"
     */
    public String getKilometrajeFormateado() {
        return Formato.entero(kilometrosRecorridos()) + " km";
    }

    /**
     * Devuelve el dominio o un texto de reemplazo cuando el vehículo es 0 km.
     *
     * @return dominio normalizado o "Sin dominio"
     */
    public String getDominioMostrado() {
        return dominio == null || dominio.trim().isEmpty() ? "Sin dominio" : dominio;
    }

    /**
     * Devuelve el precio de venta formateado como moneda.
     *
     * @return texto como "$ 15.450.000,00"
     */
    public String getPrecioVentaFormateado() {
        return Formato.moneda(calcularPrecioVenta());
    }

    /**
     * Resumen de una línea usado en listados y mensajes.
     *
     * @return texto con marca, modelo, año, condición y precio
     */
    @Override
    public String toString() {
        return getDescripcionCorta() + " · " + (condicion == null ? "-" : condicion.getEtiqueta())
                + " · " + getPrecioVentaFormateado();
    }

    private static String texto(String valor) {
        return valor == null || valor.trim().isEmpty() ? "-" : valor;
    }

    // ------------------------------------------------------------------
    // Métodos esenciales sobrescritos
    // ------------------------------------------------------------------

    /**
     * Dos vehículos son iguales cuando comparten el código interno.
     *
     * <p>Se compara el código y no los atributos porque dos unidades idénticas (mismo modelo,
     * color y año) son dos objetos distintos del inventario.</p>
     *
     * @param objeto objeto a comparar
     * @return {@code true} si representan la misma unidad registrada
     */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Vehiculo)) {
            return false;
        }
        Vehiculo otro = (Vehiculo) objeto;
        return codigo != null && codigo.equals(otro.codigo);
    }

    /**
     * Hash coherente con {@link #equals(Object)}.
     *
     * @return hash del código interno, o identidad de memoria si aún no tiene código
     */
    @Override
    public int hashCode() {
        return codigo == null ? System.identityHashCode(this) : Objects.hash(codigo);
    }

    /**
     * Orden natural del catálogo: de menor a mayor precio de venta y, a igual precio, por
     * marca y modelo.
     *
     * @param otro vehículo contra el que se compara
     * @return negativo, cero o positivo según el orden
     */
    @Override
    public int compareTo(Vehiculo otro) {
        int comparacion = Double.compare(this.calcularPrecioVenta(), otro.calcularPrecioVenta());
        if (comparacion != 0) {
            return comparacion;
        }
        comparacion = this.marca.name().compareTo(otro.marca.name());
        if (comparacion != 0) {
            return comparacion;
        }
        return this.modelo.compareToIgnoreCase(otro.modelo);
    }

    // ------------------------------------------------------------------
    // Accesores (JavaBean)
    // ------------------------------------------------------------------

    /**
     * @return código interno único
     */
    @Override
    public String getCodigo() {
        return codigo;
    }

    /**
     * Asigna el código interno. Lo hace la capa de negocio al registrar la unidad.
     *
     * @param codigo código generado
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * @return marca comercial
     */
    public Marca getMarca() {
        return marca;
    }

    /**
     * @param marca marca comercial (obligatoria)
     */
    public void setMarca(Marca marca) {
        this.marca = Objects.requireNonNull(marca, "La marca es obligatoria");
    }

    /**
     * @return modelo comercial
     */
    public String getModelo() {
        return modelo;
    }

    /**
     * @param modelo modelo comercial (obligatorio)
     */
    public void setModelo(String modelo) {
        this.modelo = Objects.requireNonNull(modelo, "El modelo es obligatorio");
    }

    /**
     * @return año del modelo
     */
    public Integer getAnio() {
        return anio;
    }

    /**
     * @param anio año del modelo (obligatorio)
     */
    public void setAnio(Integer anio) {
        this.anio = Objects.requireNonNull(anio, "El año es obligatorio");
    }

    /**
     * @return color de pintura
     */
    public Color getColor() {
        return color;
    }

    /**
     * @param color color de pintura (obligatorio)
     */
    public void setColor(Color color) {
        this.color = Objects.requireNonNull(color, "El color es obligatorio");
    }

    /**
     * @return precio de lista sin ajustes
     */
    public Double getPrecioBase() {
        return precioBase;
    }

    /**
     * @param precioBase precio de lista (obligatorio y positivo)
     */
    public void setPrecioBase(Double precioBase) {
        if (precioBase == null || precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor que cero");
        }
        this.precioBase = precioBase;
    }

    /**
     * @return condición comercial
     */
    public Condicion getCondicion() {
        return condicion;
    }

    /**
     * @param condicion condición comercial (obligatoria)
     */
    public void setCondicion(Condicion condicion) {
        this.condicion = Objects.requireNonNull(condicion, "La condición es obligatoria");
    }

    /**
     * @return kilómetros recorridos
     */
    public Integer getKilometraje() {
        return kilometraje;
    }

    /**
     * @param kilometraje kilómetros recorridos (no puede ser negativo)
     */
    public void setKilometraje(Integer kilometraje) {
        if (kilometraje == null || kilometraje < 0) {
            throw new IllegalArgumentException("El kilometraje no puede ser negativo");
        }
        this.kilometraje = kilometraje;
    }

    /**
     * @return dominio o patente, puede ser {@code null}
     */
    public String getDominio() {
        return dominio;
    }

    /**
     * @param dominio dominio o patente, puede ser {@code null}
     */
    public void setDominio(String dominio) {
        this.dominio = dominio == null || dominio.trim().isEmpty() ? null : dominio.trim();
    }

    /**
     * @return estado comercial actual
     */
    public EstadoComercial getEstadoComercial() {
        return estadoComercial;
    }

    /**
     * @param estadoComercial estado comercial a asignar
     */
    public void setEstadoComercial(EstadoComercial estadoComercial) {
        this.estadoComercial = Objects.requireNonNull(estadoComercial, "El estado comercial es obligatorio");
    }
}

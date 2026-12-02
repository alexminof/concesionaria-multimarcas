package ar.edu.tecnicatura.prog2.concesionaria.modelo;

import ar.edu.tecnicatura.prog2.concesionaria.util.Formato;

/**
 * Motocicleta: calle, deportiva, scooter, enduro, trail, custom o de trabajo.
 *
 * <p>Es el tipo que más rápido se deprecia y el que más peso le da al kilometraje, porque
 * muchas unidades se usan a diario como herramienta de trabajo. La cilindrada se informa en
 * centímetros cúbicos.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class Motocicleta extends Vehiculo {

    private static final long serialVersionUID = 1L;

    /** Depreciación anual base de una motocicleta. */
    private static final double TASA_ANUAL = 0.090;

    /** Depreciación adicional por cada 10.000 km recorridos. */
    private static final double TASA_POR_10_MIL_KM = 0.0040;

    /** Tope de depreciación acumulada. */
    private static final double TOPE_DEPRECIACION = 0.55;

    private TipoMotocicleta tipo;
    private Integer cilindradaCc;

    /**
     * Constructor sin argumentos requerido por la convención JavaBean.
     */
    public Motocicleta() {
        super();
    }

    /**
     * Construye una motocicleta completa.
     *
     * @param marca        marca comercial
     * @param modelo       modelo
     * @param anio         año
     * @param color        color
     * @param precioBase   precio de lista
     * @param condicion    nuevo o usado
     * @param kilometraje  kilómetros recorridos
     * @param dominio      dominio o patente
     * @param tipo         tipo de motocicleta
     * @param cilindradaCc cilindrada en centímetros cúbicos
     */
    public Motocicleta(Marca marca, String modelo, Integer anio, Color color, Double precioBase,
                       Condicion condicion, Integer kilometraje, String dominio,
                       TipoMotocicleta tipo, Integer cilindradaCc) {
        super(marca, modelo, anio, color, precioBase, condicion, kilometraje, dominio);
        this.tipo = tipo;
        this.cilindradaCc = cilindradaCc;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTipoVehiculo() {
        return "Motocicleta";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDetalleTecnico() {
        String categoria = tipo == null ? "Tipo sin definir" : tipo.getEtiqueta();
        String cilindrada = cilindradaCc == null ? "cilindrada sin definir"
                : Formato.entero(cilindradaCc) + " cc";
        return categoria + " · " + cilindrada;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPrefijoCodigo() {
        return "MOT";
    }

    /**
     * Depreciación = 9 % por año de antigüedad + 0,40 % por cada 10.000 km.
     *
     * @return fracción de depreciación sin aplicar el tope
     */
    @Override
    protected double calcularDepreciacion() {
        return TASA_ANUAL * antiguedad() + TASA_POR_10_MIL_KM * (kilometrosRecorridos() / 10_000.0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected double getDepreciacionMaxima() {
        return TOPE_DEPRECIACION;
    }

    /**
     * @return tipo de motocicleta
     */
    public TipoMotocicleta getTipo() {
        return tipo;
    }

    /**
     * @param tipo tipo de motocicleta (obligatorio)
     */
    public void setTipo(TipoMotocicleta tipo) {
        this.tipo = tipo;
    }

    /**
     * @return cilindrada en centímetros cúbicos
     */
    public Integer getCilindradaCc() {
        return cilindradaCc;
    }

    /**
     * @param cilindradaCc cilindrada en centímetros cúbicos
     */
    public void setCilindradaCc(Integer cilindradaCc) {
        this.cilindradaCc = cilindradaCc;
    }
}

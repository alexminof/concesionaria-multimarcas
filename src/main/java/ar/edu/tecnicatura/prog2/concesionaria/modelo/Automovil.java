package ar.edu.tecnicatura.prog2.concesionaria.modelo;

/**
 * Automóvil de pasajeros: sedán, hatchback, SUV, coupé, convertible o familiar.
 *
 * <p>Aporta al catálogo la carrocería y la cantidad de puertas, y define su propia curva de
 * depreciación (la más "estándar" del mercado).</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class Automovil extends Vehiculo {

    private static final long serialVersionUID = 1L;

    /** Depreciación anual base de un automóvil. */
    private static final double TASA_ANUAL = 0.060;

    /** Depreciación adicional por cada 10.000 km recorridos. */
    private static final double TASA_POR_10_MIL_KM = 0.0025;

    /** Tope de depreciación acumulada. */
    private static final double TOPE_DEPRECIACION = 0.45;

    private TipoCarroceria carroceria;
    private Integer cantidadPuertas;

    /**
     * Constructor sin argumentos requerido por la convención JavaBean.
     */
    public Automovil() {
        super();
    }

    /**
     * Construye un automóvil completo.
     *
     * @param marca          marca comercial
     * @param modelo         modelo
     * @param anio           año
     * @param color          color
     * @param precioBase     precio de lista
     * @param condicion      nuevo o usado
     * @param kilometraje    kilómetros recorridos
     * @param dominio        dominio o patente
     * @param carroceria     tipo de carrocería
     * @param cantidadPuertas cantidad de puertas
     */
    public Automovil(Marca marca, String modelo, Integer anio, Color color, Double precioBase,
                     Condicion condicion, Integer kilometraje, String dominio,
                     TipoCarroceria carroceria, Integer cantidadPuertas) {
        super(marca, modelo, anio, color, precioBase, condicion, kilometraje, dominio);
        this.carroceria = carroceria;
        this.cantidadPuertas = cantidadPuertas;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTipoVehiculo() {
        return "Automóvil";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDetalleTecnico() {
        String tipo = carroceria == null ? "Carrocería sin definir" : carroceria.getEtiqueta();
        return tipo + " · " + (cantidadPuertas == null ? "?" : cantidadPuertas) + " puertas";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPrefijoCodigo() {
        return "AUT";
    }

    /**
     * Depreciación = 6 % por año de antigüedad + 0,25 % por cada 10.000 km.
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
     * @return tipo de carrocería
     */
    public TipoCarroceria getCarroceria() {
        return carroceria;
    }

    /**
     * @param carroceria tipo de carrocería (obligatorio)
     */
    public void setCarroceria(TipoCarroceria carroceria) {
        this.carroceria = carroceria;
    }

    /**
     * @return cantidad de puertas
     */
    public Integer getCantidadPuertas() {
        return cantidadPuertas;
    }

    /**
     * @param cantidadPuertas cantidad de puertas (obligatoria)
     */
    public void setCantidadPuertas(Integer cantidadPuertas) {
        this.cantidadPuertas = cantidadPuertas;
    }
}

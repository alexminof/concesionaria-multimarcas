package ar.edu.tecnicatura.prog2.concesionaria.modelo;

import ar.edu.tecnicatura.prog2.concesionaria.util.Formato;

/**
 * Camioneta: pick-up, furgón o SUV con capacidad de carga.
 *
 * <p>Las camionetas conservan mejor su valor que un automóvil, por eso su curva de
 * depreciación es más suave. La capacidad de carga y la doble cabina son datos comerciales
 * relevantes para el comprador y se muestran en la ficha.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class Camioneta extends Vehiculo {

    private static final long serialVersionUID = 1L;

    /** Depreciación anual base de una camioneta. */
    private static final double TASA_ANUAL = 0.045;

    /** Depreciación adicional por cada 10.000 km recorridos. */
    private static final double TASA_POR_10_MIL_KM = 0.0015;

    /** Tope de depreciación acumulada. */
    private static final double TOPE_DEPRECIACION = 0.35;

    private TipoCarroceria carroceria;
    private Double capacidadCargaKg;
    private Boolean dobleCabina;

    /**
     * Constructor sin argumentos requerido por la convención JavaBean.
     */
    public Camioneta() {
        super();
    }

    /**
     * Construye una camioneta completa.
     *
     * @param marca            marca comercial
     * @param modelo           modelo
     * @param anio             año
     * @param color            color
     * @param precioBase       precio de lista
     * @param condicion        nuevo o usado
     * @param kilometraje      kilómetros recorridos
     * @param dominio          dominio o patente
     * @param carroceria       pick-up, furgón o SUV
     * @param capacidadCargaKg capacidad de carga en kilogramos
     * @param dobleCabina      {@code true} si tiene doble cabina
     */
    public Camioneta(Marca marca, String modelo, Integer anio, Color color, Double precioBase,
                     Condicion condicion, Integer kilometraje, String dominio,
                     TipoCarroceria carroceria, Double capacidadCargaKg, Boolean dobleCabina) {
        super(marca, modelo, anio, color, precioBase, condicion, kilometraje, dominio);
        this.carroceria = carroceria;
        this.capacidadCargaKg = capacidadCargaKg;
        this.dobleCabina = dobleCabina;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTipoVehiculo() {
        return "Camioneta";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDetalleTecnico() {
        String tipo = carroceria == null ? "Carrocería sin definir" : carroceria.getEtiqueta();
        String carga = capacidadCargaKg == null ? "carga sin definir"
                : Formato.entero(Math.round(capacidadCargaKg)) + " kg de carga";
        String cabina = Boolean.TRUE.equals(dobleCabina) ? "doble cabina" : "cabina simple";
        return tipo + " · " + carga + " · " + cabina;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPrefijoCodigo() {
        return "CAM";
    }

    /**
     * Depreciación = 4,5 % por año de antigüedad + 0,15 % por cada 10.000 km.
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
     * @param carroceria tipo de carrocería (debe ser pick-up, furgón o SUV)
     */
    public void setCarroceria(TipoCarroceria carroceria) {
        this.carroceria = carroceria;
    }

    /**
     * @return capacidad de carga en kilogramos
     */
    public Double getCapacidadCargaKg() {
        return capacidadCargaKg;
    }

    /**
     * @param capacidadCargaKg capacidad de carga en kilogramos
     */
    public void setCapacidadCargaKg(Double capacidadCargaKg) {
        this.capacidadCargaKg = capacidadCargaKg;
    }

    /**
     * @return {@code true} si tiene doble cabina
     */
    public Boolean getDobleCabina() {
        return dobleCabina;
    }

    /**
     * @param dobleCabina indica si tiene doble cabina
     */
    public void setDobleCabina(Boolean dobleCabina) {
        this.dobleCabina = dobleCabina;
    }
}

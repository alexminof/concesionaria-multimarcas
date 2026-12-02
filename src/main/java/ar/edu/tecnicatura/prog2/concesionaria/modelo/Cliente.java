package ar.edu.tecnicatura.prog2.concesionaria.modelo;

import java.io.Serializable;
import java.util.Objects;

/**
 * Datos del comprador de una unidad.
 *
 * <p><strong>Patrón JavaBean:</strong> tiene constructor sin argumentos, atributos privados y
 * un par getter/setter por cada uno, además de implementar {@link Serializable}. Ese formato
 * es el que esperan frameworks de persistencia y bibliotecas de mapeo, y por eso se usa para
 * una entidad que podría guardarse en una base de datos.</p>
 *
 * @author Cátedra Programación II
 * @version 1.0
 */
public class Cliente implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private String documento;
    private String telefono;
    private String email;

    /**
     * Crea un cliente vacío, tal como exige la convención JavaBean.
     */
    public Cliente() {
    }

    /**
     * Crea un cliente con los datos mínimos para registrar una venta.
     *
     * @param nombre    nombre y apellido
     * @param documento DNI o CUIT
     */
    public Cliente(String nombre, String documento) {
        this.nombre = nombre;
        this.documento = documento;
    }

    /**
     * @return nombre y apellido del comprador
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @param nombre nombre y apellido del comprador
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * @return documento del comprador
     */
    public String getDocumento() {
        return documento;
    }

    /**
     * @param documento DNI o CUIT del comprador
     */
    public void setDocumento(String documento) {
        this.documento = documento;
    }

    /**
     * @return teléfono de contacto, puede ser {@code null}
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * @param telefono teléfono de contacto
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * @return correo electrónico, puede ser {@code null}
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email correo electrónico
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Dos clientes se consideran la misma persona si coinciden en el documento.
     *
     * @param objeto objeto a comparar
     * @return {@code true} si es un cliente con el mismo documento
     */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Cliente)) {
            return false;
        }
        Cliente otro = (Cliente) objeto;
        return documento != null && documento.equals(otro.documento);
    }

    /**
     * @return hash del documento
     */
    @Override
    public int hashCode() {
        return Objects.hash(documento);
    }

    /**
     * @return nombre y documento del comprador
     */
    @Override
    public String toString() {
        return nombre + " (Doc. " + documento + ")";
    }
}

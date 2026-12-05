package com.barberpro.entities;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

/**
 * Servicio incluido en una cita. Guarda una COPIA del precio y la duracion
 * acordados en el momento de crear la cita (por si luego cambia el catalogo).
 */
@Entity
@Table(name = "cita_servicio")
public class CitaServicio {

    @EmbeddedId
    private CitaServicioId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("citaId")
    @JoinColumn(name = "id_cita")
    private Cita cita;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("servicioId")
    @JoinColumn(name = "id_servicio")
    private Servicio servicio;

    @Column(name = "precio_aplicado", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioAplicado;

    @Column(name = "duracion_aplicada", nullable = false)
    private Integer duracionAplicada;

    public CitaServicioId getId() {
        return id;
    }

    public void setId(CitaServicioId id) {
        this.id = id;
    }

    public Cita getCita() {
        return cita;
    }

    public void setCita(Cita cita) {
        this.cita = cita;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public BigDecimal getPrecioAplicado() {
        return precioAplicado;
    }

    public void setPrecioAplicado(BigDecimal precioAplicado) {
        this.precioAplicado = precioAplicado;
    }

    public Integer getDuracionAplicada() {
        return duracionAplicada;
    }

    public void setDuracionAplicada(Integer duracionAplicada) {
        this.duracionAplicada = duracionAplicada;
    }
}

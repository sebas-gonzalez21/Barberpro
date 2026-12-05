package com.barberpro.entities;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Clave compuesta de la tabla cita_servicio (id_cita + id_servicio). */
@Embeddable
public class CitaServicioId implements Serializable {

    @Column(name = "id_cita")
    private Integer citaId;

    @Column(name = "id_servicio")
    private Integer servicioId;

    public CitaServicioId() {
    }

    public CitaServicioId(Integer citaId, Integer servicioId) {
        this.citaId = citaId;
        this.servicioId = servicioId;
    }

    public Integer getCitaId() {
        return citaId;
    }

    public void setCitaId(Integer citaId) {
        this.citaId = citaId;
    }

    public Integer getServicioId() {
        return servicioId;
    }

    public void setServicioId(Integer servicioId) {
        this.servicioId = servicioId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CitaServicioId that)) {
            return false;
        }
        return Objects.equals(citaId, that.citaId) && Objects.equals(servicioId, that.servicioId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(citaId, servicioId);
    }
}

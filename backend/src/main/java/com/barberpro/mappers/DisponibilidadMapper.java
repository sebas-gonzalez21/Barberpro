package com.barberpro.mappers;

import org.springframework.stereotype.Component;

import com.barberpro.dtos.DisponibilidadRequest;
import com.barberpro.dtos.DisponibilidadResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.DisponibilidadBarbero;

/** Convierte entre la entidad DisponibilidadBarbero y sus DTOs. */
@Component
public class DisponibilidadMapper {

    public DisponibilidadBarbero aEntidad(DisponibilidadRequest solicitud, Barbero barbero) {
        DisponibilidadBarbero disponibilidad = new DisponibilidadBarbero();
        disponibilidad.setBarbero(barbero);
        aplicarCambios(disponibilidad, solicitud);
        if (solicitud.activo() == null) {
            disponibilidad.setActivo(Boolean.TRUE);
        }
        return disponibilidad;
    }

    public void aplicarCambios(DisponibilidadBarbero disponibilidad, DisponibilidadRequest solicitud) {
        disponibilidad.setDiaSemana(solicitud.diaSemana());
        disponibilidad.setHoraInicio(solicitud.horaInicio());
        disponibilidad.setHoraFin(solicitud.horaFin());
        disponibilidad.setTipo(solicitud.tipo().trim().toUpperCase());
        if (solicitud.activo() != null) {
            disponibilidad.setActivo(solicitud.activo());
        }
    }

    public DisponibilidadResponse aRespuesta(DisponibilidadBarbero disponibilidad) {
        return new DisponibilidadResponse(
                disponibilidad.getId(),
                disponibilidad.getBarbero().getId(),
                disponibilidad.getDiaSemana(),
                disponibilidad.getHoraInicio(),
                disponibilidad.getHoraFin(),
                disponibilidad.getTipo(),
                disponibilidad.getActivo());
    }
}

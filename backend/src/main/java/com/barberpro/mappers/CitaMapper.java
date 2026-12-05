package com.barberpro.mappers;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.barberpro.dtos.CitaResponse;
import com.barberpro.dtos.CitaResponse.ServicioAplicado;
import com.barberpro.entities.Cita;
import com.barberpro.entities.CitaServicio;

/** Convierte la entidad Cita a su DTO de respuesta. */
@Component
public class CitaMapper {

    public CitaResponse aRespuesta(Cita cita) {
        List<ServicioAplicado> servicios = cita.getServicios().stream()
                .map(this::aServicioAplicado)
                .toList();

        BigDecimal total = cita.getServicios().stream()
                .map(CitaServicio::getPrecioAplicado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CitaResponse(
                cita.getId(),
                cita.getCliente().getId(),
                cita.getCliente().getNombreCompleto(),
                cita.getBarbero().getId(),
                cita.getBarbero().getUsuario().getNombreCompleto(),
                cita.getFecha(),
                cita.getHora(),
                cita.getHoraFin(),
                cita.getDuracionTotalMinutos(),
                cita.getEstado(),
                cita.getObservaciones(),
                total,
                servicios);
    }

    private ServicioAplicado aServicioAplicado(CitaServicio detalle) {
        return new ServicioAplicado(
                detalle.getServicio().getId(),
                detalle.getServicio().getNombre(),
                detalle.getPrecioAplicado(),
                detalle.getDuracionAplicada());
    }
}

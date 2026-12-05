package com.barberpro.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Datos de una cita que se devuelven al frontend. */
public record CitaResponse(
        Integer id,
        Integer clienteId,
        String clienteNombre,
        Integer barberoId,
        String barberoNombre,
        LocalDate fecha,
        LocalTime hora,
        LocalTime horaFin,
        Integer duracionTotalMinutos,
        String estado,
        String observaciones,
        BigDecimal total,
        List<ServicioAplicado> servicios
) {

    public record ServicioAplicado(
            Integer servicioId,
            String nombre,
            BigDecimal precioAplicado,
            Integer duracionAplicada
    ) {
    }
}

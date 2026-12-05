package com.barberpro.dtos;

import java.time.LocalTime;

/** Datos de un bloque de disponibilidad que se devuelven al frontend. */
public record DisponibilidadResponse(
        Integer id,
        Integer barberoId,
        Integer diaSemana,
        LocalTime horaInicio,
        LocalTime horaFin,
        String tipo,
        Boolean activo
) {
}

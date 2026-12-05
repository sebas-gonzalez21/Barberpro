package com.barberpro.dtos;

import java.time.LocalTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Datos para crear o actualizar un bloque de disponibilidad.
 * diaSemana: 1=lunes ... 7=domingo. tipo: TRABAJO o DESCANSO.
 */
public record DisponibilidadRequest(

        @NotNull(message = "El barbero es obligatorio")
        Integer barberoId,

        @NotNull(message = "El dia de la semana es obligatorio")
        @Min(value = 1, message = "El dia debe estar entre 1 (lunes) y 7 (domingo)")
        @Max(value = 7, message = "El dia debe estar entre 1 (lunes) y 7 (domingo)")
        Integer diaSemana,

        @NotNull(message = "La hora de inicio es obligatoria")
        LocalTime horaInicio,

        @NotNull(message = "La hora de fin es obligatoria")
        LocalTime horaFin,

        @NotBlank(message = "El tipo es obligatorio")
        @Pattern(regexp = "TRABAJO|DESCANSO", message = "El tipo debe ser TRABAJO o DESCANSO")
        String tipo,

        Boolean activo
) {
}

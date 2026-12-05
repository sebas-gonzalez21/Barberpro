package com.barberpro.dtos;

import jakarta.validation.constraints.NotBlank;

/** Nuevo estado para una cita (PENDIENTE, CONFIRMADA, COMPLETADA o CANCELADA). */
public record CambioEstadoRequest(

        @NotBlank(message = "El estado es obligatorio")
        String estado
) {
}

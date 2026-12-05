package com.barberpro.dtos;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato estandar de error de la API.
 * No expone nunca contrasenas ni informacion sensible.
 */
public record ApiError(
        int estado,
        String mensaje,
        Map<String, String> detalles,
        LocalDateTime timestamp
) {
    public static ApiError de(int estado, String mensaje) {
        return new ApiError(estado, mensaje, Map.of(), LocalDateTime.now());
    }
}

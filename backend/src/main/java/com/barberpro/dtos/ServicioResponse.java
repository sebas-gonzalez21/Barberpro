package com.barberpro.dtos;

import java.math.BigDecimal;

/** Datos de un servicio que se devuelven al frontend. */
public record ServicioResponse(
        Integer id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer duracionMinutos,
        Boolean activo
) {
}

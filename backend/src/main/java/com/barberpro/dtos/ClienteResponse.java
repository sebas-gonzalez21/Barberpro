package com.barberpro.dtos;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Datos de un cliente que se devuelven al frontend. */
public record ClienteResponse(
        Integer id,
        String nombreCompleto,
        String telefono,
        String correo,
        LocalDate fechaNacimiento,
        String notas,
        boolean tieneCuenta,
        LocalDateTime fechaRegistro
) {
}

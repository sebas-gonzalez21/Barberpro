package com.barberpro.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Datos de un pago que se devuelven al frontend. */
public record PagoResponse(
        Integer id,
        Integer citaId,
        LocalDate fechaCita,
        String clienteNombre,
        String barberoNombre,
        BigDecimal monto,
        String metodoPago,
        String estado,
        LocalDateTime fechaPago
) {
}

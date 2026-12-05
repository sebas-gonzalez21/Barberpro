package com.barberpro.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Datos para registrar el pago de una cita completada.
 * "monto" es opcional: si no se envia, se usa el total de la cita.
 */
public record PagoRequest(

        @NotNull(message = "La cita es obligatoria")
        Integer citaId,

        @NotBlank(message = "El metodo de pago es obligatorio")
        @Pattern(regexp = "EFECTIVO|TARJETA|TRANSFERENCIA",
                message = "El metodo debe ser EFECTIVO, TARJETA o TRANSFERENCIA")
        String metodoPago,

        @DecimalMin(value = "0.0", message = "El monto no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "El monto admite hasta 8 enteros y 2 decimales")
        BigDecimal monto
) {
}

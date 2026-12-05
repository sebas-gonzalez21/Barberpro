package com.barberpro.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Ingresos (pagos con estado PAGADO) en un rango de fechas. */
public record IngresosResponse(LocalDate desde, LocalDate hasta, BigDecimal total) {
}

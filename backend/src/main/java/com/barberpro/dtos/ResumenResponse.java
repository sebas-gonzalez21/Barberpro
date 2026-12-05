package com.barberpro.dtos;

import java.math.BigDecimal;
import java.util.Map;

/** Resumen general para el dashboard de reportes. */
public record ResumenResponse(
        long totalCitas,
        long citasHoy,
        Map<String, Long> citasPorEstado,
        BigDecimal ingresosTotales,
        long totalClientes,
        long totalBarberos,
        long totalServicios
) {
}

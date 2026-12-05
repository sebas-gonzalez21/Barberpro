package com.barberpro.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberpro.dtos.IngresosResponse;
import com.barberpro.dtos.ResumenResponse;
import com.barberpro.dtos.ServicioPopularResponse;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.CitaRepository;
import com.barberpro.repositories.CitaServicioRepository;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.PagoRepository;
import com.barberpro.repositories.ServicioRepository;

/** Metricas y reportes para el dashboard administrativo. */
@Service
public class ReporteService {

    private final CitaRepository citaRepository;
    private final PagoRepository pagoRepository;
    private final ClienteRepository clienteRepository;
    private final BarberoRepository barberoRepository;
    private final ServicioRepository servicioRepository;
    private final CitaServicioRepository citaServicioRepository;

    public ReporteService(CitaRepository citaRepository,
                          PagoRepository pagoRepository,
                          ClienteRepository clienteRepository,
                          BarberoRepository barberoRepository,
                          ServicioRepository servicioRepository,
                          CitaServicioRepository citaServicioRepository) {
        this.citaRepository = citaRepository;
        this.pagoRepository = pagoRepository;
        this.clienteRepository = clienteRepository;
        this.barberoRepository = barberoRepository;
        this.servicioRepository = servicioRepository;
        this.citaServicioRepository = citaServicioRepository;
    }

    @Transactional(readOnly = true)
    public ResumenResponse resumen() {
        long totalCitas = citaRepository.count();
        long citasHoy = citaRepository.countByFecha(LocalDate.now());

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (Object[] fila : citaRepository.contarPorEstado()) {
            porEstado.put((String) fila[0], ((Number) fila[1]).longValue());
        }

        BigDecimal ingresos = pagoRepository.sumIngresos();

        return new ResumenResponse(
                totalCitas,
                citasHoy,
                porEstado,
                ingresos,
                clienteRepository.count(),
                barberoRepository.count(),
                servicioRepository.count());
    }

    @Transactional(readOnly = true)
    public List<ServicioPopularResponse> serviciosPopulares() {
        return citaServicioRepository.contarPorServicio().stream()
                .map(fila -> new ServicioPopularResponse((String) fila[0], ((Number) fila[1]).longValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public IngresosResponse ingresos(LocalDate desde, LocalDate hasta) {
        LocalDate inicio = (desde != null) ? desde : LocalDate.now().withDayOfMonth(1);
        LocalDate fin = (hasta != null) ? hasta : LocalDate.now();

        BigDecimal total = pagoRepository.sumIngresosEntre(
                inicio.atStartOfDay(), fin.plusDays(1).atStartOfDay());

        return new IngresosResponse(inicio, fin, total);
    }
}

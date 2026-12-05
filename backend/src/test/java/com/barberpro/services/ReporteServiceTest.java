package com.barberpro.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.barberpro.dtos.IngresosResponse;
import com.barberpro.dtos.ResumenResponse;
import com.barberpro.dtos.ServicioPopularResponse;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.CitaRepository;
import com.barberpro.repositories.CitaServicioRepository;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.PagoRepository;
import com.barberpro.repositories.ServicioRepository;

/** Pruebas unitarias del ReporteService. */
@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock private CitaRepository citaRepository;
    @Mock private PagoRepository pagoRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private BarberoRepository barberoRepository;
    @Mock private ServicioRepository servicioRepository;
    @Mock private CitaServicioRepository citaServicioRepository;

    @InjectMocks
    private ReporteService reporteService;

    @Test
    void resumen_debeContarCitasTotalesYHoy() {
        when(citaRepository.count()).thenReturn(100L);
        when(citaRepository.countByFecha(java.time.LocalDate.now())).thenReturn(5L);

        Map<String, Long> porEstado = new LinkedHashMap<>();
        porEstado.put("PENDIENTE", 10L);
        porEstado.put("COMPLETADA", 80L);
        porEstado.put("CANCELADA", 10L);
        List<Object[]> filasEstado = porEstado.entrySet().stream()
                .map(e -> new Object[]{e.getKey(), e.getValue()})
                .toList();
        when(citaRepository.contarPorEstado()).thenReturn(filasEstado);

        when(pagoRepository.sumIngresos()).thenReturn(new BigDecimal("2500000.00"));
        when(clienteRepository.count()).thenReturn(50L);
        when(barberoRepository.count()).thenReturn(5L);
        when(servicioRepository.count()).thenReturn(8L);

        ResumenResponse resumen = reporteService.resumen();

        assertThat(resumen.totalCitas()).isEqualTo(100);
        assertThat(resumen.citasHoy()).isEqualTo(5);
        assertThat(resumen.citasPorEstado().get("PENDIENTE")).isEqualTo(10L);
        assertThat(resumen.citasPorEstado().get("COMPLETADA")).isEqualTo(80L);
        assertThat(resumen.citasPorEstado().get("CANCELADA")).isEqualTo(10L);
        assertThat(resumen.ingresosTotales()).isEqualByComparingTo("2500000.00");
        assertThat(resumen.totalClientes()).isEqualTo(50);
        assertThat(resumen.totalBarberos()).isEqualTo(5);
        assertThat(resumen.totalServicios()).isEqualTo(8);
    }

    @Test
    void serviciosPopulares_debeListarServiciosConConteo() {
        List<Object[]> filas = List.of(
                new Object[]{"Corte de cabello", 45L},
                new Object[]{"Afeitado de barba", 30L},
                new Object[]{"Peinado infantil", 12L}
        );
        when(citaServicioRepository.contarPorServicio()).thenReturn(filas);

        List<ServicioPopularResponse> populares = reporteService.serviciosPopulares();

        assertThat(populares).hasSize(3);
        assertThat(populares.get(0).nombre()).isEqualTo("Corte de cabello");
        assertThat(populares.get(0).cantidad()).isEqualTo(45L);
        assertThat(populares.get(1).nombre()).isEqualTo("Afeitado de barba");
        assertThat(populares.get(1).cantidad()).isEqualTo(30L);
        assertThat(populares.get(2).nombre()).isEqualTo("Peinado infantil");
        assertThat(populares.get(2).cantidad()).isEqualTo(12L);
    }

    @Test
    void ingresos_conFechas_debeSumarEntreRango() {
        LocalDate desde = LocalDate.of(2026, 1, 1);
        LocalDate hasta = LocalDate.of(2026, 1, 31);

        when(pagoRepository.sumIngresosEntre(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("1500000.00"));

        IngresosResponse ingresos = reporteService.ingresos(desde, hasta);

        assertThat(ingresos.desde()).isEqualTo(desde);
        assertThat(ingresos.hasta()).isEqualTo(hasta);
        assertThat(ingresos.total()).isEqualByComparingTo("1500000.00");
    }

    @Test
    void ingresos_sinFechas_debeUsarMesActual() {
        LocalDate primerDia = LocalDate.now().withDayOfMonth(1);
        LocalDate hoy = LocalDate.now();

        when(pagoRepository.sumIngresosEntre(
                any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("0.00"));

        IngresosResponse ingresos = reporteService.ingresos(null, null);

        assertThat(ingresos.desde()).isEqualTo(primerDia);
        assertThat(ingresos.hasta()).isEqualTo(hoy);
        assertThat(ingresos.total()).isEqualByComparingTo("0.00");
    }
}

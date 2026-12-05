package com.barberpro.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.barberpro.dtos.ServicioRequest;
import com.barberpro.dtos.ServicioResponse;
import com.barberpro.entities.Servicio;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.mappers.ServicioMapper;
import com.barberpro.repositories.ServicioRepository;

/** Pruebas unitarias del ServicioService (sin Spring ni base de datos). */
@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicioRepository;

    @Mock
    private ServicioMapper servicioMapper;

    @InjectMocks
    private ServicioService servicioService;

    @Test
    void crear_guardaYDevuelveElServicio() {
        ServicioRequest solicitud =
                new ServicioRequest("Corte clasico", "Corte de cabello", new BigDecimal("25000.00"), 30, true);
        Servicio entidad = new Servicio();
        ServicioResponse esperado = new ServicioResponse(1, "Corte clasico", "Corte de cabello",
                new BigDecimal("25000.00"), 30, true);

        when(servicioMapper.aEntidad(solicitud)).thenReturn(entidad);
        when(servicioRepository.save(entidad)).thenReturn(entidad);
        when(servicioMapper.aRespuesta(entidad)).thenReturn(esperado);

        ServicioResponse resultado = servicioService.crear(solicitud);

        assertThat(resultado.nombre()).isEqualTo("Corte clasico");
        assertThat(resultado.precio()).isEqualByComparingTo("25000.00");
        verify(servicioRepository).save(any(Servicio.class));
    }

    @Test
    void obtener_servicioInexistente_lanzaExcepcion() {
        when(servicioRepository.findById(42)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicioService.obtener(42))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void listar_soloActivos_filtraLosInactivos() {
        Servicio activo = new Servicio();
        activo.setActivo(true);
        Servicio inactivo = new Servicio();
        inactivo.setActivo(false);

        when(servicioRepository.buscar("")).thenReturn(List.of(activo, inactivo));
        when(servicioMapper.aRespuesta(activo))
                .thenReturn(new ServicioResponse(1, "A", null, new BigDecimal("1.00"), 10, true));

        List<ServicioResponse> resultado = servicioService.listar(null, true);

        assertThat(resultado).hasSize(1);
    }
}

package com.barberpro.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.barberpro.dtos.DisponibilidadRequest;
import com.barberpro.dtos.DisponibilidadResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.DisponibilidadBarbero;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.exceptions.SolicitudInvalidaException;
import com.barberpro.mappers.DisponibilidadMapper;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.DisponibilidadBarberoRepository;

/** Pruebas unitarias del DisponibilidadService. */
@ExtendWith(MockitoExtension.class)
class DisponibilidadServiceTest {

    @Mock
    private DisponibilidadBarberoRepository disponibilidadRepository;

    @Mock
    private BarberoRepository barberoRepository;

    @Mock
    private DisponibilidadMapper disponibilidadMapper;

    @InjectMocks
    private DisponibilidadService disponibilidadService;

    @Test
    void crear_horaFinAnterior_lanzaExcepcion() {
        DisponibilidadRequest solicitud = new DisponibilidadRequest(
                1, 1, LocalTime.of(18, 0), LocalTime.of(9, 0), "TRABAJO", true);

        assertThatThrownBy(() -> disponibilidadService.crear(solicitud))
                .isInstanceOf(SolicitudInvalidaException.class);
    }

    @Test
    void crear_datosValidos_guarda() {
        DisponibilidadRequest solicitud = new DisponibilidadRequest(
                1, 1, LocalTime.of(9, 0), LocalTime.of(18, 0), "TRABAJO", true);
        Barbero barbero = new Barbero();
        DisponibilidadBarbero entidad = new DisponibilidadBarbero();
        DisponibilidadResponse esperado = new DisponibilidadResponse(
                1, 1, 1, LocalTime.of(9, 0), LocalTime.of(18, 0), "TRABAJO", true);

        when(barberoRepository.findById(1)).thenReturn(Optional.of(barbero));
        when(disponibilidadMapper.aEntidad(solicitud, barbero)).thenReturn(entidad);
        when(disponibilidadRepository.save(any(DisponibilidadBarbero.class))).thenReturn(entidad);
        when(disponibilidadMapper.aRespuesta(entidad)).thenReturn(esperado);

        DisponibilidadResponse resultado = disponibilidadService.crear(solicitud);

        assertThat(resultado.tipo()).isEqualTo("TRABAJO");
        assertThat(resultado.horaFin()).isEqualTo(LocalTime.of(18, 0));
    }

    @Test
    void listarPorBarbero_barberoInexistente_lanzaExcepcion() {
        when(barberoRepository.existsById(7)).thenReturn(false);

        assertThatThrownBy(() -> disponibilidadService.listarPorBarbero(7))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}

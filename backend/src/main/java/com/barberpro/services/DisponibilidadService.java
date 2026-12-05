package com.barberpro.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberpro.dtos.DisponibilidadRequest;
import com.barberpro.dtos.DisponibilidadResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.DisponibilidadBarbero;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.exceptions.SolicitudInvalidaException;
import com.barberpro.mappers.DisponibilidadMapper;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.DisponibilidadBarberoRepository;

/** Logica de negocio de la disponibilidad (horarios y descansos) de los barberos. */
@Service
public class DisponibilidadService {

    private final DisponibilidadBarberoRepository disponibilidadRepository;
    private final BarberoRepository barberoRepository;
    private final DisponibilidadMapper disponibilidadMapper;

    public DisponibilidadService(DisponibilidadBarberoRepository disponibilidadRepository,
                                 BarberoRepository barberoRepository,
                                 DisponibilidadMapper disponibilidadMapper) {
        this.disponibilidadRepository = disponibilidadRepository;
        this.barberoRepository = barberoRepository;
        this.disponibilidadMapper = disponibilidadMapper;
    }

    @Transactional(readOnly = true)
    public List<DisponibilidadResponse> listarPorBarbero(Integer barberoId) {
        if (!barberoRepository.existsById(barberoId)) {
            throw new RecursoNoEncontradoException("Barbero no encontrado con id " + barberoId);
        }
        return disponibilidadRepository
                .findByBarberoIdOrderByDiaSemanaAscHoraInicioAsc(barberoId).stream()
                .map(disponibilidadMapper::aRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public DisponibilidadResponse obtener(Integer id) {
        return disponibilidadMapper.aRespuesta(obtenerEntidad(id));
    }

    @Transactional
    public DisponibilidadResponse crear(DisponibilidadRequest solicitud) {
        validarHoras(solicitud);
        Barbero barbero = resolverBarbero(solicitud.barberoId());
        DisponibilidadBarbero disponibilidad = disponibilidadMapper.aEntidad(solicitud, barbero);
        return disponibilidadMapper.aRespuesta(disponibilidadRepository.save(disponibilidad));
    }

    @Transactional
    public DisponibilidadResponse actualizar(Integer id, DisponibilidadRequest solicitud) {
        validarHoras(solicitud);
        DisponibilidadBarbero disponibilidad = obtenerEntidad(id);
        disponibilidad.setBarbero(resolverBarbero(solicitud.barberoId()));
        disponibilidadMapper.aplicarCambios(disponibilidad, solicitud);
        return disponibilidadMapper.aRespuesta(disponibilidadRepository.save(disponibilidad));
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!disponibilidadRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Disponibilidad no encontrada con id " + id);
        }
        disponibilidadRepository.deleteById(id);
    }

    private void validarHoras(DisponibilidadRequest solicitud) {
        if (!solicitud.horaFin().isAfter(solicitud.horaInicio())) {
            throw new SolicitudInvalidaException(
                    "La hora de fin debe ser posterior a la hora de inicio");
        }
    }

    private Barbero resolverBarbero(Integer barberoId) {
        return barberoRepository.findById(barberoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Barbero no encontrado con id " + barberoId));
    }

    private DisponibilidadBarbero obtenerEntidad(Integer id) {
        return disponibilidadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Disponibilidad no encontrada con id " + id));
    }
}

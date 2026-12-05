package com.barberpro.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberpro.dtos.PaginaResponse;
import com.barberpro.dtos.ServicioRequest;
import com.barberpro.dtos.ServicioResponse;
import com.barberpro.entities.Servicio;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.mappers.ServicioMapper;
import com.barberpro.repositories.ServicioRepository;

/** Logica de negocio del modulo de servicios. */
@Service
public class ServicioService {

    private final ServicioRepository servicioRepository;
    private final ServicioMapper servicioMapper;

    public ServicioService(ServicioRepository servicioRepository, ServicioMapper servicioMapper) {
        this.servicioRepository = servicioRepository;
        this.servicioMapper = servicioMapper;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<ServicioResponse> listar(String buscar, boolean soloActivos, Pageable pageable) {
        String texto = (buscar == null) ? "" : buscar.trim();
        Page<Servicio> pagina = servicioRepository.buscar(texto, pageable);
        return mapear(pagina, soloActivos);
    }

    @Transactional(readOnly = true)
    public ServicioResponse obtener(Integer id) {
        return servicioMapper.aRespuesta(obtenerEntidad(id));
    }

    @Transactional
    public ServicioResponse crear(ServicioRequest solicitud) {
        Servicio servicio = servicioMapper.aEntidad(solicitud);
        return servicioMapper.aRespuesta(servicioRepository.save(servicio));
    }

    @Transactional
    public ServicioResponse actualizar(Integer id, ServicioRequest solicitud) {
        Servicio servicio = obtenerEntidad(id);
        servicioMapper.aplicarCambios(servicio, solicitud);
        return servicioMapper.aRespuesta(servicioRepository.save(servicio));
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!servicioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Servicio no encontrado con id " + id);
        }
        servicioRepository.deleteById(id);
    }

    private Servicio obtenerEntidad(Integer id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado con id " + id));
    }

    private PaginaResponse<ServicioResponse> mapear(Page<Servicio> pagina, boolean soloActivos) {
        return new PaginaResponse<>(
                pagina.getContent().stream()
                        .filter(servicio -> !soloActivos || Boolean.TRUE.equals(servicio.getActivo()))
                        .map(servicioMapper::aRespuesta)
                        .toList(),
                Math.toIntExact(pagina.getTotalElements()),
                pagina.getTotalPages(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.hasPrevious(),
                pagina.hasNext()
        );
    }
}

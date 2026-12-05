package com.barberpro.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberpro.dtos.CitaResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.Cita;
import com.barberpro.entities.Cliente;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.AccesoDenegadoException;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.mappers.CitaMapper;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.CitaRepository;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.UsuarioRepository;

/**
 * Historial de servicios: citas COMPLETADAS con su cliente, barbero,
 * servicios aplicados y valores. No duplica informacion: reutiliza las citas.
 */
@Service
public class HistorialService {

    private static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    private static final String ROL_BARBERO = "BARBERO";
    private static final String ROL_CLIENTE = "CLIENTE";

    private final CitaRepository citaRepository;
    private final ClienteRepository clienteRepository;
    private final BarberoRepository barberoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CitaMapper citaMapper;

    public HistorialService(CitaRepository citaRepository,
                            ClienteRepository clienteRepository,
                            BarberoRepository barberoRepository,
                            UsuarioRepository usuarioRepository,
                            CitaMapper citaMapper) {
        this.citaRepository = citaRepository;
        this.clienteRepository = clienteRepository;
        this.barberoRepository = barberoRepository;
        this.usuarioRepository = usuarioRepository;
        this.citaMapper = citaMapper;
    }

    /** Historial propio segun el rol del usuario. */
    @Transactional(readOnly = true)
    public PaginaResponse<CitaResponse> propio(String correoUsuario, Pageable pageable) {
        Usuario usuario = usuarioActual(correoUsuario);

        if (esRol(usuario, ROL_ADMINISTRADOR)) {
            return mapear(citaRepository.findByEstadoOrderByFechaDescHoraDesc(Cita.ESTADO_COMPLETADA, pageable));
        }
        if (esRol(usuario, ROL_BARBERO)) {
            Barbero barbero = barberoRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new AccesoDenegadoException("El usuario no tiene perfil de barbero"));
            return mapear(citaRepository
                    .findByBarberoIdAndEstadoOrderByFechaDescHoraDesc(barbero.getId(), Cita.ESTADO_COMPLETADA, pageable));
        }
        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId()).orElse(null);
        if (cliente == null) {
            return vacia(pageable);
        }
        return mapear(citaRepository
                .findByClienteIdAndEstadoOrderByFechaDescHoraDesc(cliente.getId(), Cita.ESTADO_COMPLETADA, pageable));
    }

    /** Historial de un cliente concreto (administrador o el propio cliente). */
    @Transactional(readOnly = true)
    public PaginaResponse<CitaResponse> porCliente(Integer clienteId, String correoUsuario, Pageable pageable) {
        Usuario usuario = usuarioActual(correoUsuario);
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id " + clienteId));

        boolean esAdmin = esRol(usuario, ROL_ADMINISTRADOR);
        boolean esDueno = esRol(usuario, ROL_CLIENTE)
                && cliente.getUsuario() != null
                && cliente.getUsuario().getId().equals(usuario.getId());

        if (!esAdmin && !esDueno) {
            throw new AccesoDenegadoException("No tiene acceso al historial de este cliente");
        }

        return mapear(citaRepository
                .findByClienteIdAndEstadoOrderByFechaDescHoraDesc(clienteId, Cita.ESTADO_COMPLETADA, pageable));
    }

    /** Historial de un barbero concreto (administrador o el propio barbero). */
    @Transactional(readOnly = true)
    public PaginaResponse<CitaResponse> porBarbero(Integer barberoId, String correoUsuario, Pageable pageable) {
        Usuario usuario = usuarioActual(correoUsuario);
        Barbero barbero = barberoRepository.findById(barberoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Barbero no encontrado con id " + barberoId));

        boolean esAdmin = esRol(usuario, ROL_ADMINISTRADOR);
        boolean esDueno = esRol(usuario, ROL_BARBERO)
                && barbero.getUsuario() != null
                && barbero.getUsuario().getId().equals(usuario.getId());

        if (!esAdmin && !esDueno) {
            throw new AccesoDenegadoException("No tiene acceso al historial de este barbero");
        }

        return mapear(citaRepository
                .findByBarberoIdAndEstadoOrderByFechaDescHoraDesc(barberoId, Cita.ESTADO_COMPLETADA, pageable));
    }

    private List<CitaResponse> mapear(List<Cita> citas) {
        return citas.stream().map(citaMapper::aRespuesta).toList();
    }

    private PaginaResponse<CitaResponse> mapear(Page<Cita> pagina) {
        return new PaginaResponse<>(
                pagina.getContent().stream().map(citaMapper::aRespuesta).toList(),
                Math.toIntExact(pagina.getTotalElements()),
                pagina.getTotalPages(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.hasPrevious(),
                pagina.hasNext()
        );
    }

    private PaginaResponse<CitaResponse> vacia(Pageable pageable) {
        return new PaginaResponse<>(
                List.of(),
                0,
                0,
                pageable.getPageNumber(),
                pageable.getPageSize(),
                false,
                false
        );
    }

    private Usuario usuarioActual(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado"));
    }

    private boolean esRol(Usuario usuario, String rol) {
        return usuario.getRol() != null && rol.equals(usuario.getRol().getNombre());
    }
}

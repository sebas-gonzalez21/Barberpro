package com.barberpro.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberpro.dtos.BarberoRequest;
import com.barberpro.dtos.BarberoResponse;
import com.barberpro.dtos.BarberoUpdateRequest;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.Rol;
import com.barberpro.entities.Servicio;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.CorreoYaRegistradoException;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.mappers.BarberoMapper;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.RolRepository;
import com.barberpro.repositories.ServicioRepository;
import com.barberpro.repositories.UsuarioRepository;

/** Logica de negocio del modulo de barberos. */
@Service
public class BarberoService {

    private static final String ROL_BARBERO = "BARBERO";

    private final BarberoRepository barberoRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ServicioRepository servicioRepository;
    private final PasswordEncoder passwordEncoder;
    private final BarberoMapper barberoMapper;

    public BarberoService(BarberoRepository barberoRepository,
                          UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          ServicioRepository servicioRepository,
                          PasswordEncoder passwordEncoder,
                          BarberoMapper barberoMapper) {
        this.barberoRepository = barberoRepository;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.servicioRepository = servicioRepository;
        this.passwordEncoder = passwordEncoder;
        this.barberoMapper = barberoMapper;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<BarberoResponse> listar(String buscar, boolean soloActivos, Pageable pageable) {
        String texto = (buscar == null) ? "" : buscar.trim();
        Page<Barbero> pagina = barberoRepository.buscar(texto, pageable);
        return mapear(pagina, soloActivos);
    }

    @Transactional(readOnly = true)
    public BarberoResponse obtener(Integer id) {
        return barberoMapper.aRespuesta(obtenerEntidad(id));
    }

    @Transactional
    public BarberoResponse crear(BarberoRequest solicitud) {
        String correo = solicitud.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoYaRegistradoException(correo);
        }

        Rol rol = rolRepository.findByNombre(ROL_BARBERO)
                .orElseThrow(() -> new IllegalStateException("El rol BARBERO no existe"));

        boolean activo = solicitud.activo() == null || solicitud.activo();

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(solicitud.nombreCompleto().trim());
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(solicitud.contrasena()));
        usuario.setTelefono(limpiar(solicitud.telefono()));
        usuario.setFotoPerfil(limpiar(solicitud.fotoPerfil()));
        usuario.setRol(rol);
        usuario.setActivo(activo);
        usuarioRepository.save(usuario);

        Barbero barbero = new Barbero();
        barbero.setUsuario(usuario);
        barbero.setEspecialidad(limpiar(solicitud.especialidad()));
        barbero.setActivo(activo);
        barbero.setServicios(resolverServicios(solicitud.serviciosIds()));

        return barberoMapper.aRespuesta(barberoRepository.save(barbero));
    }

    @Transactional
    public BarberoResponse actualizar(Integer id, BarberoUpdateRequest solicitud) {
        Barbero barbero = obtenerEntidad(id);
        Usuario usuario = barbero.getUsuario();

        usuario.setNombreCompleto(solicitud.nombreCompleto().trim());
        usuario.setTelefono(limpiar(solicitud.telefono()));

        if (solicitud.activo() != null) {
            usuario.setActivo(solicitud.activo());
            barbero.setActivo(solicitud.activo());
        }

        usuario.setFotoPerfil(limpiar(solicitud.fotoPerfil()));
        barbero.setEspecialidad(limpiar(solicitud.especialidad()));
        barbero.setServicios(resolverServicios(solicitud.serviciosIds()));

        usuarioRepository.save(usuario);
        return barberoMapper.aRespuesta(barberoRepository.save(barbero));
    }

    /** Desactivacion logica: se conserva el historial de citas del barbero. */
    @Transactional
    public void eliminar(Integer id) {
        Barbero barbero = obtenerEntidad(id);
        barbero.setActivo(false);
        if (barbero.getUsuario() != null) {
            barbero.getUsuario().setActivo(false);
        }
        barberoRepository.save(barbero);
    }

    private Barbero obtenerEntidad(Integer id) {
        return barberoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Barbero no encontrado con id " + id));
    }

    private Set<Servicio> resolverServicios(Set<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Servicio> encontrados = servicioRepository.findAllById(ids);
        if (encontrados.size() != ids.size()) {
            throw new RecursoNoEncontradoException("Uno o mas servicios indicados no existen");
        }
        return new HashSet<>(encontrados);
    }

    private String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private PaginaResponse<BarberoResponse> mapear(Page<Barbero> pagina, boolean soloActivos) {
        return new PaginaResponse<>(
                pagina.getContent().stream()
                        .filter(barbero -> !soloActivos || Boolean.TRUE.equals(barbero.getActivo()))
                        .map(barberoMapper::aRespuesta)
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

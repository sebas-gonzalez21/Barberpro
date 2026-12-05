package com.barberpro.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberpro.dtos.CitaRequest;
import com.barberpro.dtos.CitaRequest.ClienteNuevo;
import com.barberpro.dtos.CitaResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.Cita;
import com.barberpro.entities.Cliente;
import com.barberpro.entities.DisponibilidadBarbero;
import com.barberpro.entities.Servicio;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.AccesoDenegadoException;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.exceptions.SolicitudInvalidaException;
import com.barberpro.mappers.CitaMapper;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.CitaRepository;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.DisponibilidadBarberoRepository;
import com.barberpro.repositories.ServicioRepository;
import com.barberpro.repositories.UsuarioRepository;

/**
 * Logica de negocio de las citas: creacion con validacion de disponibilidad,
 * prevencion de solapamientos, copia de precio/duracion y control de estados.
 */
@Service
public class CitaService {

    private static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    private static final String ROL_BARBERO = "BARBERO";
    private static final String ROL_CLIENTE = "CLIENTE";

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
            Cita.ESTADO_PENDIENTE, Cita.ESTADO_CONFIRMADA,
            Cita.ESTADO_COMPLETADA, Cita.ESTADO_CANCELADA);

    private static final Map<String, Set<String>> TRANSICIONES = Map.of(
            Cita.ESTADO_PENDIENTE, Set.of(Cita.ESTADO_CONFIRMADA, Cita.ESTADO_CANCELADA),
            Cita.ESTADO_CONFIRMADA, Set.of(Cita.ESTADO_COMPLETADA, Cita.ESTADO_CANCELADA),
            Cita.ESTADO_COMPLETADA, Set.of(),
            Cita.ESTADO_CANCELADA, Set.of());

    private final CitaRepository citaRepository;
    private final ClienteRepository clienteRepository;
    private final BarberoRepository barberoRepository;
    private final ServicioRepository servicioRepository;
    private final UsuarioRepository usuarioRepository;
    private final DisponibilidadBarberoRepository disponibilidadRepository;
    private final CitaMapper citaMapper;

    public CitaService(CitaRepository citaRepository,
                       ClienteRepository clienteRepository,
                       BarberoRepository barberoRepository,
                       ServicioRepository servicioRepository,
                       UsuarioRepository usuarioRepository,
                       DisponibilidadBarberoRepository disponibilidadRepository,
                       CitaMapper citaMapper) {
        this.citaRepository = citaRepository;
        this.clienteRepository = clienteRepository;
        this.barberoRepository = barberoRepository;
        this.servicioRepository = servicioRepository;
        this.usuarioRepository = usuarioRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.citaMapper = citaMapper;
    }

    @Transactional
    public CitaResponse crear(CitaRequest solicitud, String correoUsuario) {
        Usuario usuario = usuarioActual(correoUsuario);
        Cliente cliente = resolverCliente(solicitud, usuario);
        Barbero barbero = resolverBarbero(solicitud, usuario);
        List<Servicio> servicios = resolverServicios(solicitud.serviciosIds());

        int duracionTotal = servicios.stream().mapToInt(Servicio::getDuracionMinutos).sum();
        validarDisponibilidad(barbero.getId(), solicitud.fecha(), solicitud.hora(), duracionTotal);

        Cita cita = new Cita();
        cita.setCliente(cliente);
        cita.setBarbero(barbero);
        cita.setFecha(solicitud.fecha());
        cita.setHora(solicitud.hora());
        cita.setDuracionTotalMinutos(duracionTotal);
        cita.setEstado(Cita.ESTADO_PENDIENTE);
        cita.setObservaciones(solicitud.observaciones());
        for (Servicio servicio : servicios) {
            cita.agregarServicio(servicio, servicio.getPrecio(), servicio.getDuracionMinutos());
        }

        return citaMapper.aRespuesta(citaRepository.save(cita));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<CitaResponse> listar(Integer barberoId, Integer clienteId,
                                               String correoUsuario, Pageable pageable) {
        Usuario usuario = usuarioActual(correoUsuario);
        Page<Cita> pagina;

        if (esRol(usuario, ROL_ADMINISTRADOR)) {
            if (barberoId != null) {
                pagina = citaRepository.findByBarberoIdOrderByFechaDescHoraDesc(barberoId, pageable);
            } else if (clienteId != null) {
                pagina = citaRepository.findByClienteIdOrderByFechaDescHoraDesc(clienteId, pageable);
            } else {
                pagina = citaRepository.findAllByOrderByFechaDescHoraDesc(pageable);
            }
        } else if (esRol(usuario, ROL_BARBERO)) {
            Barbero barbero = barberoRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new AccesoDenegadoException("El usuario no tiene perfil de barbero"));
            pagina = citaRepository.findByBarberoIdOrderByFechaDescHoraDesc(barbero.getId(), pageable);
        } else {
            Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId()).orElse(null);
            if (cliente == null) {
                return vacia(pageable);
            }
            pagina = citaRepository.findByClienteIdOrderByFechaDescHoraDesc(cliente.getId(), pageable);
        }

        return mapear(pagina);
    }

    @Transactional(readOnly = true)
    public CitaResponse obtener(Integer id, String correoUsuario) {
        Usuario usuario = usuarioActual(correoUsuario);
        Cita cita = obtenerEntidad(id);
        verificarAcceso(usuario, cita);
        return citaMapper.aRespuesta(cita);
    }

    @Transactional
    public CitaResponse cambiarEstado(Integer id, String nuevoEstado, String correoUsuario) {
        Usuario usuario = usuarioActual(correoUsuario);
        Cita cita = obtenerEntidad(id);
        verificarAcceso(usuario, cita);

        String estado = (nuevoEstado == null) ? "" : nuevoEstado.trim().toUpperCase();
        if (!ESTADOS_VALIDOS.contains(estado)) {
            throw new SolicitudInvalidaException("Estado invalido: " + nuevoEstado);
        }

        if (esRol(usuario, ROL_CLIENTE) && !Cita.ESTADO_CANCELADA.equals(estado)) {
            throw new AccesoDenegadoException("Un cliente solo puede cancelar su propia cita");
        }

        if (!TRANSICIONES.getOrDefault(cita.getEstado(), Set.of()).contains(estado)) {
            throw new SolicitudInvalidaException(
                    "No se puede pasar de " + cita.getEstado() + " a " + estado);
        }

        cita.setEstado(estado);
        return citaMapper.aRespuesta(citaRepository.save(cita));
    }

    // ------------------------------------------------------------------ ayudas

    private Usuario usuarioActual(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado"));
    }

    private boolean esRol(Usuario usuario, String rol) {
        return usuario.getRol() != null && rol.equals(usuario.getRol().getNombre());
    }

    private Cliente resolverCliente(CitaRequest solicitud, Usuario usuario) {
        if (esRol(usuario, ROL_CLIENTE)) {
            Cliente propio = clienteRepository.findByUsuarioId(usuario.getId())
                    .orElseGet(() -> clienteRepository.save(clienteDeUsuario(usuario)));
            if (solicitud.clienteId() != null && !solicitud.clienteId().equals(propio.getId())) {
                throw new AccesoDenegadoException("Un cliente solo puede crear citas para si mismo");
            }
            return propio;
        }
        if (solicitud.clienteId() != null) {
            return clienteRepository.findById(solicitud.clienteId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Cliente no encontrado con id " + solicitud.clienteId()));
        }
        if (solicitud.nuevoCliente() != null) {
            return clienteRepository.save(clienteNuevo(solicitud.nuevoCliente()));
        }
        throw new SolicitudInvalidaException("Debe indicar clienteId o los datos de un cliente nuevo");
    }

    private Barbero resolverBarbero(CitaRequest solicitud, Usuario usuario) {
        if (esRol(usuario, ROL_BARBERO)) {
            Barbero propio = barberoRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new AccesoDenegadoException("El usuario no tiene perfil de barbero"));
            if (solicitud.barberoId() != null && !solicitud.barberoId().equals(propio.getId())) {
                throw new SolicitudInvalidaException("Un barbero solo puede crear citas a su propio nombre");
            }
            if (!Boolean.TRUE.equals(propio.getActivo())) {
                throw new SolicitudInvalidaException("El barbero no esta activo");
            }
            return propio;
        }
        if (solicitud.barberoId() == null) {
            throw new SolicitudInvalidaException("El barbero es obligatorio");
        }
        Barbero barbero = barberoRepository.findById(solicitud.barberoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Barbero no encontrado con id " + solicitud.barberoId()));
        if (!Boolean.TRUE.equals(barbero.getActivo())) {
            throw new SolicitudInvalidaException("El barbero no esta activo");
        }
        return barbero;
    }

    private List<Servicio> resolverServicios(List<Integer> ids) {
        List<Servicio> servicios = servicioRepository.findAllById(ids);
        if (servicios.size() != ids.size()) {
            throw new RecursoNoEncontradoException("Uno o mas servicios indicados no existen");
        }
        for (Servicio servicio : servicios) {
            if (!Boolean.TRUE.equals(servicio.getActivo())) {
                throw new SolicitudInvalidaException("El servicio " + servicio.getNombre() + " no esta activo");
            }
        }
        return servicios;
    }

    private void validarDisponibilidad(Integer barberoId, LocalDate fecha, LocalTime hora, int duracionMinutos) {
        LocalTime horaFin = hora.plusMinutes(duracionMinutos);

        List<Cita> existentes = citaRepository.findByBarberoIdAndFechaAndEstadoNot(
                barberoId, fecha, Cita.ESTADO_CANCELADA);
        for (Cita existente : existentes) {
            LocalTime finExistente = existente.getHora().plusMinutes(existente.getDuracionTotalMinutos());
            if (seCruzan(hora, horaFin, existente.getHora(), finExistente)) {
                throw new SolicitudInvalidaException("El barbero ya tiene una cita en ese horario");
            }
        }

        int diaSemana = fecha.getDayOfWeek().getValue();
        List<DisponibilidadBarbero> bloques = disponibilidadRepository
                .findByBarberoIdAndDiaSemanaAndActivoTrueOrderByHoraInicio(barberoId, diaSemana);

        for (DisponibilidadBarbero bloque : bloques) {
            if ("DESCANSO".equals(bloque.getTipo())
                    && seCruzan(hora, horaFin, bloque.getHoraInicio(), bloque.getHoraFin())) {
                throw new SolicitudInvalidaException("La cita se cruza con un descanso del barbero");
            }
        }

        List<DisponibilidadBarbero> horariosTrabajo = bloques.stream()
                .filter(bloque -> "TRABAJO".equals(bloque.getTipo()))
                .toList();

        if (!horariosTrabajo.isEmpty()) {
            boolean dentro = horariosTrabajo.stream().anyMatch(bloque ->
                    !hora.isBefore(bloque.getHoraInicio()) && !horaFin.isAfter(bloque.getHoraFin()));
            if (!dentro) {
                throw new SolicitudInvalidaException("La cita esta fuera del horario de trabajo del barbero");
            }
        }
    }

    private boolean seCruzan(LocalTime inicioA, LocalTime finA, LocalTime inicioB, LocalTime finB) {
        return inicioA.isBefore(finB) && inicioB.isBefore(finA);
    }

    private void verificarAcceso(Usuario usuario, Cita cita) {
        if (esRol(usuario, ROL_ADMINISTRADOR)) {
            return;
        }
        if (esRol(usuario, ROL_BARBERO)
                && cita.getBarbero().getUsuario().getId().equals(usuario.getId())) {
            return;
        }
        Cliente cliente = cita.getCliente();
        if (esRol(usuario, ROL_CLIENTE)
                && cliente.getUsuario() != null
                && cliente.getUsuario().getId().equals(usuario.getId())) {
            return;
        }
        throw new AccesoDenegadoException("No tiene acceso a esta cita");
    }

    private Cliente clienteDeUsuario(Usuario usuario) {
        Cliente cliente = new Cliente();
        cliente.setUsuario(usuario);
        cliente.setNombreCompleto(usuario.getNombreCompleto());
        cliente.setTelefono(usuario.getTelefono());
        cliente.setCorreo(usuario.getCorreo());
        return cliente;
    }

    private Cliente clienteNuevo(ClienteNuevo datos) {
        Cliente cliente = new Cliente();
        cliente.setNombreCompleto(datos.nombreCompleto().trim());
        cliente.setTelefono(datos.telefono());
        cliente.setCorreo(datos.correo() == null ? null : datos.correo().trim().toLowerCase());
        return cliente;
    }

    private Cita obtenerEntidad(Integer id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cita no encontrada con id " + id));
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
}

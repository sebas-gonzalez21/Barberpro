package com.barberpro.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberpro.dtos.PagoRequest;
import com.barberpro.dtos.PagoResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.Cita;
import com.barberpro.entities.CitaServicio;
import com.barberpro.entities.Pago;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.AccesoDenegadoException;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.exceptions.SolicitudInvalidaException;
import com.barberpro.mappers.PagoMapper;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.CitaRepository;
import com.barberpro.repositories.PagoRepository;
import com.barberpro.repositories.UsuarioRepository;

/**
 * Logica de negocio de los pagos. El pago se registra cuando la cita
 * esta COMPLETADA y cada cita admite un unico pago.
 */
@Service
public class PagoService {

    private static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    private static final String ROL_BARBERO = "BARBERO";

    private final PagoRepository pagoRepository;
    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;
    private final BarberoRepository barberoRepository;
    private final PagoMapper pagoMapper;

    public PagoService(PagoRepository pagoRepository,
                       CitaRepository citaRepository,
                       UsuarioRepository usuarioRepository,
                       BarberoRepository barberoRepository,
                       PagoMapper pagoMapper) {
        this.pagoRepository = pagoRepository;
        this.citaRepository = citaRepository;
        this.usuarioRepository = usuarioRepository;
        this.barberoRepository = barberoRepository;
        this.pagoMapper = pagoMapper;
    }

    @Transactional
    public PagoResponse registrar(PagoRequest solicitud, String correoUsuario) {
        Usuario usuario = usuarioActual(correoUsuario);
        Cita cita = citaRepository.findById(solicitud.citaId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cita no encontrada con id " + solicitud.citaId()));

        verificarGestion(usuario, cita);

        if (!Cita.ESTADO_COMPLETADA.equals(cita.getEstado())) {
            throw new SolicitudInvalidaException("Solo se puede registrar el pago de una cita COMPLETADA");
        }
        if (pagoRepository.existsByCitaId(cita.getId())) {
            throw new SolicitudInvalidaException("La cita ya tiene un pago registrado");
        }

        BigDecimal monto = solicitud.monto() != null ? solicitud.monto() : totalCita(cita);

        Pago pago = new Pago();
        pago.setCita(cita);
        pago.setMonto(monto);
        pago.setMetodoPago(solicitud.metodoPago().trim().toUpperCase());
        pago.setEstado(Pago.ESTADO_PAGADO);
        pago.setFechaPago(LocalDateTime.now());

        return pagoMapper.aRespuesta(pagoRepository.save(pago));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<PagoResponse> listar(String correoUsuario, Pageable pageable) {
        Usuario usuario = usuarioActual(correoUsuario);
        Page<Pago> pagina;

        if (esRol(usuario, ROL_ADMINISTRADOR)) {
            pagina = pagoRepository.findAllByOrderByFechaPagoDesc(pageable);
        } else if (esRol(usuario, ROL_BARBERO)) {
            Barbero barbero = barberoRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new AccesoDenegadoException("El usuario no tiene perfil de barbero"));
            pagina = pagoRepository.findByCitaBarberoIdOrderByFechaPagoDesc(barbero.getId(), pageable);
        } else {
            throw new AccesoDenegadoException("No tiene permiso para consultar pagos");
        }

        return mapear(pagina);
    }

    @Transactional(readOnly = true)
    public PagoResponse obtener(Integer id, String correoUsuario) {
        Usuario usuario = usuarioActual(correoUsuario);
        Pago pago = obtenerEntidad(id);
        verificarGestion(usuario, pago.getCita());
        return pagoMapper.aRespuesta(pago);
    }

    @Transactional
    public PagoResponse anular(Integer id, String correoUsuario) {
        Usuario usuario = usuarioActual(correoUsuario);
        if (!esRol(usuario, ROL_ADMINISTRADOR)) {
            throw new AccesoDenegadoException("Solo el administrador puede anular pagos");
        }
        Pago pago = obtenerEntidad(id);
        if (Pago.ESTADO_ANULADO.equals(pago.getEstado())) {
            throw new SolicitudInvalidaException("El pago ya esta anulado");
        }
        pago.setEstado(Pago.ESTADO_ANULADO);
        return pagoMapper.aRespuesta(pagoRepository.save(pago));
    }

    // ------------------------------------------------------------------ ayudas

    private Usuario usuarioActual(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario autenticado no encontrado"));
    }

    private boolean esRol(Usuario usuario, String rol) {
        return usuario.getRol() != null && rol.equals(usuario.getRol().getNombre());
    }

    private void verificarGestion(Usuario usuario, Cita cita) {
        if (esRol(usuario, ROL_ADMINISTRADOR)) {
            return;
        }
        if (esRol(usuario, ROL_BARBERO)
                && cita.getBarbero().getUsuario().getId().equals(usuario.getId())) {
            return;
        }
        throw new AccesoDenegadoException("No tiene permiso para gestionar pagos de esta cita");
    }

    private BigDecimal totalCita(Cita cita) {
        return cita.getServicios().stream()
                .map(CitaServicio::getPrecioAplicado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Pago obtenerEntidad(Integer id) {
        return pagoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago no encontrado con id " + id));
    }

    private PaginaResponse<PagoResponse> mapear(Page<Pago> pagina) {
        return new PaginaResponse<>(
                pagina.getContent().stream().map(pagoMapper::aRespuesta).toList(),
                Math.toIntExact(pagina.getTotalElements()),
                pagina.getTotalPages(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.hasPrevious(),
                pagina.hasNext()
        );
    }
}

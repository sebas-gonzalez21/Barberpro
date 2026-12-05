package com.barberpro.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.barberpro.dtos.PagoRequest;
import com.barberpro.dtos.PagoResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.Cita;
import com.barberpro.entities.CitaServicio;
import com.barberpro.entities.Pago;
import com.barberpro.entities.Rol;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.AccesoDenegadoException;
import com.barberpro.exceptions.SolicitudInvalidaException;
import com.barberpro.mappers.PagoMapper;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.CitaRepository;
import com.barberpro.repositories.PagoRepository;
import com.barberpro.repositories.UsuarioRepository;

/** Pruebas unitarias del PagoService. */
@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock private PagoRepository pagoRepository;
    @Mock private CitaRepository citaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private BarberoRepository barberoRepository;
    @Mock private PagoMapper pagoMapper;

    @InjectMocks
    private PagoService pagoService;

    private Usuario usuarioConRol(String rol) {
        Rol r = new Rol();
        r.setNombre(rol);
        Usuario u = new Usuario();
        u.setId(1);
        u.setCorreo("usuario@test.com");
        u.setRol(r);
        return u;
    }

    private Cita citaCompletada() {
        Cita cita = new Cita();
        cita.setId(50);
        cita.setEstado(Cita.ESTADO_COMPLETADA);
        cita.setFecha(LocalDate.now());
        cita.setHora(LocalTime.of(10, 0));
        CitaServicio a = new CitaServicio();
        a.setPrecioAplicado(new BigDecimal("25000"));
        CitaServicio b = new CitaServicio();
        b.setPrecioAplicado(new BigDecimal("15000"));
        cita.setServicios(List.of(a, b));
        return cita;
    }

    @Test
    void registrar_citaNoCompletada_lanzaExcepcion() {
        Usuario admin = usuarioConRol("ADMINISTRADOR");
        when(usuarioRepository.findByCorreo("usuario@test.com")).thenReturn(Optional.of(admin));

        Cita cita = citaCompletada();
        cita.setEstado(Cita.ESTADO_PENDIENTE);
        when(citaRepository.findById(50)).thenReturn(Optional.of(cita));

        PagoRequest solicitud = new PagoRequest(50, "EFECTIVO", null);

        assertThatThrownBy(() -> pagoService.registrar(solicitud, "usuario@test.com"))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("COMPLETADA");
    }

    @Test
    void registrar_citaCompletada_usaElTotalDeLaCita() {
        Usuario admin = usuarioConRol("ADMINISTRADOR");
        when(usuarioRepository.findByCorreo("usuario@test.com")).thenReturn(Optional.of(admin));

        Cita cita = citaCompletada();
        when(citaRepository.findById(50)).thenReturn(Optional.of(cita));
        when(pagoRepository.existsByCitaId(50)).thenReturn(false);
        when(pagoRepository.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pagoMapper.aRespuesta(any(Pago.class))).thenReturn(
                new PagoResponse(1, 50, LocalDate.now(), "Cliente", "Barbero",
                        new BigDecimal("40000"), "EFECTIVO", "PAGADO", null));

        PagoResponse respuesta = pagoService.registrar(new PagoRequest(50, "efectivo", null), "usuario@test.com");

        assertThat(respuesta.monto()).isEqualByComparingTo("40000");
        assertThat(respuesta.estado()).isEqualTo("PAGADO");
    }

    @Test
    void registrar_citaYaPagada_lanzaExcepcion() {
        Usuario admin = usuarioConRol("ADMINISTRADOR");
        when(usuarioRepository.findByCorreo("usuario@test.com")).thenReturn(Optional.of(admin));

        Cita cita = citaCompletada();
        when(citaRepository.findById(50)).thenReturn(Optional.of(cita));
        when(pagoRepository.existsByCitaId(50)).thenReturn(true);

        assertThatThrownBy(() -> pagoService.registrar(new PagoRequest(50, "EFECTIVO", null), "usuario@test.com"))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("ya tiene un pago");
    }

    @Test
    void registrar_barberoDeOtraCita_lanzaAccesoDenegado() {
        Usuario barberoUsuario = usuarioConRol("BARBERO");
        when(usuarioRepository.findByCorreo("usuario@test.com")).thenReturn(Optional.of(barberoUsuario));

        Cita cita = citaCompletada();
        Usuario otro = new Usuario();
        otro.setId(99);
        Barbero barberoAjeno = new Barbero();
        barberoAjeno.setUsuario(otro);
        cita.setBarbero(barberoAjeno);
        when(citaRepository.findById(50)).thenReturn(Optional.of(cita));

        assertThatThrownBy(() -> pagoService.registrar(new PagoRequest(50, "EFECTIVO", null), "usuario@test.com"))
                .isInstanceOf(AccesoDenegadoException.class);
    }
}

package com.barberpro.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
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

import com.barberpro.dtos.CitaRequest;
import com.barberpro.dtos.CitaResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.Cita;
import com.barberpro.entities.Cliente;
import com.barberpro.entities.Rol;
import com.barberpro.entities.Servicio;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.AccesoDenegadoException;
import com.barberpro.exceptions.SolicitudInvalidaException;
import com.barberpro.mappers.CitaMapper;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.CitaRepository;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.DisponibilidadBarberoRepository;
import com.barberpro.repositories.ServicioRepository;
import com.barberpro.repositories.UsuarioRepository;

/** Pruebas unitarias del CitaService (reglas de negocio sin base de datos). */
@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock private CitaRepository citaRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private BarberoRepository barberoRepository;
    @Mock private ServicioRepository servicioRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private DisponibilidadBarberoRepository disponibilidadRepository;
    @Mock private CitaMapper citaMapper;

    @InjectMocks
    private CitaService citaService;

    private Usuario usuarioConRol(String rol) {
        Rol r = new Rol();
        r.setNombre(rol);
        Usuario u = new Usuario();
        u.setId(1);
        u.setCorreo("usuario@test.com");
        u.setRol(r);
        return u;
    }

    @Test
    void crear_conSolapamiento_lanzaExcepcion() {
        Usuario admin = usuarioConRol("ADMINISTRADOR");
        when(usuarioRepository.findByCorreo("usuario@test.com")).thenReturn(Optional.of(admin));

        Cliente cliente = new Cliente();
        cliente.setId(5);
        when(clienteRepository.findById(5)).thenReturn(Optional.of(cliente));

        Barbero barbero = new Barbero();
        barbero.setId(2);
        barbero.setActivo(true);
        when(barberoRepository.findById(2)).thenReturn(Optional.of(barbero));

        Servicio servicio = new Servicio();
        servicio.setId(10);
        servicio.setNombre("Corte");
        servicio.setPrecio(new BigDecimal("25000"));
        servicio.setDuracionMinutos(30);
        servicio.setActivo(true);
        when(servicioRepository.findAllById(List.of(10))).thenReturn(List.of(servicio));

        // Ya existe una cita de 10:00 a 11:00 ese dia.
        Cita existente = new Cita();
        existente.setHora(LocalTime.of(10, 0));
        existente.setDuracionTotalMinutos(60);
        when(citaRepository.findByBarberoIdAndFechaAndEstadoNot(anyInt(), any(), anyString()))
                .thenReturn(List.of(existente));

        CitaRequest solicitud = new CitaRequest(
                5, null, 2, LocalDate.now().plusDays(1), LocalTime.of(10, 30), List.of(10), null);

        assertThatThrownBy(() -> citaService.crear(solicitud, "usuario@test.com"))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("horario");
    }

    @Test
    void crear_datosValidos_copiaPrecioYDuracion() {
        Usuario admin = usuarioConRol("ADMINISTRADOR");
        when(usuarioRepository.findByCorreo("usuario@test.com")).thenReturn(Optional.of(admin));

        Cliente cliente = new Cliente();
        cliente.setId(5);
        when(clienteRepository.findById(5)).thenReturn(Optional.of(cliente));

        Barbero barbero = new Barbero();
        barbero.setId(2);
        barbero.setActivo(true);
        when(barberoRepository.findById(2)).thenReturn(Optional.of(barbero));

        Servicio corte = new Servicio();
        corte.setId(10);
        corte.setNombre("Corte");
        corte.setPrecio(new BigDecimal("25000"));
        corte.setDuracionMinutos(30);
        corte.setActivo(true);
        Servicio barba = new Servicio();
        barba.setId(11);
        barba.setNombre("Barba");
        barba.setPrecio(new BigDecimal("15000"));
        barba.setDuracionMinutos(20);
        barba.setActivo(true);
        when(servicioRepository.findAllById(List.of(10, 11))).thenReturn(List.of(corte, barba));

        when(citaRepository.findByBarberoIdAndFechaAndEstadoNot(anyInt(), any(), anyString()))
                .thenReturn(List.of());
        when(disponibilidadRepository.findByBarberoIdAndDiaSemanaAndActivoTrueOrderByHoraInicio(anyInt(), anyInt()))
                .thenReturn(List.of());
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));
        when(citaMapper.aRespuesta(any(Cita.class))).thenReturn(
                new CitaResponse(1, 5, "Cliente", 2, "Barbero", LocalDate.now().plusDays(1),
                        LocalTime.of(9, 0), LocalTime.of(9, 50), 50, "PENDIENTE", null,
                        new BigDecimal("40000"), List.of()));

        CitaRequest solicitud = new CitaRequest(
                5, null, 2, LocalDate.now().plusDays(1), LocalTime.of(9, 0), List.of(10, 11), "nota");

        CitaResponse respuesta = citaService.crear(solicitud, "usuario@test.com");

        assertThat(respuesta.duracionTotalMinutos()).isEqualTo(50);
        assertThat(respuesta.total()).isEqualByComparingTo("40000");
    }

    @Test
    void cambiarEstado_transicionInvalida_lanzaExcepcion() {
        Usuario admin = usuarioConRol("ADMINISTRADOR");
        when(usuarioRepository.findByCorreo("usuario@test.com")).thenReturn(Optional.of(admin));

        Cita cita = new Cita();
        cita.setId(7);
        cita.setEstado(Cita.ESTADO_COMPLETADA);
        Barbero barbero = new Barbero();
        barbero.setId(2);
        cita.setBarbero(barbero);
        cita.setCliente(new Cliente());
        when(citaRepository.findById(7)).thenReturn(Optional.of(cita));

        assertThatThrownBy(() -> citaService.cambiarEstado(7, "CONFIRMADA", "usuario@test.com"))
                .isInstanceOf(SolicitudInvalidaException.class);
    }

    @Test
    void cambiarEstado_clienteNoPuedeConfirmar_lanzaAccesoDenegado() {
        Usuario clienteUsuario = usuarioConRol("CLIENTE");
        when(usuarioRepository.findByCorreo("usuario@test.com")).thenReturn(Optional.of(clienteUsuario));

        Cita cita = new Cita();
        cita.setId(7);
        cita.setEstado(Cita.ESTADO_PENDIENTE);
        Barbero barbero = new Barbero();
        barbero.setId(2);
        cita.setBarbero(barbero);
        Cliente cliente = new Cliente();
        cliente.setId(9);
        cliente.setUsuario(clienteUsuario);
        cita.setCliente(cliente);
        when(citaRepository.findById(7)).thenReturn(Optional.of(cita));

        assertThatThrownBy(() -> citaService.cambiarEstado(7, "CONFIRMADA", "usuario@test.com"))
                .isInstanceOf(AccesoDenegadoException.class);
    }
}

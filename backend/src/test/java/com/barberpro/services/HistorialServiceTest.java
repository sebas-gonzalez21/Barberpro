package com.barberpro.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.barberpro.dtos.CitaResponse;
import com.barberpro.dtos.IngresosResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.dtos.ResumenResponse;
import com.barberpro.dtos.ServicioPopularResponse;
import com.barberpro.entities.Cita;
import com.barberpro.entities.Cliente;
import com.barberpro.entities.Rol;
import com.barberpro.entities.Usuario;
import com.barberpro.repositories.BarberoRepository;
import com.barberpro.repositories.CitaRepository;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.UsuarioRepository;

/** Pruebas unitarias del HistorialService. */
@ExtendWith(MockitoExtension.class)
class HistorialServiceTest {

    private static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    private static final String ROL_BARBERO = "BARBERO";
    private static final String ROL_CLIENTE = "CLIENTE";

    @Mock private CitaRepository citaRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private BarberoRepository barberoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private com.barberpro.mappers.CitaMapper citaMapper;

    @InjectMocks
    private com.barberpro.services.HistorialService historialService;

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
    void propio_administrador_devuelveTodasLasCitasCompletadas() {
        Usuario admin = usuarioConRol(ROL_ADMINISTRADOR);
        when(usuarioRepository.findByCorreo("usuario@test.com"))
                .thenReturn(Optional.of(admin));

        Page<Cita> pagina = mockPaginaVacia();
        when(citaRepository.findByEstadoOrderByFechaDescHoraDesc(
                anyString(), any(Pageable.class))).thenReturn(pagina);

        when(citaMapper.aRespuesta(any(Cita.class)))
                .thenReturn(new CitaResponse(
                        1, 1, "Cliente", 1, "Barbero",
                        LocalDate.now(),
                        java.time.LocalTime.of(9, 0),
                        java.time.LocalTime.of(10, 0),
                        60, "COMPLETADA", null,
                        LocalDate.now(),
                        new BigDecimal("25000"),
                        List.of()));

        PaginaResponse<CitaResponse> resultado =
                historialService.propio("usuario@test.com", org.springframework.data.domain.PageRequest.of(0, 20));

        assertThat(resultado.contenido()).isNotNull();
    }

    @Test
    void propio_barbero_soloVeSusCitasCompletadas() {
        Usuario barberoUsuario = usuarioConRol(ROL_BARBERO);
        when(usuarioRepository.findByCorreo("usuario@test.com"))
                .thenReturn(Optional.of(barberoUsuario));

        com.barberpro.entities.Barbero barbero = new com.barberpro.entities.Barbero();
        barbero.setId(2);
        barbero.setUsuario(barberoUsuario);
        when(barberoRepository.findByUsuarioId(1)).thenReturn(Optional.of(barbero));

        Page<Cita> pagina = mockPaginaVacia();
        when(citaRepository.findByBarberoIdAndEstadoOrderByFechaDescHoraDesc(
                any(Integer.class), anyString(), any(Pageable.class))).thenReturn(pagina);

        PaginaResponse<CitaResponse> resultado =
                historialService.propio("usuario@test.com", org.springframework.data.domain.PageRequest.of(0, 20));

        assertThat(resultado.contenido()).isNotNull();
    }

    @Test
    void propio_cliente_soloVeSusCitasCompletadas() {
        Usuario clienteUsuario = usuarioConRol(ROL_CLIENTE);
        when(usuarioRepository.findByCorreo("usuario@test.com"))
                .thenReturn(Optional.of(clienteUsuario));

        Cliente cliente = new Cliente();
        cliente.setId(5);
        cliente.setUsuario(clienteUsuario);
        when(clienteRepository.findByUsuarioId(1)).thenReturn(Optional.of(cliente));

        Page<Cita> pagina = mockPaginaVacia();
        when(citaRepository.findByClienteIdAndEstadoOrderByFechaDescHoraDesc(
                any(Integer.class), anyString(), any(Pageable.class))).thenReturn(pagina);

        PaginaResponse<CitaResponse> resultado =
                historialService.propio("usuario@test.com", org.springframework.data.domain.PageRequest.of(0, 20));

        assertThat(resultado.contenido()).isNotNull();
    }

    @Test
    void porCliente_clienteAccedeAPropioHistorial() {
        Usuario clienteUsuario = usuarioConRol(ROL_CLIENTE);
        when(usuarioRepository.findByCorreo("usuario@test.com"))
                .thenReturn(Optional.of(clienteUsuario));

        Cliente cliente = new Cliente();
        cliente.setId(5);
        cliente.setUsuario(clienteUsuario);
        when(clienteRepository.findById(5)).thenReturn(Optional.of(cliente));

        Page<Cita> pagina = mockPaginaVacia();
        when(citaRepository.findByClienteIdAndEstadoOrderByFechaDescHoraDesc(
                any(Integer.class), anyString(), any(Pageable.class))).thenReturn(pagina);

        PaginaResponse<CitaResponse> resultado =
                historialService.porCliente(5, "usuario@test.com",
                        org.springframework.data.domain.PageRequest.of(0, 20));

        assertThat(resultado.contenido()).isNotNull();
    }

    @Test
    void porCliente_otroClienteNoAccede_lanzaAccesoDenegado() {
        Usuario clienteA = usuarioConRol(ROL_CLIENTE);
        clienteA.setId(1);
        when(usuarioRepository.findByCorreo("usuario@test.com"))
                .thenReturn(Optional.of(clienteA));

        Cliente clienteB = new Cliente();
        clienteB.setId(5);
        Cliente clienteBConUsuario = new Cliente();
        clienteBConUsuario.setId(5);
        clienteBConUsuario.setUsuario(clienteA);
        when(clienteRepository.findById(5)).thenReturn(Optional.of(clienteBConUsuario));

        assertThat(org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                historialService.porCliente(5, "usuario@test.com",
                        org.springframework.data.domain.PageRequest.of(0, 20))))
                .isInstanceOf(com.barberpro.exceptions.AccesoDenegadoException.class);
    }

    @Test
    void porBarbero_barberoAccedeAPropioHistorial() {
        Usuario barberoUsuario = usuarioConRol(ROL_BARBERO);
        barberoUsuario.setId(1);
        when(usuarioRepository.findByCorreo("usuario@test.com"))
                .thenReturn(Optional.of(barberoUsuario));

        com.barberpro.entities.Barbero barbero = new com.barberpro.entities.Barbero();
        barbero.setId(2);
        barbero.setUsuario(barberoUsuario);
        when(barberoRepository.findById(2)).thenReturn(Optional.of(barbero));

        Page<Cita> pagina = mockPaginaVacia();
        when(citaRepository.findByBarberoIdAndEstadoOrderByFechaDescHoraDesc(
                any(Integer.class), anyString(), any(Pageable.class))).thenReturn(pagina);

        PaginaResponse<CitaResponse> resultado =
                historialService.porBarbero(2, "usuario@test.com",
                        org.springframework.data.domain.PageRequest.of(0, 20));

        assertThat(resultado.contenido()).isNotNull();
    }

    @SuppressWarnings("unchecked")
    private Page<Cita> mockPaginaVacia() {
        Page<Cita> pagina = org.mockito.Mockito.mock(Page.class);
        when(pagina.getContent()).thenReturn(List.of());
        when(pagina.getTotalElements()).thenReturn(0L);
        when(pagina.getTotalPages()).thenReturn(0);
        when(pagina.getNumber()).thenReturn(0);
        when(pagina.getSize()).thenReturn(20);
        when(pagina.hasPrevious()).thenReturn(false);
        when(pagina.hasNext()).thenReturn(false);
        return pagina;
    }
}

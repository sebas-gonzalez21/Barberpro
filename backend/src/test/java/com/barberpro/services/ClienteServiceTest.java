package com.barberpro.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import com.barberpro.dtos.ClienteRequest;
import com.barberpro.dtos.ClienteResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.entities.Cliente;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.mappers.ClienteMapper;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.UsuarioRepository;

/**
 * Pruebas unitarias del ClienteService. No levantan Spring ni base de datos:
 * los repositorios y el mapper se simulan con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ClienteMapper clienteMapper;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void crear_guardaYDevuelveElCliente() {
        ClienteRequest solicitud =
                new ClienteRequest("Ana Gomez", "3001112233", "ana@test.com", null, null, null);
        Cliente entidad = new Cliente();
        ClienteResponse esperado =
                new ClienteResponse(1, "Ana Gomez", "3001112233", "ana@test.com", null, null, false, null);

        when(clienteMapper.aEntidad(solicitud, null)).thenReturn(entidad);
        when(clienteRepository.save(entidad)).thenReturn(entidad);
        when(clienteMapper.aRespuesta(entidad)).thenReturn(esperado);

        ClienteResponse resultado = clienteService.crear(solicitud);

        assertThat(resultado.id()).isEqualTo(1);
        assertThat(resultado.nombreCompleto()).isEqualTo("Ana Gomez");
        verify(clienteRepository).save(entidad);
    }

    @Test
    void obtener_clienteInexistente_lanzaExcepcion() {
        when(clienteRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.obtener(99))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void eliminar_clienteInexistente_lanzaExcepcion() {
        when(clienteRepository.existsById(5)).thenReturn(false);

        assertThatThrownBy(() -> clienteService.eliminar(5))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

        @Test
    void listar_devuelveLosClientesMapeados() {
        Cliente cliente = new Cliente();
        when(clienteRepository.buscar(anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(cliente)));
        when(clienteMapper.aRespuesta(cliente))
                .thenReturn(new ClienteResponse(1, "X", null, null, null, null, false, null));

        PaginaResponse<ClienteResponse> resultado = clienteService.listar(null, PageRequest.of(0, 10));

        assertThat(resultado.contenido()).hasSize(1);
    }
}
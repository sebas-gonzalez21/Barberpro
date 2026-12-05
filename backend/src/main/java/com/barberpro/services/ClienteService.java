package com.barberpro.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.barberpro.dtos.ClienteRequest;
import com.barberpro.dtos.ClienteResponse;
import com.barberpro.dtos.PaginaResponse;
import com.barberpro.entities.Cliente;
import com.barberpro.entities.Usuario;
import com.barberpro.exceptions.RecursoNoEncontradoException;
import com.barberpro.mappers.ClienteMapper;
import com.barberpro.repositories.ClienteRepository;
import com.barberpro.repositories.UsuarioRepository;

/**
 * Logica de negocio del modulo de clientes.
 * No conoce HTTP: solo trabaja con entidades y DTOs.
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteMapper clienteMapper;

    public ClienteService(ClienteRepository clienteRepository,
                          UsuarioRepository usuarioRepository,
                          ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<ClienteResponse> listar(String buscar, Pageable pageable) {
        String texto = (buscar == null) ? "" : buscar.trim();
        Page<Cliente> pagina = clienteRepository.buscar(texto, pageable);
        return mapear(pagina);
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Integer id) {
        return clienteMapper.aRespuesta(obtenerEntidad(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest solicitud) {
        Usuario usuario = resolverUsuario(solicitud.idUsuario());
        Cliente cliente = clienteMapper.aEntidad(solicitud, usuario);
        return clienteMapper.aRespuesta(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(Integer id, ClienteRequest solicitud) {
        Cliente cliente = obtenerEntidad(id);
        clienteMapper.aplicarCambios(cliente, solicitud);
        cliente.setUsuario(resolverUsuario(solicitud.idUsuario()));
        return clienteMapper.aRespuesta(clienteRepository.save(cliente));
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!clienteRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Cliente no encontrado con id " + id);
        }
        clienteRepository.deleteById(id);
    }

    private Cliente obtenerEntidad(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id " + id));
    }

    private Usuario resolverUsuario(Integer idUsuario) {
        if (idUsuario == null) {
            return null;
        }
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id " + idUsuario));
    }

    private PaginaResponse<ClienteResponse> mapear(Page<Cliente> pagina) {
        return new PaginaResponse<>(
                pagina.getContent().stream().map(clienteMapper::aRespuesta).toList(),
                Math.toIntExact(pagina.getTotalElements()),
                pagina.getTotalPages(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.hasPrevious(),
                pagina.hasNext()
        );
    }
}

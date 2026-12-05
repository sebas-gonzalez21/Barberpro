package com.barberpro.mappers;

import org.springframework.stereotype.Component;

import com.barberpro.dtos.ClienteRequest;
import com.barberpro.dtos.ClienteResponse;
import com.barberpro.entities.Cliente;
import com.barberpro.entities.Usuario;

/**
 * Convierte entre la entidad Cliente y sus DTOs.
 * Mantener esta conversion aparte evita mezclar el modelo de base de datos
 * con lo que se expone por la API.
 */
@Component
public class ClienteMapper {

    public Cliente aEntidad(ClienteRequest solicitud, Usuario usuario) {
        Cliente cliente = new Cliente();
        aplicarCambios(cliente, solicitud);
        cliente.setUsuario(usuario);
        return cliente;
    }

    /** Copia los campos editables de la solicitud a la entidad. */
    public void aplicarCambios(Cliente cliente, ClienteRequest solicitud) {
        cliente.setNombreCompleto(solicitud.nombreCompleto().trim());
        cliente.setTelefono(limpiar(solicitud.telefono()));
        cliente.setCorreo(solicitud.correo() == null ? null : solicitud.correo().trim().toLowerCase());
        cliente.setFechaNacimiento(solicitud.fechaNacimiento());
        cliente.setNotas(solicitud.notas());
    }

    public ClienteResponse aRespuesta(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombreCompleto(),
                cliente.getTelefono(),
                cliente.getCorreo(),
                cliente.getFechaNacimiento(),
                cliente.getNotas(),
                cliente.getUsuario() != null,
                cliente.getFechaRegistro());
    }

    private String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}

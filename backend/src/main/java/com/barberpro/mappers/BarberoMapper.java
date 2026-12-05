package com.barberpro.mappers;

import java.util.List;

import org.springframework.stereotype.Component;

import com.barberpro.dtos.BarberoResponse;
import com.barberpro.dtos.ServicioResponse;
import com.barberpro.entities.Barbero;
import com.barberpro.entities.Usuario;

/** Convierte la entidad Barbero a su DTO de respuesta. */
@Component
public class BarberoMapper {

    private final ServicioMapper servicioMapper;

    public BarberoMapper(ServicioMapper servicioMapper) {
        this.servicioMapper = servicioMapper;
    }

    public BarberoResponse aRespuesta(Barbero barbero) {
        Usuario usuario = barbero.getUsuario();
        List<ServicioResponse> servicios = barbero.getServicios().stream()
                .map(servicioMapper::aRespuesta)
                .toList();

        return new BarberoResponse(
                barbero.getId(),
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                barbero.getEspecialidad(),
                usuario.getFotoPerfil(),
                barbero.getActivo(),
                servicios);
    }
}

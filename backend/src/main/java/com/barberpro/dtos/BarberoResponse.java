package com.barberpro.dtos;

import java.util.List;

/** Datos de un barbero que se devuelven al frontend. */
public record BarberoResponse(
        Integer id,
        Integer idUsuario,
        String nombreCompleto,
        String correo,
        String telefono,
        String especialidad,
        String fotoPerfil,
        Boolean activo,
        List<ServicioResponse> servicios
) {
}

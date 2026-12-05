package com.barberpro.dtos;

import java.time.LocalDateTime;

/** Datos del perfil del usuario autenticado. */
public record PerfilResponse(
        String nombreCompleto,
        String correo,
        String telefono,
        String rol,
        String fotoPerfil,
        LocalDateTime fechaRegistro
) {
}

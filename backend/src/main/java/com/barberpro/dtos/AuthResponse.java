package com.barberpro.dtos;

/**
 * Respuesta que se devuelve tras un registro o login exitoso.
 * "tipo" es el tipo de token; siempre "Bearer".
 */
public record AuthResponse(
        String token,
        String tipo,
        String correo,
        String nombreCompleto,
        String rol
) {
}

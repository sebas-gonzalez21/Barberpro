package com.barberpro.dtos;

/**
 * Respuesta tras actualizar el perfil. Incluye un token nuevo porque el
 * JWT usa el correo como sujeto y este pudo cambiar.
 */
public record PerfilActualizadoResponse(String token, PerfilResponse perfil) {
}

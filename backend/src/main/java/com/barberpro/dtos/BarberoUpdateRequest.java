package com.barberpro.dtos;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para actualizar un barbero. No cambia correo ni contrasena.
 */
public record BarberoUpdateRequest(

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombreCompleto,

        @Size(max = 20, message = "El telefono no puede superar 20 caracteres")
        String telefono,

        @Size(max = 100, message = "La especialidad no puede superar 100 caracteres")
        String especialidad,

        @Size(max = 255, message = "La foto no puede superar 255 caracteres")
        String fotoPerfil,

        Boolean activo,

        Set<Integer> serviciosIds
) {
}

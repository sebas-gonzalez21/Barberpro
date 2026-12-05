package com.barberpro.dtos;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear un barbero. Crea ademas su cuenta de usuario
 * (rol BARBERO) con la contrasena indicada.
 */
public record BarberoRequest(

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombreCompleto,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        String correo,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 6, max = 100, message = "La contrasena debe tener entre 6 y 100 caracteres")
        String contrasena,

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

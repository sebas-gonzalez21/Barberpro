package com.barberpro.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o actualizar un cliente.
 * "idUsuario" es opcional: vincula el cliente con una cuenta existente.
 */
public record ClienteRequest(

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombreCompleto,

        @Size(max = 20, message = "El telefono no puede superar 20 caracteres")
        String telefono,

        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        String correo,

        @Past(message = "La fecha de nacimiento debe estar en el pasado")
        LocalDate fechaNacimiento,

        @Size(max = 1000, message = "Las notas no pueden superar 1000 caracteres")
        String notas,

        Integer idUsuario
) {
}

package com.barberpro.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cambio de contrasena del propio usuario. */
public record CambioContrasenaRequest(

        @NotBlank(message = "La contrasena actual es obligatoria")
        String contrasenaActual,

        @NotBlank(message = "La contrasena nueva es obligatoria")
        @Size(min = 6, max = 100, message = "La contrasena nueva debe tener entre 6 y 100 caracteres")
        String contrasenaNueva
) {
}

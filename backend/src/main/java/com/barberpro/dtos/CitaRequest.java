package com.barberpro.dtos;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear una cita.
 * El cliente puede referenciarse con "clienteId" o crearse con "nuevoCliente".
 */
public record CitaRequest(

        Integer clienteId,

        @Valid
        ClienteNuevo nuevoCliente,

        // Opcional para el rol BARBERO (se asigna a si mismo). Obligatorio para
        // administrador y cliente (se valida en el servicio).
        Integer barberoId,

        @NotNull(message = "La fecha es obligatoria")
        @FutureOrPresent(message = "La fecha no puede ser en el pasado")
        LocalDate fecha,

        @NotNull(message = "La hora es obligatoria")
        LocalTime hora,

        @NotEmpty(message = "Debe indicar al menos un servicio")
        List<Integer> serviciosIds,

        @Size(max = 1000, message = "Las observaciones no pueden superar 1000 caracteres")
        String observaciones
) {

    /** Datos minimos para crear un cliente dentro de la creacion de una cita. */
    public record ClienteNuevo(
            @NotBlank(message = "El nombre completo es obligatorio")
            @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
            String nombreCompleto,

            @Size(max = 20, message = "El telefono no puede superar 20 caracteres")
            String telefono,

            @Email(message = "El correo no tiene un formato valido")
            @Size(max = 100, message = "El correo no puede superar 100 caracteres")
            String correo
    ) {
    }
}

package com.barberpro.exceptions;

/** Se lanza cuando se intenta registrar un correo que ya existe. */
public class CorreoYaRegistradoException extends RuntimeException {

    public CorreoYaRegistradoException(String correo) {
        super("Ya existe un usuario registrado con el correo: " + correo);
    }
}

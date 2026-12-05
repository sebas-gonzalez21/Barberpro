package com.barberpro.exceptions;

/**
 * Se lanza cuando los datos son válidos para el formato pero no cumplen
 * una regla de negocio (por ejemplo, hora fin anterior a hora inicio).
 */
public class SolicitudInvalidaException extends RuntimeException {

    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}

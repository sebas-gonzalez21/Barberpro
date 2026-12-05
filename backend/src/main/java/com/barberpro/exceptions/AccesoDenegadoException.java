package com.barberpro.exceptions;

/** Se lanza cuando un usuario intenta acceder a datos que no le corresponden. */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}

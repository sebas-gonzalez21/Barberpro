package com.barberpro.exceptions;

/** Se lanza cuando se busca un recurso que no existe (ej. un cliente). */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

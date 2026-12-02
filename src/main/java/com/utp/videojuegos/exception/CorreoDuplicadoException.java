package com.utp.videojuegos.exception;

/** Se lanza cuando se intenta registrar un correo que ya existe (HTTP 409). */
public class CorreoDuplicadoException extends RuntimeException {

    public CorreoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}

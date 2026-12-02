package com.utp.videojuegos.exception;

/** Se lanza cuando el correo o la contraseña no son correctos (HTTP 401). */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}

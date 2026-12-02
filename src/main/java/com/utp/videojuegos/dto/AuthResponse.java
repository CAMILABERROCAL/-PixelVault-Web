package com.utp.videojuegos.dto;

/** Respuesta del inicio de sesión: token JWT y datos básicos del usuario. */
public record AuthResponse(
    String token,
    String tipo,
    long expiraEnSegundos,
    String nombre,
    String correo,
    String rol
) {}

package com.utp.videojuegos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Genera y valida tokens JWT firmados con HMAC-SHA256. */
@Service
public class JwtService {

    private final SecretKey clave;
    private final long minutosExpiracion;

    public JwtService(
            @Value("${app.jwt.secret}") String secreto,
            @Value("${app.jwt.expiration-minutes:60}") long minutosExpiracion) {

        // El secreto debe tener al menos 32 caracteres (256 bits)
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.minutosExpiracion = minutosExpiracion;
    }

    public String generarToken(String correo, String rol, String nombre) {
        Date ahora = new Date();
        Date vence = new Date(ahora.getTime() + minutosExpiracion * 60_000);

        return Jwts.builder()
            .subject(correo)
            .claim("rol", rol)
            .claim("nombre", nombre)
            .issuedAt(ahora)
            .expiration(vence)
            .signWith(clave)
            .compact();
    }

    /** Lanza JwtException si el token es inválido, está alterado o venció. */
    public Claims leerToken(String token) {
        return Jwts.parser()
            .verifyWith(clave)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public String extraerCorreo(String token) {
        return leerToken(token).getSubject();
    }

    public long getSegundosExpiracion() {
        return minutosExpiracion * 60;
    }
}

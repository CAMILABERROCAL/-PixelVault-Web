package com.utp.videojuegos.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRETO =
        "secreto-de-prueba-con-mas-de-treinta-y-dos-caracteres";

    @Test
    void debeGenerarYLeerUnToken() {
        JwtService jwt = new JwtService(SECRETO, 60);

        String token = jwt.generarToken("admin@pixelvault.test", "ADMIN", "Admin");

        assertEquals("admin@pixelvault.test", jwt.extraerCorreo(token));
        assertEquals("ADMIN", jwt.leerToken(token).get("rol", String.class));
    }

    @Test
    void debeRechazarUnTokenAlterado() {
        JwtService jwt = new JwtService(SECRETO, 60);
        String token = jwt.generarToken("a@b.com", "CLIENTE", "Ana");

        assertThrows(JwtException.class,
            () -> jwt.leerToken(token + "x"));
    }

    @Test
    void debeRechazarUnTokenFirmadoConOtraClave() {
        JwtService emisor = new JwtService(SECRETO, 60);
        JwtService otro = new JwtService("otra-clave-distinta-con-mas-de-treinta-y-dos", 60);

        String token = emisor.generarToken("a@b.com", "CLIENTE", "Ana");

        assertThrows(JwtException.class, () -> otro.leerToken(token));
    }

    @Test
    void debeRechazarUnTokenVencido() {
        JwtService jwt = new JwtService(SECRETO, -1);
        String token = jwt.generarToken("a@b.com", "CLIENTE", "Ana");

        assertThrows(JwtException.class, () -> jwt.leerToken(token));
    }
}

package com.utp.videojuegos.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.utp.videojuegos.model.Rol;
import com.utp.videojuegos.model.Usuario;
import com.utp.videojuegos.repository.RolRepository;
import com.utp.videojuegos.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración (H2 en memoria) de autenticación JWT,
 * roles ADMIN/CLIENTE, validaciones y respuestas de error.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthSecurityIntegrationTest {

    private static final String VIDEOJUEGO_VALIDO = """
        {"titulo":"Hades","genero":"Roguelike","plataforma":"Steam",
         "precio":79.90,"imagenUrl":null,"descripcion":"Prueba","activo":true}
        """;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired RolRepository roles;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void prepararDatos() {
        usuarios.deleteAll();
        roles.deleteAll();

        Rol admin = nuevoRol("ADMIN");
        nuevoRol("CLIENTE");

        Usuario u = new Usuario();
        u.setNombre("Admin");
        u.setApellido("PixelVault");
        u.setCorreo("admin@pixelvault.test");
        u.setPasswordHash(encoder.encode("Admin123!"));
        u.setRolId(admin.getId());
        u.setActivo(true);
        usuarios.save(u);
    }

    private Rol nuevoRol(String nombre) {
        Rol rol = new Rol();
        rol.setNombre(nombre);
        return roles.save(rol);
    }

    private String login(String correo, String password) throws Exception {
        String respuesta = mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"" + correo + "\",\"password\":\"" + password + "\"}"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();

        JsonNode nodo = json.readTree(respuesta);
        assertEquals("Bearer", nodo.get("tipo").asText());
        return nodo.get("token").asText();
    }

    private void registrarCliente() throws Exception {
        mvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nombre":"Ana","apellido":"Lopez",
                     "correo":"ana@correo.com","password":"Clave1234"}
                    """))
            .andExpect(status().isCreated());
    }

    @Test
    void catalogoEsPublico() throws Exception {
        mvc.perform(get("/api/videojuegos")).andExpect(status().isOk());
    }

    @Test
    void swaggerEsPublico() throws Exception {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("PixelVault API"))
            .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists());
    }

    @Test
    void crearSinTokenDevuelve401() throws Exception {
        mvc.perform(post("/api/videojuegos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VIDEOJUEGO_VALIDO))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoDevuelve401() throws Exception {
        mvc.perform(delete("/api/videojuegos/1")
                .header("Authorization", "Bearer token.falso.aqui"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void registroCreaClienteYNoExponeElHash() throws Exception {
        mvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nombre":"Ana","apellido":"Lopez",
                     "correo":"Ana@Correo.com","password":"Clave1234"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.correo").value("ana@correo.com"))
            .andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.passwordHash").doesNotExist());

        String hash = usuarios.findByCorreo("ana@correo.com").orElseThrow().getPasswordHash();
        assertEquals(true, hash.startsWith("$2"), "La contraseña debe guardarse con BCrypt");
    }

    @Test
    void registroDuplicadoDevuelve409() throws Exception {
        registrarCliente();
        mvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nombre":"Ana","apellido":"Lopez",
                     "correo":"ana@correo.com","password":"Clave1234"}
                    """))
            .andExpect(status().isConflict());
    }

    @Test
    void registroConContrasenaCortaDevuelve400() throws Exception {
        mvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nombre":"Ana","apellido":"Lopez",
                     "correo":"ana@correo.com","password":"123"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.campos.password").exists());
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"admin@pixelvault.test\",\"password\":\"mala\"}"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"));
    }

    @Test
    void clienteNoPuedeCrearVideojuegos() throws Exception {
        registrarCliente();
        String token = login("ana@correo.com", "Clave1234");

        mvc.perform(post("/api/videojuegos")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(VIDEOJUEGO_VALIDO))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeHacerCrudCompleto() throws Exception {
        String token = login("admin@pixelvault.test", "Admin123!");

        String creado = mvc.perform(post("/api/videojuegos")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(VIDEOJUEGO_VALIDO))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.titulo").value("Hades"))
            .andReturn().getResponse().getContentAsString();

        long id = json.readTree(creado).get("id").asLong();

        mvc.perform(put("/api/videojuegos/" + id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(VIDEOJUEGO_VALIDO.replace("79.90", "59.90")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.precio").value(59.90));

        mvc.perform(get("/api/videojuegos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].titulo", hasItem("Hades")));

        mvc.perform(delete("/api/videojuegos/" + id)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isNoContent());
    }

    @Test
    void videojuegoInvalidoDevuelve400ConDetalle() throws Exception {
        String token = login("admin@pixelvault.test", "Admin123!");

        mvc.perform(post("/api/videojuegos")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"titulo":"","genero":"Accion","plataforma":"Steam","precio":-5}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.campos.titulo").exists())
            .andExpect(jsonPath("$.campos.precio").exists());
    }
}

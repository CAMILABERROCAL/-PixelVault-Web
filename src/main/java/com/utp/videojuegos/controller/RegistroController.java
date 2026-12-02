package com.utp.videojuegos.controller;

import com.utp.videojuegos.dto.RegistroRequest;
import com.utp.videojuegos.model.Usuario;
import com.utp.videojuegos.service.RegistroService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión con JWT")
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @Operation(summary = "Registrar cliente",
               description = "Crea un usuario con rol CLIENTE y contraseña cifrada con BCrypt")
    @PostMapping("/registro")
    public ResponseEntity<Map<String, String>> registrar(
            @Valid @RequestBody RegistroRequest request) {

        Usuario usuario = registroService.registrarCliente(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                    "mensaje", "Cliente registrado correctamente",
                    "correo", usuario.getCorreo()
                ));
    }
}
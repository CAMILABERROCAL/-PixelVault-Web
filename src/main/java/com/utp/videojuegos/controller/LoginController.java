package com.utp.videojuegos.controller;

import com.utp.videojuegos.dto.AuthResponse;
import com.utp.videojuegos.dto.LoginRequest;
import com.utp.videojuegos.model.Usuario;
import com.utp.videojuegos.repository.RolRepository;
import com.utp.videojuegos.security.JwtService;
import com.utp.videojuegos.service.LoginService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión con JWT")
public class LoginController {

    private final LoginService loginService;
    private final RolRepository rolRepository;
    private final JwtService jwtService;

    public LoginController(
            LoginService loginService,
            RolRepository rolRepository,
            JwtService jwtService) {

        this.loginService = loginService;
        this.rolRepository = rolRepository;
        this.jwtService = jwtService;
    }

    @Operation(summary = "Iniciar sesión",
               description = "Valida correo y contraseña y devuelve un token JWT")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        Usuario usuario = loginService.verificarCredenciales(request);

        String rol = rolRepository.findById(usuario.getRolId())
            .orElseThrow(() -> new IllegalStateException(
                "No se encontró el rol del usuario"
            ))
            .getNombre();

        String token = jwtService.generarToken(
            usuario.getCorreo(), rol, usuario.getNombre());

        return ResponseEntity.ok(new AuthResponse(
            token,
            "Bearer",
            jwtService.getSegundosExpiracion(),
            usuario.getNombre(),
            usuario.getCorreo(),
            rol
        ));
    }
}

package com.utp.videojuegos.service;

import com.utp.videojuegos.dto.LoginRequest;
import com.utp.videojuegos.exception.CredencialesInvalidasException;
import com.utp.videojuegos.model.Usuario;
import com.utp.videojuegos.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario verificarCredenciales(LoginRequest request) {

        // Buscar al usuario por su correo
        String correo = request.correo().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByCorreo(correo)
            .orElseThrow(() -> new CredencialesInvalidasException(
                "Correo o contraseña incorrectos"
            ));

        // Verificar que la cuenta esté activa
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new CredencialesInvalidasException(
                "Correo o contraseña incorrectos"
            );
        }

        // Comparar la contraseña con su hash BCrypt
        if (!passwordEncoder.matches(
                request.password(),
                usuario.getPasswordHash())) {

            throw new CredencialesInvalidasException(
                "Correo o contraseña incorrectos"
            );
        }

        return usuario;
    }
}
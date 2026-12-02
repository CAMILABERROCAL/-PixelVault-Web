package com.utp.videojuegos.service;

import com.utp.videojuegos.dto.RegistroRequest;
import com.utp.videojuegos.exception.CorreoDuplicadoException;
import com.utp.videojuegos.model.Usuario;
import com.utp.videojuegos.repository.RolRepository;
import com.utp.videojuegos.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistroService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrarCliente(RegistroRequest request) {

        // Normalizar el correo electrónico
        String correo = request.correo().trim().toLowerCase();

        // Verificar si el correo ya está registrado
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException(
                "El correo electrónico ya está registrado"
            );
        }

        // Buscar el rol CLIENTE en MySQL
        Long rolClienteId = rolRepository.findByNombre("CLIENTE")
            .orElseThrow(() -> new IllegalStateException(
                "No se encontró el rol CLIENTE en la base de datos"
            ))
            .getId();

        // Crear el usuario
        Usuario usuario = new Usuario();

        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setCorreo(correo);

        // Proteger la contraseña con BCrypt
        usuario.setPasswordHash(
            passwordEncoder.encode(request.password())
        );

        // Asignar siempre el rol CLIENTE
        usuario.setRolId(rolClienteId);
        usuario.setActivo(true);

        // Guardar el usuario en MySQL
        return usuarioRepository.save(usuario);
    }
}
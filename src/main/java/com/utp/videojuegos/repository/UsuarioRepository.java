package com.utp.videojuegos.repository;

import com.utp.videojuegos.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Buscar un usuario por su correo electrónico
    Optional<Usuario> findByCorreo(String correo);

    // Verificar si el correo ya está registrado
    boolean existsByCorreo(String correo);
}
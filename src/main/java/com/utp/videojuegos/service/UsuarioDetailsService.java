package com.utp.videojuegos.service;

import com.utp.videojuegos.model.Usuario;
import com.utp.videojuegos.model.Rol;
import com.utp.videojuegos.repository.UsuarioRepository;
import com.utp.videojuegos.repository.RolRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    public UsuarioDetailsService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByCorreo(
                correo.trim().toLowerCase()
        ).orElseThrow(() -> new UsernameNotFoundException(
                "Usuario no encontrado"
        ));

        Rol rol = rolRepository.findById(usuario.getRolId())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Rol no encontrado"
                ));

        return User.builder()
                .username(usuario.getCorreo())
                .password(usuario.getPasswordHash())
                .roles(rol.getNombre())
                .disabled(!Boolean.TRUE.equals(usuario.getActivo()))
                .build();
    }
}
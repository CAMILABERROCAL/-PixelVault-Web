package com.utp.videojuegos.service;

import com.utp.videojuegos.model.Videojuego;
import com.utp.videojuegos.repository.VideojuegoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VideojuegoServiceTest {

    private VideojuegoService service;
    private VideojuegoRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(VideojuegoRepository.class);
        service = new VideojuegoService(repository);
    }

    @Test
        void debeDesactivarVideojuego() {

        Videojuego juego = new Videojuego(1L, "Zelda", "Aventura", 199.9, 10, null);

        when(repository.findById(1L)).thenReturn(Optional.of(juego));

        boolean resultado = service.eliminar(1L);

        assertTrue(resultado);
        assertEquals(false, juego.getActivo());
        verify(repository).save(juego);
        verify(repository, never()).deleteById(any());
        }
        
    @Test
    void debeBuscarPorId() {

        Videojuego videojuego = new Videojuego(
                1L, "Mario", "Plataformas", 149.9, 5, null
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(videojuego));

        when(repository.findById(999L))
                .thenReturn(Optional.empty());

        assertTrue(service.buscarPorId(1L).isPresent());
        assertTrue(service.buscarPorId(999L).isEmpty());
    }

    @Test
    void debeActualizarVideojuego() {

        Videojuego existente = new Videojuego(
                1L, "FIFA", "Deportes", 249.9, 8, null
        );

        Videojuego datos = new Videojuego(
                null, "FIFA 24", "Deportes", 259.9, 6, null
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(repository.save(any(Videojuego.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        Optional<Videojuego> actualizado = service.actualizar(1L, datos);

        assertTrue(actualizado.isPresent());
        assertEquals("FIFA 24", actualizado.get().getTitulo());

        verify(repository).save(existente);
    }

    @Test
    void debeEliminarVideojuego() {

        when(repository.existsById(1L))
                .thenReturn(true);

        boolean eliminado = service.eliminar(1L);

        assertTrue(eliminado);

        verify(repository).deleteById(1L);
    }

    @Test
    void debeListarVideojuegos() {

        Videojuego juego1 = new Videojuego(
                1L, "Zelda", "Aventura", 199.9, 10, null
        );

        Videojuego juego2 = new Videojuego(
                2L, "Mario", "Plataformas", 149.9, 5, null
        );

        // Simulamos los videojuegos guardados en MySQL
        when(repository.findAll())
                .thenReturn(List.of(juego1, juego2));

        // Simulamos las licencias digitales disponibles
        when(repository.contarLicenciasDisponibles(1L))
                .thenReturn(3L);

        when(repository.contarLicenciasDisponibles(2L))
                .thenReturn(5L);

        // Ejecutamos el método
        List<Videojuego> resultado = service.listar();

        // Comprobamos los resultados
        assertEquals(2, resultado.size());

        assertEquals(3, resultado.get(0).getStock());
        assertEquals(5, resultado.get(1).getStock());

        verify(repository).findAll();
        verify(repository).contarLicenciasDisponibles(1L);
        verify(repository).contarLicenciasDisponibles(2L);
    }
}
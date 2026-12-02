package com.utp.videojuegos.controller;

import com.utp.videojuegos.model.Videojuego;
import com.utp.videojuegos.service.VideojuegoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videojuegos")
@Tag(name = "Videojuegos", description = "Catálogo público y CRUD para ADMIN")
public class VideojuegoController {

    private final VideojuegoService service;

    public VideojuegoController(VideojuegoService service) {
        this.service = service;
    }

    @Operation(summary = "Listar videojuegos (público)",
               description = "Incluye el stock calculado según licencias DISPONIBLES")
    @GetMapping
    public List<Videojuego> listar() {
        return service.listar();
    }

    @Operation(summary = "Buscar videojuego por id (público)")
    @GetMapping("/{id}")
    public ResponseEntity<Videojuego> buscar(@PathVariable Long id) {
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear videojuego (ADMIN)",
               security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    public ResponseEntity<Videojuego> crear(
            @Valid @RequestBody Videojuego videojuego) {
        Videojuego creado = service.crear(videojuego);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar videojuego (ADMIN)",
               security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{id}")
    public ResponseEntity<Videojuego> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Videojuego datos) {
        return service.actualizar(id, datos)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar videojuego (ADMIN)",
               security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}

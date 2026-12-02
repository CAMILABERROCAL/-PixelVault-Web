package com.utp.videojuegos.controller;

import com.utp.videojuegos.dto.CompraDtos.*;
import com.utp.videojuegos.service.CompraService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compras")
public class CompraController {

    private final CompraService service;

    public CompraController(CompraService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompraDto comprar(@Valid @RequestBody CompraRequest req, Authentication auth) {
        return service.comprar(auth.getName(), req);
    }

    @GetMapping("/mis")
    public List<CompraDto> mias(Authentication auth) {
        return service.misCompras(auth.getName());
    }
}
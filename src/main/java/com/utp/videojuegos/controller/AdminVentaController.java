package com.utp.videojuegos.controller;

import com.utp.videojuegos.dto.VentaDtos.ResumenVentasDto;
import com.utp.videojuegos.service.VentaService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/ventas")
public class AdminVentaController {

    private final VentaService service;

    public AdminVentaController(VentaService service) {
        this.service = service;
    }

    @GetMapping
    public ResumenVentasDto resumen() {
        return service.resumen();
    }
}
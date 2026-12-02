package com.utp.videojuegos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VentaDtos {
    public record VentaDto(String numeroOrden, LocalDateTime fecha, String cliente,
                           String correo, BigDecimal total, int licencias) {}

    public record ResumenVentasDto(BigDecimal totalVendido, BigDecimal ventasHoy,
                                   int pedidos, int licenciasVendidas, List<VentaDto> ventas) {}
}
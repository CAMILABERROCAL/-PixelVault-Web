package com.utp.videojuegos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CompraDtos {
    public record ItemRequest(@NotNull Long videojuegoId, @Min(1) int cantidad) {}
    public record CompraRequest(@NotEmpty List<@Valid ItemRequest> items) {}

    public record ItemDto(Long videojuegoId, String titulo, int cantidad, BigDecimal subtotal) {}
    public record LicenciaDto(String titulo, String plataforma, String clave) {}
    public record CompraDto(String numeroOrden, LocalDateTime fecha, BigDecimal total,
                            List<ItemDto> items, List<LicenciaDto> licencias) {}
}
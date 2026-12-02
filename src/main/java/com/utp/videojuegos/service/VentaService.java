package com.utp.videojuegos.service;

import com.utp.videojuegos.dto.VentaDtos.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Predicate;

@Service
public class VentaService {

    private final JdbcTemplate jdbc;

    public VentaService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public ResumenVentasDto resumen() {
        List<VentaDto> ventas = jdbc.query("""
            SELECT p.id, p.fecha_pedido, p.total, u.nombre, u.apellido, u.correo,
                   (SELECT COALESCE(SUM(d.cantidad), 0)
                      FROM detalle_pedido d WHERE d.pedido_id = p.id) AS licencias
            FROM pedidos p
            JOIN usuarios u ON u.id = p.usuario_id
            WHERE p.estado = 'PAGADO'
            ORDER BY p.id DESC
            """, (rs, n) -> {
                LocalDateTime fecha = rs.getTimestamp("fecha_pedido").toLocalDateTime();
                String numero = "PV-" + fecha.format(DateTimeFormatter.BASIC_ISO_DATE)
                        + "-" + String.format("%05d", rs.getLong("id"));
                return new VentaDto(numero, fecha,
                        rs.getString("nombre") + " " + rs.getString("apellido"),
                        rs.getString("correo"), rs.getBigDecimal("total"), rs.getInt("licencias"));
            });

        LocalDate hoy = LocalDate.now();

        return new ResumenVentasDto(
                sumar(ventas, v -> true),
                sumar(ventas, v -> v.fecha().toLocalDate().equals(hoy)),
                ventas.size(),
                ventas.stream().mapToInt(VentaDto::licencias).sum(),
                ventas);
    }

    private BigDecimal sumar(List<VentaDto> ventas, Predicate<VentaDto> filtro) {
        return ventas.stream().filter(filtro).map(VentaDto::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
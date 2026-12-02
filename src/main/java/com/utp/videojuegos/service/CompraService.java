package com.utp.videojuegos.service;

import com.utp.videojuegos.dto.CompraDtos.*;
import com.utp.videojuegos.exception.StockInsuficienteException;
import com.utp.videojuegos.repository.UsuarioRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class CompraService {

    private final JdbcTemplate jdbc;
    private final UsuarioRepository usuarios;

    public CompraService(JdbcTemplate jdbc, UsuarioRepository usuarios) {
        this.jdbc = jdbc;
        this.usuarios = usuarios;
    }

    @Transactional
    public CompraDto comprar(String correo, CompraRequest req) {
        Long usuarioId = usuarios.findByCorreo(correo).orElseThrow().getId();

        // Une duplicados y ordena por id (evita deadlocks entre compras simultáneas)
        Map<Long, Integer> pedido = new TreeMap<>();
        req.items().forEach(i -> pedido.merge(i.videojuegoId(), i.cantidad(), Integer::sum));

        long pedidoId = insertar(
            "INSERT INTO pedidos (usuario_id, total, estado) VALUES (?, 0, 'PAGADO')", usuarioId);

        BigDecimal total = BigDecimal.ZERO;

        for (var e : pedido.entrySet()) {
            Long juegoId = e.getKey();
            int cantidad = e.getValue();

            var juego = jdbc.queryForList(
                "SELECT titulo, precio FROM videojuegos WHERE id = ? AND activo = 1", juegoId);
            if (juego.isEmpty()) {
                throw new StockInsuficienteException("El videojuego " + juegoId + " no está disponible");
            }
            String titulo = (String) juego.get(0).get("titulo");
            BigDecimal precio = (BigDecimal) juego.get(0).get("precio");

            // Bloquea las licencias que se van a vender
            var licencias = jdbc.queryForList("""
                SELECT id FROM licencias
                WHERE videojuego_id = ? AND estado = 'DISPONIBLE'
                ORDER BY id LIMIT ? FOR UPDATE
                """, juegoId, cantidad);

            if (licencias.size() < cantidad) {
                throw new StockInsuficienteException(
                    "Solo quedan " + licencias.size() + " licencias de \"" + titulo + "\"");
            }

            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cantidad));
            total = total.add(subtotal);

            long detalleId = insertar("""
                INSERT INTO detalle_pedido (pedido_id, videojuego_id, cantidad, precio_unitario, subtotal)
                VALUES (?, ?, ?, ?, ?)
                """, pedidoId, juegoId, cantidad, precio, subtotal);

            for (var l : licencias) {
                jdbc.update("UPDATE licencias SET estado = 'VENDIDA', detalle_pedido_id = ? WHERE id = ?",
                        detalleId, l.get("id"));
            }
        }

        jdbc.update("UPDATE pedidos SET total = ? WHERE id = ?", total, pedidoId);
        jdbc.update("INSERT INTO pagos (pedido_id, monto, metodo_pago, estado) VALUES (?, ?, 'SIMULADO', 'APROBADO')",
                pedidoId, total);

        return armar(pedidoId);
    }

    public List<CompraDto> misCompras(String correo) {
        Long usuarioId = usuarios.findByCorreo(correo).orElseThrow().getId();
        return jdbc.queryForList("SELECT id FROM pedidos WHERE usuario_id = ? ORDER BY id DESC", Long.class, usuarioId)
                .stream().map(this::armar).toList();
    }

    private CompraDto armar(long pedidoId) {
        var cab = jdbc.query("SELECT fecha_pedido, total FROM pedidos WHERE id = ?",
                (rs, n) -> Map.entry(rs.getTimestamp("fecha_pedido").toLocalDateTime(), rs.getBigDecimal("total")),
                pedidoId).get(0);

        var items = jdbc.query("""
            SELECT d.videojuego_id, v.titulo, d.cantidad, d.subtotal
            FROM detalle_pedido d JOIN videojuegos v ON v.id = d.videojuego_id
            WHERE d.pedido_id = ? ORDER BY d.id
            """, (rs, n) -> new ItemDto(rs.getLong("videojuego_id"), rs.getString("titulo"),
                    rs.getInt("cantidad"), rs.getBigDecimal("subtotal")), pedidoId);

        var licencias = jdbc.query("""
            SELECT v.titulo, v.plataforma, l.clave_activacion
            FROM licencias l
            JOIN detalle_pedido d ON d.id = l.detalle_pedido_id
            JOIN videojuegos v ON v.id = d.videojuego_id
            WHERE d.pedido_id = ? ORDER BY l.id
            """, (rs, n) -> new LicenciaDto(rs.getString("titulo"), rs.getString("plataforma"),
                    rs.getString("clave_activacion")), pedidoId);

        String numero = "PV-" + cab.getKey().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + String.format("%05d", pedidoId);

        return new CompraDto(numero, cab.getKey(), cab.getValue(), items, licencias);
    }

    private long insertar(String sql, Object... args) {
        var kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }
}
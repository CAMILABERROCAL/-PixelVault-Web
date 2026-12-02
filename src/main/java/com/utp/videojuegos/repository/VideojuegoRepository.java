package com.utp.videojuegos.repository;

import com.utp.videojuegos.model.Videojuego;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VideojuegoRepository
        extends JpaRepository<Videojuego, Long> {

    @Query(value = """
        SELECT COUNT(*)
        FROM licencias
        WHERE videojuego_id = :videojuegoId
        AND estado = 'DISPONIBLE'
        """, nativeQuery = true)
    long contarLicenciasDisponibles(
            @Param("videojuegoId") Long videojuegoId);

    @Modifying
    @Query(value = """
        INSERT INTO licencias (videojuego_id, clave_activacion, estado)
        VALUES (:videojuegoId, :claveActivacion, 'DISPONIBLE')
        """, nativeQuery = true)
    void insertarLicencia(
            @Param("videojuegoId") Long videojuegoId,
            @Param("claveActivacion") String claveActivacion);

    @Modifying
    @Query(value = """
        DELETE FROM detalle_pedido
        WHERE videojuego_id = :videojuegoId
        """, nativeQuery = true)
    void eliminarDetallePedidoPorVideojuegoId(
            @Param("videojuegoId") Long videojuegoId);

    @Modifying
    @Query(value = """
        DELETE FROM licencias
        WHERE videojuego_id = :videojuegoId
        """, nativeQuery = true)
    void eliminarLicenciasPorVideojuegoId(
            @Param("videojuegoId") Long videojuegoId);
}
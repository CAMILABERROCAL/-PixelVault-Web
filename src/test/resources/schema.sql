-- Solo para pruebas (H2): tabla de licencias que consulta VideojuegoRepository
CREATE TABLE IF NOT EXISTS licencias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    videojuego_id BIGINT NOT NULL,
    clave_activacion VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE'
);

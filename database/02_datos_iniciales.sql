-- =====================================================================
-- PixelVault - Datos iniciales (ejecutar DESPUES de 01_pixelvault_estructura.sql)
-- Es seguro ejecutarlo varias veces: no duplica roles ni usuarios.
--
-- Credenciales de prueba (contrasenas cifradas con BCrypt):
--   ADMIN   : admin@pixelvault.test      / Admin123!
--   CLIENTE : cliente.prueba@pixelvault.test / Cliente123
-- =====================================================================
USE pixelvault_db;

INSERT IGNORE INTO roles (nombre) VALUES ('CLIENTE'), ('ADMIN');

INSERT INTO usuarios (nombre, apellido, correo, password_hash, rol_id, activo)
SELECT 'Administrador', 'PixelVault', 'admin@pixelvault.test',
       '$2a$10$WFbBQpESZrQp18dV7K3qXOGiSsr6FXumbEZ55MkA77AzD92frPcq.',
       (SELECT id FROM roles WHERE nombre = 'ADMIN'), 1
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE correo = 'admin@pixelvault.test');

INSERT INTO usuarios (nombre, apellido, correo, password_hash, rol_id, activo)
SELECT 'Cliente', 'Prueba', 'cliente.prueba@pixelvault.test',
       '$2a$10$Z9mi0HzfcGkpHN/5pJ1r1OZm0uzQo0vHiIhQHvFZExB4tcyAdvKZm',
       (SELECT id FROM roles WHERE nombre = 'CLIENTE'), 1
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE correo = 'cliente.prueba@pixelvault.test');

-- Videojuegos de ejemplo (solo si la tabla esta vacia)
INSERT INTO videojuegos (titulo, descripcion, genero, plataforma, precio, imagen_url, activo)
SELECT * FROM (
  SELECT 'The Legend of Zelda: TOTK' AS titulo, 'Videojuego de aventura y exploración.' AS descripcion,
         'Aventura' AS genero, 'Nintendo Switch' AS plataforma, 250.00 AS precio, '/img/zelda.jpg' AS imagen_url, 1 AS activo
  UNION ALL SELECT 'EA Sports FC 24', 'Videojuego de simulación de fútbol.', 'Deportes', 'EA App', 199.90, '/img/ea-sports.jpg', 1
  UNION ALL SELECT 'God of War Ragnarok', 'Videojuego de acción y aventura.', 'Acción', 'Steam', 229.90, '/img/god-of-war.jpg', 1
) AS ejemplo
WHERE NOT EXISTS (SELECT 1 FROM videojuegos);

-- Licencias DISPONIBLES de ejemplo (el stock del catalogo se calcula contando estas filas)
INSERT INTO licencias (videojuego_id, clave_activacion, estado)
SELECT v.id, CONCAT('DEMO-', v.id, '-', n.n), 'DISPONIBLE'
FROM videojuegos v
JOIN (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3) n
WHERE NOT EXISTS (SELECT 1 FROM licencias);

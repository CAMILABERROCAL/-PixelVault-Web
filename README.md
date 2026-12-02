# PixelVault – Sistema Web para la Gestión y Venta de Videojuegos

Proyecto de **Desarrollo Web Integrado** (UTP). Tercer avance / versión V3.

| Capa | Tecnología |
|---|---|
| Frontend | Angular 22 (standalone, signals, reactive forms) – carpeta `frontend/` |
| API REST | Spring Boot 3.3.4, Java 17 – puerto **8081** |
| Seguridad | Spring Security + **JWT** (stateless), BCrypt, roles `ADMIN` y `CLIENTE` |
| Persistencia | JPA / Hibernate + MySQL (`pixelvault_db`) |
| Documentación | Swagger UI (springdoc-openapi) |
| Pruebas | JUnit 5 + Mockito (servicio), integración con MockMvc + H2 (seguridad) |

```
Angular (4200) ──/api──▶ Spring Boot REST (8081) ──▶ JPA/Hibernate ──▶ MySQL
```

## 1. Base de datos
Ejecuta en MySQL Workbench, en este orden:
1. `database/01_pixelvault_estructura.sql` (crea `pixelvault_db` y las 7 tablas)
2. `database/02_datos_iniciales.sql` (roles, usuarios de prueba, 3 videojuegos y licencias)

Usuarios de prueba:

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@pixelvault.test` | `Admin123!` |
| CLIENTE | `cliente.prueba@pixelvault.test` | `Cliente123` |

## 2. Backend
Variables de entorno:
- `DB_PASSWORD`: contraseña del usuario `root` de MySQL (obligatoria)
- `JWT_SECRET`: opcional, mínimo 32 caracteres (hay un valor por defecto solo para desarrollo)

```
mvn spring-boot:run
```
- Swagger UI: http://localhost:8081/swagger-ui.html
  1. `POST /api/auth/login` con un usuario de prueba y copia el `token`.
  2. Pulsa **Authorize** y pega el token para probar las rutas de ADMIN.

## 3. Frontend Angular
Requiere Node.js 20 o superior.
```
cd frontend
npm install
npm start
```
Abre http://localhost:4200 (el proxy `proxy.conf.json` reenvía `/api` e `/img` al backend en 8081).

## 4. Pruebas del backend
```
mvn test
```
- `VideojuegoServiceTest`: 5 pruebas unitarias del servicio (Mockito).
- `JwtServiceTest`: generación, lectura y rechazo de tokens alterados o vencidos.
- `AuthSecurityIntegrationTest`: registro, login, 401/403/409/400, CRUD como ADMIN y Swagger (usa H2, no necesita MySQL).

## 5. Endpoints

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/registro` | Público (crea CLIENTE) |
| POST | `/api/auth/login` | Público (devuelve JWT) |
| GET | `/api/videojuegos`, `/api/videojuegos/{id}` | Público |
| POST / PUT / DELETE | `/api/videojuegos[/{id}]` | Solo ADMIN (Bearer token) |

Códigos de error: `400` datos inválidos (incluye detalle por campo), `401` sin token o credenciales incorrectas, `403` rol sin permiso, `409` correo duplicado o videojuego con registros asociados.

## 6. Estructura del frontend (`frontend/src/app`)
- `core/`: modelos, servicios REST (`auth`, `videojuego`, `cart`), interceptor JWT, guards (`authGuard`, `adminGuard`), validadores personalizados.
- `components/`: `navbar`, `video-card`, `cart-drawer`, `campo-error` (mensajes de validación).
- `pages/`: `catalogo`, `login`, `registro`, `admin-panel`, `admin-form` (crear/editar), `no-encontrado`.
- Rutas en `app.routes.ts`; `/admin/**` protegidas por `adminGuard`.

## Alcance y pendientes
Implementado: catálogo público, registro/login con JWT, roles, CRUD de videojuegos (ADMIN), carrito demostrativo, validaciones en frontend y backend, Swagger.
Pendiente para próximos avances: pedidos, pago simulado, asignación de licencias y despliegue en la nube.

`legacy-static/` conserva las páginas HTML/JS del primer diseño; ya no las usa el backend y se pueden borrar.


## Preparación para GitHub y Render
- No subas contraseñas, tokens o archivos `.env`. La conexión usa `DB_PASSWORD`, `DB_USER` y `DB_URL`.
- El puerto del backend admite `PORT` (por defecto 8081).
- Para Render se necesita **una base MySQL accesible desde Render**; `127.0.0.1` apunta a la propia instancia de Render, no a tu PC.
- Define `JWT_SECRET` (clave segura propia) y `CORS_ALLOWED_ORIGINS` (dominio público del frontend).
- El frontend Angular usa `frontend/proxy.conf.json` solo para desarrollo local. Para producción hay que configurar el enrutamiento `/api` y `/img` al backend público, o configurar una URL base de API.
- No ejecutes `database/01_pixelvault_estructura.sql` contra una base con datos existentes: incluye instrucciones `DROP TABLE`.

package com.utp.videojuegos.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Swagger / OpenAPI.
 * Swagger UI: http://localhost:8081/swagger-ui.html
 * Para probar rutas protegidas: POST /api/auth/login, copiar el token y
 * pulsar "Authorize".
 */
@Configuration
@OpenAPIDefinition(info = @Info(
    title = "PixelVault API",
    version = "2.0",
    description = "API REST para la gestión y venta de videojuegos digitales"))
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT")
public class OpenApiConfig {
}

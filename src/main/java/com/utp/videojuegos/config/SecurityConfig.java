package com.utp.videojuegos.config;

import com.utp.videojuegos.security.JwtAuthFilter;
import com.utp.videojuegos.security.JwtService;
import com.utp.videojuegos.service.UsuarioDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Seguridad stateless con JWT:
 *  - Sin sesión en el servidor: cada solicitud trae su token Bearer.
 *  - CSRF desactivado: no se usan cookies de sesión, por lo que no aplica.
 *  - Roles: ADMIN (gestiona videojuegos) y CLIENTE (consulta y compra).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtService jwtService,
            UsuarioDetailsService usuarioDetailsService) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(sesion ->
                sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Registro e inicio de sesión
                .requestMatchers("/api/auth/**").permitAll()

                // Documentación Swagger
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**",
                                 "/swagger-ui.html").permitAll()

                // Catálogo público
                .requestMatchers(HttpMethod.GET,
                                 "/api/videojuegos",
                                 "/api/videojuegos/**").permitAll()

                // Crear, editar y eliminar videojuegos: solo ADMIN
                .requestMatchers("/api/videojuegos",
                                 "/api/videojuegos/**").hasRole("ADMIN")

                // Recursos estáticos
                .requestMatchers("/", "/img/**", "/error").permitAll()

                // Solo los clientes compran; el admin gestiona el catálogo
                .requestMatchers("/api/compras/**").hasRole("CLIENTE")

                // Reportes: solo ADMIN
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, e) ->
                    escribirError(response, 401, "No autenticado",
                        "Debes iniciar sesión para acceder a este recurso"))
                .accessDeniedHandler((request, response, e) ->
                    escribirError(response, 403, "Acceso denegado",
                        "Tu rol no tiene permiso para realizar esta acción"))
            )

            .addFilterBefore(
                new JwtAuthFilter(jwtService, usuarioDetailsService),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:http://localhost:4200}")
            List<String> origenesPermitidos) {

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origenesPermitidos);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", config);
        return fuente;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void escribirError(jakarta.servlet.http.HttpServletResponse response,
                               int estado, String error, String mensaje)
            throws java.io.IOException {

        response.setStatus(estado);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(String.format(
            "{\"status\":%d,\"error\":\"%s\",\"mensaje\":\"%s\"}",
            estado, error, mensaje));
    }
}

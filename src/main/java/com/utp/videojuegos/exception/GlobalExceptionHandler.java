package com.utp.videojuegos.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Convierte las excepciones en respuestas JSON con el código HTTP correcto
 * (400, 401, 409), en lugar de devolver un 500 genérico.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> datosInvalidos(
            MethodArgumentNotValidException ex) {

        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            campos.putIfAbsent(error.getField(), error.getDefaultMessage())
        );

        Map<String, Object> cuerpo = cuerpo(
            HttpStatus.BAD_REQUEST, "Hay datos inválidos en la solicitud");
        cuerpo.put("campos", campos);
        return ResponseEntity.badRequest().body(cuerpo);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonIlegible(
            HttpMessageNotReadableException ex) {

        return ResponseEntity.badRequest().body(cuerpo(
            HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es un JSON válido"));
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<Map<String, Object>> credenciales(
            CredencialesInvalidasException ex) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(cuerpo(HttpStatus.UNAUTHORIZED, ex.getMessage()));
    }

    @ExceptionHandler(CorreoDuplicadoException.class)
    public ResponseEntity<Map<String, Object>> correoDuplicado(
            CorreoDuplicadoException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(cuerpo(HttpStatus.CONFLICT, ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> integridad(
            DataIntegrityViolationException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(cuerpo(
            HttpStatus.CONFLICT,
            "La operación viola una restricción de la base de datos "
                + "(por ejemplo, el videojuego tiene licencias o pedidos asociados)"));
    }

        @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<Map<String, Object>> sinStock(StockInsuficienteException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(cuerpo(HttpStatus.CONFLICT, ex.getMessage()));
    }

    private Map<String, Object> cuerpo(HttpStatus estado, String mensaje) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("timestamp", LocalDateTime.now().toString());
        cuerpo.put("status", estado.value());
        cuerpo.put("error", estado.getReasonPhrase());
        cuerpo.put("mensaje", mensaje);
        return cuerpo;
    }
}

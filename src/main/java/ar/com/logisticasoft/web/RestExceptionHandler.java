package ar.com.logisticasoft.web;

import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.time.Instant;
import java.util.*;

@ControllerAdvice
public class RestExceptionHandler {

  @ExceptionHandler(BadCredentialsException.class)
  public ResponseEntity<Object> handleBadCreds(BadCredentialsException ex) {
   return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
      .body(Map.of(
          "status", 401,
          "error", "Unauthorized",
          "message", ex.getMessage(),     // <--- ahora verás “Refresh inválido”, “revocado”, etc.
          "timestamp", java.time.OffsetDateTime.now(java.time.ZoneId.of("America/Argentina/Cordoba"))
      ));
  }

  @ExceptionHandler(DisabledException.class)
  public ResponseEntity<Map<String, Object>> disabled(DisabledException ex) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
      .body(Map.of("timestamp", Instant.now(), "status", 403, "error", "Forbidden",
                   "message", "Usuario deshabilitado"));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<Map<String, Object>> badJson(HttpMessageNotReadableException ex) {
    return ResponseEntity.badRequest()
      .body(Map.of("timestamp", Instant.now(), "status", 400, "error", "Bad Request",
                   "message", "JSON inválido"));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> beanValidation(MethodArgumentNotValidException ex) {
    var errors = ex.getBindingResult().getFieldErrors().stream()
      .map(fe -> Map.of("field", fe.getField(), "message", fe.getDefaultMessage()))
      .toList();
    return ResponseEntity.badRequest()
      .body(Map.of("timestamp", Instant.now(), "status", 400, "error", "Bad Request",
                   "message", "Validación fallida", "errors", errors));
  }
}

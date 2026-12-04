package com.gameshelf.controller.api;

import com.gameshelf.exception.DuplicateGameException;
import com.gameshelf.exception.GameNotFoundException;
import com.gameshelf.exception.InvalidGenreException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestión de errores de la API REST (solo para los controladores del paquete api).
 * Responsabilidad: devolver siempre un JSON con el mismo formato:
 * { "message": "texto general", "errors": { "campo": "mensaje", ... } }
 * para que la pantalla pueda marcar en rojo cada campo erróneo.
 * Tiene prioridad sobre GlobalExceptionHandler, que devuelve páginas HTML.
 */
@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    public record ApiError(String message, Map<String, String> errors) {
    }

    /** Fallos de @Valid: un mensaje por campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> {
            // La regla de fecha (isFechaLanzamientoValida) se muestra junto al campo de la fecha
            String campo = "fechaLanzamientoValida".equals(e.getField()) ? "fechaLanzamiento" : e.getField();
            errores.putIfAbsent(campo, e.getDefaultMessage());
        });
        return new ApiError("Revisa los campos marcados.", errores);
    }

    /** JSON mal formado o tipos incorrectos (por ejemplo, una fecha que no es aaaa-mm-dd). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleUnreadable(HttpMessageNotReadableException ex) {
        return new ApiError("Los datos enviados no tienen un formato válido (revisa la fecha).", Map.of());
    }

    @ExceptionHandler(GameNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(GameNotFoundException ex) {
        return new ApiError(ex.getMessage(), Map.of());
    }

    @ExceptionHandler(DuplicateGameException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleDuplicate(DuplicateGameException ex) {
        return new ApiError(ex.getMessage(), Map.of("titulo", ex.getMessage()));
    }

    @ExceptionHandler(InvalidGenreException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidGenre(InvalidGenreException ex) {
        return new ApiError(ex.getMessage(), Map.of("generoIds", ex.getMessage()));
    }
}

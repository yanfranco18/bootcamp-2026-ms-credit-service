package bootcamp.micro.credit_service.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Manejo de nuestra excepción personalizada
    @ExceptionHandler(CustomerException.class)
    public ResponseEntity<ErrorResponse> handleCustomerException(CustomerException ex) {
        log.error("Error de negocio: {}", ex.getMessage());
        ErrorResponse error = new ErrorResponse(
                ex.getStatus().value(),
                ex.getMessage(),
                LocalDateTime.now(),
                Collections.emptyList()
        );
        return new ResponseEntity<>(error, ex.getStatus());
    }

    // Manejo de errores de validación (@Valid)
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(WebExchangeBindException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        log.error("Errores de validación: {}", errors);

        ErrorResponse error = new ErrorResponse(
                ex.getStatusCode().value(),
                "Error de validación de datos",
                LocalDateTime.now(),
                errors
        );
        return new ResponseEntity<>(error, ex.getStatusCode());
    }
}

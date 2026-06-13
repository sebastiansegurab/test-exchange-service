package pe.test.exchange.application.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.test.exchange.application.dto.ErrorResponse;
import pe.test.exchange.domain.exception.BusinessException;
import pe.test.exchange.domain.exception.ErrorCode;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex) {

        Map<String, String> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        DefaultMessageSourceResolvable::getDefaultMessage,
                        (first, second) -> first
                ));

        ErrorResponse response = ErrorResponse.builder()
                .codigo(ErrorCode.INVALID_REQUEST.name())
                .mensaje("La solicitud enviada no es válida.")
                .fechaHora(LocalDateTime.now())
                .detalles(details)
                .build();

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex) {

        Map<String, String> detalles = new HashMap<>();

        Throwable cause = ex.getCause();

        if (cause instanceof InvalidFormatException invalidFormatException) {
            String field = invalidFormatException.getPath().stream()
                    .findFirst()
                    .map(JsonMappingException.Reference::getFieldName)
                    .orElse("request");

            detalles.put(field,"El valor enviado tiene un formato inválido.");
        } else {
            detalles.put("request", "El cuerpo de la solicitud es inválido.");
        }

        return ResponseEntity.badRequest()
                .body(
                        ErrorResponse.builder()
                                .codigo(ErrorCode.INVALID_REQUEST.name())
                                .mensaje("La solicitud enviada no es válida.")
                                .fechaHora(LocalDateTime.now())
                                .detalles(detalles)
                                .build()
                );
    }

    @ExceptionHandler(CallNotPermittedException.class)
    public ResponseEntity<ErrorResponse> handleCircuitOpen(
            CallNotPermittedException ex) {

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(
                        ErrorResponse.builder()
                                .codigo(ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE.name())
                                .mensaje("El servicio se encuentra temporalmente no disponible.")
                                .fechaHora(LocalDateTime.now())
                                .detalles(Map.of())
                                .build()
                );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex) {

        HttpStatus status = switch (ex.getErrorCode()) {

            case INVALID_REQUEST ->
                    HttpStatus.BAD_REQUEST;

            case BUSINESS_RULE_VIOLATION ->
                    HttpStatus.UNPROCESSABLE_CONTENT;

            case INVALID_CONFIGURATION ->
                    HttpStatus.BAD_GATEWAY;

            case EXTERNAL_SERVICE_UNAVAILABLE ->
                    HttpStatus.SERVICE_UNAVAILABLE;

            case EXTERNAL_SERVICE_LIMIT_EXCEEDED ->
                    HttpStatus.TOO_MANY_REQUESTS;

            default ->
                    HttpStatus.INTERNAL_SERVER_ERROR;
        };

        return ResponseEntity.status(status)
                .body(
                        ErrorResponse.builder()
                                .codigo(ex.getErrorCode().name())
                                .mensaje(ex.getMessage())
                                .fechaHora(LocalDateTime.now())
                                .detalles(Map.of())
                                .build()
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception ex) {

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        ErrorResponse.builder()
                                .codigo(ErrorCode.INTERNAL_SERVER_ERROR.name())
                                .mensaje("Ocurrió un error inesperado.")
                                .fechaHora(LocalDateTime.now())
                                .detalles(Map.of())
                                .build()
                );
    }
}
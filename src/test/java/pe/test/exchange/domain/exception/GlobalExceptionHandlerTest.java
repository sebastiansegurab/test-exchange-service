package pe.test.exchange.domain.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import pe.test.exchange.application.dto.ErrorResponse;
import pe.test.exchange.application.exception.GlobalExceptionHandler;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler - Tests Unitarios")
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler handler;

    @Test
    @DisplayName("Debe retornar 400 con los detalles de campos inválidos")
    void debeRetornarStatus400ConDetallesDeCamposInvalidos() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("request", "monto", "El monto es obligatorio.");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<ErrorResponse> response = handler.handleValidationException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().codigo()).isEqualTo(ErrorCode.INVALID_REQUEST.name());
        assertThat(response.getBody().detalles()).containsEntry("monto", "El monto es obligatorio.");
        assertThat(response.getBody().fechaHora()).isNotNull();
    }

    @Test
    @DisplayName("Debe retornar el primer error cuando hay múltiples en el mismo campo")
    void debeRetonarPrimerErrorCuandoHayMultiplesEnUnCampo() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError error1 = new FieldError("request", "monto", "Error 1");
        FieldError error2 = new FieldError("request", "monto", "Error 2");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(error1, error2));

        ResponseEntity<ErrorResponse> response = handler.handleValidationException(ex);

        assertThat(response.getBody().detalles()).containsEntry("monto", "Error 1");
    }

    @Test
    @DisplayName("Debe retornar 400 cuando el cuerpo de la solicitud es inválido")
    void debeRetonarStatus400CuandoRequestEsInvalida() {
        HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);
        when(ex.getCause()).thenReturn(new RuntimeException("parse error"));

        ResponseEntity<ErrorResponse> response = handler.handleHttpMessageNotReadable(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().codigo()).isEqualTo(ErrorCode.INVALID_REQUEST.name());
        assertThat(response.getBody().detalles()).containsKey("request");
    }

    @Test
    @DisplayName("Debe retornar 400 cuando la solicitud no es valida")
    void debeRetonarStatus400CuandoSolicitudNoEsValida() {
        BusinessException ex = new BusinessException(ErrorCode.INVALID_REQUEST, "Solicitud inválida");

        ResponseEntity<ErrorResponse> response = handler.handleBusinessException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().codigo()).isEqualTo(ErrorCode.INVALID_REQUEST.name());
        assertThat(response.getBody().mensaje()).isEqualTo("Solicitud inválida");
    }

    @Test
    @DisplayName("Debe retornar 422 cuando el contenido no es procesable")
    void debeRetonarStatus422CuandoContenidoNoEsProcesable() {
        BusinessException ex = new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "Moneda no soportada");

        ResponseEntity<ErrorResponse> response = handler.handleBusinessException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    @DisplayName("Debe retornar 503 cuando el servicio externo no está disponible")
    void debeRetornarStatus503CuandoServicioExternoNoEstaDisponible() {
        BusinessException ex = new BusinessException(ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE, "Servicio no disponible");

        ResponseEntity<ErrorResponse> response = handler.handleBusinessException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    @DisplayName("Debe retornar 429 cuando se excede el límite del servicio externo")
    void debeRetornarStatus429CuandoSeExcedeLimiteDeServicioExterno() {
        BusinessException ex = new BusinessException(ErrorCode.EXTERNAL_SERVICE_LIMIT_EXCEEDED, "Cuota excedida");

        ResponseEntity<ErrorResponse> response = handler.handleBusinessException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    @DisplayName("Debe retornar 503 cuando la configuración es inválida")
    void debeRetornarStatus503CuandoConfiguracionEsInvalida() {
        BusinessException ex = new BusinessException(ErrorCode.INVALID_CONFIGURATION, "API key inválida");

        ResponseEntity<ErrorResponse> response = handler.handleBusinessException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
    }

    @Test
    @DisplayName("Debe retornar 500 ante cualquier excepción inesperada")
    void debeRetornarStatus500AnteCualquierExcepcionInesperada() {
        Exception ex = new RuntimeException("Error inesperado");

        ResponseEntity<ErrorResponse> response = handler.handleUnexpectedException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().codigo()).isEqualTo(ErrorCode.INTERNAL_SERVER_ERROR.name());
    }

    @Test
    @DisplayName("Debe retornar detalle del campo cuando el formato del mensaje no es legible")
    void debeRetornarDetalleDelCampoCuandoFormatoDeMensajeNoEsLegible() {

        InvalidFormatException cause =
                InvalidFormatException.from(
                        null,
                        "Formato inválido",
                        "abc",
                        Integer.class
                );

        cause.prependPath(new Object(), "monto");

        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException(
                        "JSON inválido",
                        cause,
                        null
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleHttpMessageNotReadable(ex);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(response.getBody()).isNotNull();

        assertThat(response.getBody().codigo())
                .isEqualTo("INVALID_REQUEST");

        assertThat(response.getBody().detalles())
                .containsEntry("monto", "El valor enviado tiene un formato inválido.");
    }

    @Test
    @DisplayName("Debe retornar 503 cuando el circuit breaker está abierto")
    void debeRetornarStatus503CuandoCircuitBreakerEstaAbierto() {
        CallNotPermittedException ex =
                CallNotPermittedException.createCallNotPermittedException(
                        CircuitBreaker.ofDefaults("exchangeRateApi")
                );

        ResponseEntity<ErrorResponse> response =
                handler.handleCircuitOpen(ex);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);

        assertThat(response.getBody()).isNotNull();

        assertThat(response.getBody().codigo())
                .isEqualTo(ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE.name());

        assertThat(response.getBody().mensaje())
                .isEqualTo("El servicio se encuentra temporalmente no disponible.");

        assertThat(response.getBody().detalles()).isEmpty();
    }
}
package pe.test.exchange.infrastructure.external;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.test.exchange.domain.exception.BusinessException;
import pe.test.exchange.domain.exception.ErrorCode;
import pe.test.exchange.infrastructure.config.ExchangeProperties;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;
import pe.test.exchange.infrastructure.external.exception.ExternalApiBusinessException;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ExchangeRateGateway - Tests Unitarios")
class ExchangeRateGatewayTest {

    @Mock
    private ExchangeRateApiClient client;

    @Mock
    private ExchangeProperties properties;

    @Mock
    private ExchangeProperties.Api api;

    @InjectMocks
    private ExchangeRateGateway gateway;

    private ExchangeRateApiResponse successResponse;

    @BeforeEach
    void setUp() {
        successResponse = new ExchangeRateApiResponse(
                "success",
                "USD",
                Map.of(
                        "PEN", new BigDecimal("3.75"),
                        "EUR", new BigDecimal("0.92")
                )
        );
    }

    @Test
    @DisplayName("Debe retornar el tipo de cambio cuando la consulta es exitosa")
    void debeRetornarTipoDeCambioCuandoConsultaEsExitosa() {
        when(client.getLatestRates("test-api-key", "USD"))
                .thenReturn(successResponse);

        when(properties.getApi()).thenReturn(api);
        when(api.getKey()).thenReturn("test-api-key");

        BigDecimal result = gateway.getExchangeRate("USD", "PEN");

        assertThat(result).isEqualByComparingTo("3.75");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando la moneda destino no es soportada")
    void debeLanzarExcepcionCuandoMonedaDestinoNoEsSoportada() {
        when(client.getLatestRates("test-api-key", "USD"))
                .thenReturn(successResponse);

        when(properties.getApi()).thenReturn(api);
        when(api.getKey()).thenReturn("test-api-key");

        assertThatThrownBy(() -> gateway.getExchangeRate("USD", "XYZ"))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    BusinessException be = (BusinessException) ex;
                    assertThat(be.getErrorCode()).isEqualTo(ErrorCode.BUSINESS_RULE_VIOLATION);
                    assertThat(be.getMessage()).isEqualTo("No es posible realizar la operación solicitada.");
                });
    }

    @Test
    @DisplayName("Debe lanzar BusinessException con servicio externo no disponible en fallback")
    void debeLanzarBusinessExceptionConExternalServiceUnavailableEnFallback() {
        Exception causa = new RuntimeException("Connection timeout");

        assertThatThrownBy(() -> gateway.fallback("USD", "PEN", causa))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    BusinessException be = (BusinessException) ex;
                    assertThat(be.getErrorCode()).isEqualTo(ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE);
                    assertThat(be.getMessage()).isEqualTo("Servicio de tipo de cambio no disponible temporalmente.");
                });
    }

    @Test
    @DisplayName("Debe propagar BusinessException cuando el servicio externo falla")
    void debePropagarBusinessExceptionCuandoServicioExternoFalla() {
        when(client.getLatestRates("test-api-key", "USD"))
                .thenThrow(new BusinessException(
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        "No es posible realizar la operación solicitada."
                ));

        when(properties.getApi()).thenReturn(api);
        when(api.getKey()).thenReturn("test-api-key");

        assertThatThrownBy(() -> gateway.getExchangeRate("USD", "PEN"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("No es posible realizar la operación solicitada.");
    }

    @Test
    @DisplayName("Debe lanzar la excepción de negocio original cuando la excepción recibida en fallback es ExternalApiBusinessException")
    void debeLanzarExcepcionOriginalCuandoEsExternalApiBusinessException() {
        BusinessException negocioOriginal = new BusinessException(ErrorCode.INVALID_REQUEST, "Mapeo directo");
        ExternalApiBusinessException causa = new ExternalApiBusinessException(negocioOriginal);

        assertThatThrownBy(() -> gateway.fallback("USD", "PEN", causa))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    BusinessException be = (BusinessException) ex;
                    assertThat(be.getErrorCode()).isEqualTo(ErrorCode.INVALID_REQUEST);
                    assertThat(be.getMessage()).isEqualTo("Mapeo directo");
                });
    }

    @Test
    @DisplayName("Debe desempaquetar y lanzar la excepción de negocio original cuando cause en fallback es ExternalApiBusinessException")
    void debeLanzarExcepcionOriginalCuandoCauseEsExternalApiBusinessException() {
        BusinessException negocioOriginal = new BusinessException(ErrorCode.INVALID_CONFIGURATION, "Error de llave");
        ExternalApiBusinessException exExterna = new ExternalApiBusinessException(negocioOriginal);
        Exception wrapperException = new RuntimeException("Error intermedio de Feign", exExterna);

        assertThatThrownBy(() -> gateway.fallback("USD", "PEN", wrapperException))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    BusinessException be = (BusinessException) ex;
                    assertThat(be.getErrorCode()).isEqualTo(ErrorCode.INVALID_CONFIGURATION);
                    assertThat(be.getMessage()).isEqualTo("Error de llave");
                });
    }

    @Test
    @DisplayName("Debe lanzar la excepción de negocio original cuando cause en fallback es BusinessException")
    void debeLanzarExcepcionOriginalCuandoCauseEnFallbackEsBusinessException() {
        BusinessException negocioOriginal = new BusinessException(ErrorCode.EXTERNAL_SERVICE_LIMIT_EXCEEDED, "Límite superado");
        Exception wrapperException = new RuntimeException("Error genérico de cliente", negocioOriginal);

        assertThatThrownBy(() -> gateway.fallback("USD", "PEN", wrapperException))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> {
                    BusinessException be = (BusinessException) ex;
                    assertThat(be.getErrorCode()).isEqualTo(ErrorCode.EXTERNAL_SERVICE_LIMIT_EXCEEDED);
                    assertThat(be.getMessage()).isEqualTo("Límite superado");
                });
    }
}
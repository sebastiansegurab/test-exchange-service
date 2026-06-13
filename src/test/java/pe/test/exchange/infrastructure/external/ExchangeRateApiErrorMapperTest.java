package pe.test.exchange.infrastructure.external;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pe.test.exchange.domain.exception.BusinessException;
import pe.test.exchange.domain.exception.ErrorCode;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ExchangeRateApiErrorMapper - Tests Unitarios")
class ExchangeRateApiErrorMapperTest {

    private final ExchangeRateApiErrorMapper mapper = new ExchangeRateApiErrorMapper();

    @Test
    @DisplayName("'unsupported-code' debe mapear a BUSINESS_RULE_VIOLATION")
    void map_unsupportedCode_retornaBusinessRuleViolation() {
        BusinessException ex = mapper.map("unsupported-code");

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.BUSINESS_RULE_VIOLATION);
        assertThat(ex.getMessage()).isEqualTo("No es posible realizar la operación solicitada.");
    }

    @Test
    @DisplayName("'malformed-request' debe mapear a INVALID_REQUEST")
    void map_malformedRequest_retornaInvalidRequest() {
        BusinessException ex = mapper.map("malformed-request");

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_REQUEST);
    }

    @ParameterizedTest(name = "''{0}'' debe mapear a INVALID_CONFIGURATION")
    @ValueSource(strings = {"invalid-key", "inactive-account"})
    @DisplayName("Errores de configuración deben mapear a INVALID_CONFIGURATION")
    void map_erroresDeConfiguracion_retornaInvalidConfiguration(String errorType) {
        BusinessException ex = mapper.map(errorType);

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_CONFIGURATION);
    }

    @Test
    @DisplayName("'quota-reached' debe mapear a EXTERNAL_SERVICE_LIMIT_EXCEEDED")
    void map_quotaReached_retornaLimitExceeded() {
        BusinessException ex = mapper.map("quota-reached");

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.EXTERNAL_SERVICE_LIMIT_EXCEEDED);
    }

    @ParameterizedTest(name = "error desconocido ''{0}'' debe mapear a EXTERNAL_SERVICE_UNAVAILABLE")
    @ValueSource(strings = {"unknown-error", "server-error", "", "random-value"})
    @DisplayName("Error desconocido debe mapear a EXTERNAL_SERVICE_UNAVAILABLE")
    void map_errorDesconocido_retornaExternalServiceUnavailable(String errorType) {
        BusinessException ex = mapper.map(errorType);

        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE);
    }
}
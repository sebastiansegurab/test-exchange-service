package pe.test.exchange.infrastructure.external.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ExchangeRateApiErrorResponse(
        String result,
        String documentation,
        @JsonProperty("terms-of-use")
        String termsOfUse,
        @JsonProperty("error-type")
        String errorType
) {
}
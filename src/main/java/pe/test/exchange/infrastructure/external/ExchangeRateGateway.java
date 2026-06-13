package pe.test.exchange.infrastructure.external;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import pe.test.exchange.domain.exception.BusinessException;
import pe.test.exchange.domain.exception.ErrorCode;
import pe.test.exchange.domain.service.ExchangeRateProvider;
import pe.test.exchange.infrastructure.config.ExchangeProperties;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;
import pe.test.exchange.infrastructure.external.exception.ExternalApiBusinessException;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class ExchangeRateGateway implements ExchangeRateProvider {

    private final ExchangeRateApiClient client;
    private final ExchangeProperties properties;

    public ExchangeRateGateway(ExchangeRateApiClient client,
                               ExchangeProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    @Override
    @CircuitBreaker(name = "exchangeRateApi", fallbackMethod = "fallback")
    public BigDecimal getExchangeRate(String monedaOrigen, String monedaDestino) {

        ExchangeRateApiResponse response =
                client.getLatestRates(properties.getApi().getKey(), monedaOrigen);

        return Optional.ofNullable(response.conversionRates().get(monedaDestino))
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.BUSINESS_RULE_VIOLATION,
                        "No es posible realizar la operación solicitada."
                ));
    }

    public BigDecimal fallback(String monedaOrigen, String monedaDestino, Throwable ex) {
        if (ex instanceof ExternalApiBusinessException businessEx) {
            throw businessEx.getBusinessException();
        }

        if (ex.getCause() instanceof ExternalApiBusinessException businessEx) {
            throw businessEx.getBusinessException();
        }

        if (ex.getCause() instanceof BusinessException businessException) {
            throw businessException;
        }

        throw new BusinessException(
                ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE,
                "Servicio de tipo de cambio no disponible temporalmente."
        );
    }
}
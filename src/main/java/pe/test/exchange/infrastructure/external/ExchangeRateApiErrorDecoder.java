package pe.test.exchange.infrastructure.external;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;
import pe.test.exchange.infrastructure.external.exception.ExternalApiBusinessException;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiErrorResponse;
import tools.jackson.databind.ObjectMapper;

@Component
public class ExchangeRateApiErrorDecoder implements ErrorDecoder {

    private final ObjectMapper objectMapper;
    private final ExchangeRateApiErrorMapper errorMapper;

    public ExchangeRateApiErrorDecoder(ObjectMapper objectMapper, ExchangeRateApiErrorMapper errorMapper) {
        this.objectMapper = objectMapper;
        this.errorMapper = errorMapper;
    }

    @Override
    public Exception decode(String methodKey, Response response) {
        try {
            ExchangeRateApiErrorResponse error =
                    objectMapper.readValue(response.body().asInputStream(),
                            ExchangeRateApiErrorResponse.class);

            return new ExternalApiBusinessException(
                    errorMapper.map(error.errorType())
            );

        } catch (Exception ex) {
            return new RuntimeException("External service failure");
        }
    }
}
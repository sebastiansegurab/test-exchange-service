package pe.test.exchange.infrastructure.external.config;

import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.test.exchange.infrastructure.external.ExchangeRateApiErrorDecoder;
import pe.test.exchange.infrastructure.external.ExchangeRateApiErrorMapper;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class ExchangeRateFeignConfiguration {

    @Bean
    public ErrorDecoder exchangeRateErrorDecoder(ObjectMapper objectMapper,
                                                 ExchangeRateApiErrorMapper errorMapper) {
        return new ExchangeRateApiErrorDecoder(objectMapper,errorMapper);
    }

}
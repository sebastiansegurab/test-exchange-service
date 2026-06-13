package pe.test.exchange.infrastructure.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "exchange-rate")
public class ExchangeProperties {

    @NotNull
    private Api api;

    @Data
    public static class Api {
        @NotBlank
        private String key;
    }

}
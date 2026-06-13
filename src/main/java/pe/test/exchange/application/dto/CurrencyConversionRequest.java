package pe.test.exchange.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import pe.test.exchange.infrastructure.external.validation.ValidCurrency;
import java.math.BigDecimal;

public record CurrencyConversionRequest(
        @NotNull(message = "El monto es obligatorio.")
        @Positive(message = "El monto debe ser mayor que cero.")
        BigDecimal monto,

        @NotBlank(message = "La moneda de origen es obligatoria.")
        @ValidCurrency(message = "La moneda de origen no está soportada.")
        String monedaOrigen,

        @NotBlank(message = "La moneda de destino es obligatoria.")
        @ValidCurrency(message = "La moneda de destino no está soportada.")
        String monedaDestino
) {
}
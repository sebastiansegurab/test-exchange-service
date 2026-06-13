package pe.test.exchange.application.dto;

import java.math.BigDecimal;

public record CurrencyConversionResponse(
        BigDecimal monto,
        BigDecimal montoConvertido,
        String monedaOrigen,
        String monedaDestino,
        BigDecimal tipoCambio
) {
}
package pe.test.exchange.domain.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record CurrencyConversion(
        Long id,
        BigDecimal monto,
        String monedaOrigen,
        String monedaDestino,
        BigDecimal tipoCambio,
        BigDecimal montoConvertido,
        LocalDateTime fechaOperacion) {
}
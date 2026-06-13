package pe.test.exchange.application.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Map;

@Builder
public record ErrorResponse(
        String codigo,
        String mensaje,
        LocalDateTime fechaHora,
        Map<String, String> detalles
) {
}
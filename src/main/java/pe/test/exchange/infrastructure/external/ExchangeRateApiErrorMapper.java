package pe.test.exchange.infrastructure.external;

import org.springframework.stereotype.Component;
import pe.test.exchange.domain.exception.BusinessException;
import pe.test.exchange.domain.exception.ErrorCode;

@Component
public class ExchangeRateApiErrorMapper {

    public BusinessException map(String errorType) {

        return switch (errorType) {

            case "unsupported-code" ->
                    new BusinessException(
                            ErrorCode.BUSINESS_RULE_VIOLATION,
                            "No es posible realizar la operación solicitada."
                    );

            case "malformed-request" ->
                    new BusinessException(
                            ErrorCode.INVALID_REQUEST,
                            "La solicitud enviada no es válida."
                    );

            case "invalid-key", "inactive-account" ->
                new BusinessException(
                        ErrorCode.INVALID_CONFIGURATION,
                        "Error de configuración."
                );

            case "quota-reached" ->
                    new BusinessException(
                            ErrorCode.EXTERNAL_SERVICE_LIMIT_EXCEEDED,
                            "El servicio no se encuentra disponible temporalmente."
                    );

            default ->
                    new BusinessException(
                            ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE,
                            "Se produjo un error al procesar la solicitud."
                    );
        };
    }
}
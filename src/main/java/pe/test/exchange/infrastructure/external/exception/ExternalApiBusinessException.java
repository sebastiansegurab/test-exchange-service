package pe.test.exchange.infrastructure.external.exception;

import lombok.Getter;
import pe.test.exchange.domain.exception.BusinessException;

@Getter
public class ExternalApiBusinessException extends RuntimeException {
    private final BusinessException businessException;

    public ExternalApiBusinessException(BusinessException businessException) {
        this.businessException = businessException;
    }

}
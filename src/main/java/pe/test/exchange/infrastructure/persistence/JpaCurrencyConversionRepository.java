package pe.test.exchange.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.test.exchange.infrastructure.persistence.entity.CurrencyConversionEntity;

public interface JpaCurrencyConversionRepository
        extends JpaRepository<CurrencyConversionEntity, Long> {
}
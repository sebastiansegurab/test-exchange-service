package pe.test.exchange.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import pe.test.exchange.domain.model.CurrencyConversion;
import pe.test.exchange.domain.repository.CurrencyConversionRepository;
import pe.test.exchange.infrastructure.persistence.entity.CurrencyConversionEntity;

@Repository
public class CurrencyConversionRepositoryAdapter
        implements CurrencyConversionRepository {

    private final JpaCurrencyConversionRepository jpaRepository;

    public CurrencyConversionRepositoryAdapter(JpaCurrencyConversionRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public CurrencyConversion save(CurrencyConversion conversion) {

        CurrencyConversionEntity entity =
                CurrencyConversionEntity.builder()
                        .monto(conversion.monto())
                        .monedaOrigen(conversion.monedaOrigen())
                        .monedaDestino(conversion.monedaDestino())
                        .tipoCambio(conversion.tipoCambio())
                        .montoConvertido(conversion.montoConvertido())
                        .fechaOperacion(conversion.fechaOperacion())
                        .build();

        CurrencyConversionEntity saved = jpaRepository.save(entity);

        return CurrencyConversion.builder()
                .id(saved.getId())
                .monto(saved.getMonto())
                .monedaOrigen(saved.getMonedaOrigen())
                .monedaDestino(saved.getMonedaDestino())
                .tipoCambio(saved.getTipoCambio())
                .montoConvertido(saved.getMontoConvertido())
                .fechaOperacion(saved.getFechaOperacion())
                .build();
    }
}
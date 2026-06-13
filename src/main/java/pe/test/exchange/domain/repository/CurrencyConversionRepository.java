package pe.test.exchange.domain.repository;

import pe.test.exchange.domain.model.CurrencyConversion;

public interface CurrencyConversionRepository {

    CurrencyConversion save(CurrencyConversion conversion);

}
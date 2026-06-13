package pe.test.exchange.application.service;

import pe.test.exchange.application.dto.CurrencyConversionRequest;
import pe.test.exchange.application.dto.CurrencyConversionResponse;

public interface CurrencyConversionService {

    CurrencyConversionResponse convert(CurrencyConversionRequest request);

}
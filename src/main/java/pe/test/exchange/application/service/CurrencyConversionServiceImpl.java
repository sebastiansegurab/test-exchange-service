package pe.test.exchange.application.service;

import org.springframework.stereotype.Service;
import pe.test.exchange.application.dto.CurrencyConversionRequest;
import pe.test.exchange.application.dto.CurrencyConversionResponse;
import pe.test.exchange.domain.model.CurrencyConversion;
import pe.test.exchange.domain.repository.CurrencyConversionRepository;
import pe.test.exchange.domain.service.ExchangeRateProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class CurrencyConversionServiceImpl
        implements CurrencyConversionService {

    private final CurrencyConversionRepository repository;
    private final ExchangeRateProvider exchangeRateProvider;

    public CurrencyConversionServiceImpl(
            CurrencyConversionRepository repository,
            ExchangeRateProvider exchangeRateProvider) {

        this.repository = repository;
        this.exchangeRateProvider = exchangeRateProvider;
    }

    @Override
    public CurrencyConversionResponse convert(
            CurrencyConversionRequest request) {

        BigDecimal exchangeRate = exchangeRateProvider.getExchangeRate(request.monedaOrigen(),
                request.monedaDestino());

        BigDecimal convertedAmount = request.monto().multiply(exchangeRate);

        CurrencyConversion conversion = CurrencyConversion.builder()
                .monto(request.monto())
                .monedaOrigen(request.monedaOrigen())
                .monedaDestino(request.monedaDestino())
                .tipoCambio(exchangeRate)
                .montoConvertido(convertedAmount)
                .fechaOperacion(LocalDateTime.now())
                .build();

        CurrencyConversion saved = repository.save(conversion);

        return new CurrencyConversionResponse(
                saved.monto(),
                saved.montoConvertido(),
                saved.monedaOrigen(),
                saved.monedaDestino(),
                saved.tipoCambio()
        );
    }
}
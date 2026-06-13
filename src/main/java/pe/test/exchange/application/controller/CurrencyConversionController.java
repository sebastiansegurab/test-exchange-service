package pe.test.exchange.application.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.test.exchange.application.dto.CurrencyConversionRequest;
import pe.test.exchange.application.dto.CurrencyConversionResponse;
import pe.test.exchange.application.service.CurrencyConversionService;

@RestController
@RequestMapping("/api/v1/exchange")
public class CurrencyConversionController {

    private final CurrencyConversionService currencyConversionService;

    public CurrencyConversionController(CurrencyConversionService currencyConversionService) {
        this.currencyConversionService = currencyConversionService;
    }

    @PostMapping
    public ResponseEntity<CurrencyConversionResponse> convert(
            @Valid @RequestBody CurrencyConversionRequest request) {
        return ResponseEntity.ok(currencyConversionService.convert(request));
    }
}
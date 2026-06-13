package pe.test.exchange.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.test.exchange.application.dto.CurrencyConversionRequest;
import pe.test.exchange.application.dto.CurrencyConversionResponse;
import pe.test.exchange.domain.exception.BusinessException;
import pe.test.exchange.domain.exception.ErrorCode;
import pe.test.exchange.domain.model.CurrencyConversion;
import pe.test.exchange.domain.repository.CurrencyConversionRepository;
import pe.test.exchange.domain.service.ExchangeRateProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CurrencyConversionServiceImpl - Tests Unitarios")
class CurrencyConversionServiceImplTest {

    @Mock
    private CurrencyConversionRepository repository;

    @Mock
    private ExchangeRateProvider exchangeRateProvider;

    @InjectMocks
    private CurrencyConversionServiceImpl service;

    private CurrencyConversionRequest request;
    private CurrencyConversion savedConversion;

    @BeforeEach
    void setUp() {

        request = new CurrencyConversionRequest(
                new BigDecimal("100.00"),
                "USD",
                "PEN"
        );

        savedConversion = CurrencyConversion.builder()
                .id(1L)
                .monto(new BigDecimal("100.00"))
                .monedaOrigen("USD")
                .monedaDestino("PEN")
                .tipoCambio(new BigDecimal("3.75"))
                .montoConvertido(new BigDecimal("375.00"))
                .fechaOperacion(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Debe retornar respuesta correcta cuando la conversión es exitosa")
    void debeRetonarExitoCuandoLaConversionEsSatisfactoria() {

        when(exchangeRateProvider.getExchangeRate("USD", "PEN"))
                .thenReturn(new BigDecimal("3.75"));

        when(repository.save(any(CurrencyConversion.class)))
                .thenReturn(savedConversion);

        CurrencyConversionResponse response = service.convert(request);

        assertThat(response).isNotNull();
        assertThat(response.monto())
                .isEqualByComparingTo("100.00");
        assertThat(response.monedaOrigen())
                .isEqualTo("USD");
        assertThat(response.monedaDestino())
                .isEqualTo("PEN");
        assertThat(response.tipoCambio())
                .isEqualByComparingTo("3.75");
        assertThat(response.montoConvertido())
                .isEqualByComparingTo("375.00");

        verify(exchangeRateProvider).getExchangeRate("USD", "PEN");

        verify(repository).save(any(CurrencyConversion.class));
    }

    @Test
    @DisplayName("Debe calcular el monto convertido correctamente")
    void debeCalcularMontoConvertidoCorrectamente() {

        CurrencyConversionRequest requestConMonto =
                new CurrencyConversionRequest(
                        new BigDecimal("200.00"),
                        "USD",
                        "PEN"
                );

        CurrencyConversion conversionGuardada =
                CurrencyConversion.builder()
                        .id(2L)
                        .monto(new BigDecimal("200.00"))
                        .monedaOrigen("USD")
                        .monedaDestino("PEN")
                        .tipoCambio(new BigDecimal("3.75"))
                        .montoConvertido(new BigDecimal("750.00"))
                        .fechaOperacion(LocalDateTime.now())
                        .build();

        when(exchangeRateProvider.getExchangeRate("USD", "PEN"))
                .thenReturn(new BigDecimal("3.75"));

        when(repository.save(any(CurrencyConversion.class)))
                .thenReturn(conversionGuardada);

        CurrencyConversionResponse response = service.convert(requestConMonto);

        assertThat(response.montoConvertido())
                .isEqualByComparingTo("750.00");
    }

    @Test
    @DisplayName("Debe propagar excepción cuando el servicio externo falla")
    void debePropagarExcepcionCuandoServicioExternoFalla() {

        BusinessException exception =
                new BusinessException(
                        ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE,
                        "El servicio de tipo de cambio no se encuentra disponible."
                );

        when(exchangeRateProvider.getExchangeRate("USD", "PEN"))
                .thenThrow(exception);

        assertThatThrownBy(() -> service.convert(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage(
                        "El servicio de tipo de cambio no se encuentra disponible."
                );

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Debe propagar excepción cuando la moneda no es soportada")
    void debePropagarExcepcionCuandoMonedaNoEstaSoportada() {

        when(exchangeRateProvider.getExchangeRate("USD", "XYZ"))
                .thenThrow(
                        new BusinessException(
                                ErrorCode.BUSINESS_RULE_VIOLATION,
                                "No es posible realizar la operación solicitada."
                        )
                );

        CurrencyConversionRequest requestMonedaInvalida =
                new CurrencyConversionRequest(
                        new BigDecimal("100.00"),
                        "USD",
                        "XYZ"
                );

        assertThatThrownBy(() -> service.convert(requestMonedaInvalida))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Debe persistir la conversión con los datos correctos")
    void debePersistirConversion() {

        when(exchangeRateProvider.getExchangeRate("USD", "PEN"))
                .thenReturn(new BigDecimal("3.75"));

        when(repository.save(any(CurrencyConversion.class)))
                .thenReturn(savedConversion);

        service.convert(request);

        verify(repository).save(argThat(conversion ->
                conversion.monto()
                        .compareTo(new BigDecimal("100.00")) == 0
                        && "USD".equals(conversion.monedaOrigen())
                        && "PEN".equals(conversion.monedaDestino())
                        && conversion.tipoCambio().compareTo(new BigDecimal("3.75")) == 0
                        && conversion.fechaOperacion() != null
        ));
    }

}
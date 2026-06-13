package pe.test.exchange.infrastructure.persistense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.test.exchange.domain.model.CurrencyConversion;
import pe.test.exchange.infrastructure.persistence.CurrencyConversionRepositoryAdapter;
import pe.test.exchange.infrastructure.persistence.JpaCurrencyConversionRepository;
import pe.test.exchange.infrastructure.persistence.entity.CurrencyConversionEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CurrencyConversionRepositoryAdapter - Tests Unitarios")
class CurrencyConversionRepositoryAdapterTest {

    @Mock
    private JpaCurrencyConversionRepository jpaRepository;

    @InjectMocks
    private CurrencyConversionRepositoryAdapter adapter;

    @Test
    @DisplayName("Debe mapear a entidad, persistir y retornar el dominio con ID generado")
    void debeMapearAEntidadPersistirYRetornarDominioConId() {
        LocalDateTime ahora = LocalDateTime.now();

        CurrencyConversion domainInput = CurrencyConversion.builder()
                .monto(new BigDecimal("100.00"))
                .monedaOrigen("USD")
                .monedaDestino("PEN")
                .tipoCambio(new BigDecimal("3.75"))
                .montoConvertido(new BigDecimal("375.00"))
                .fechaOperacion(ahora)
                .build();

        CurrencyConversionEntity savedEntity = CurrencyConversionEntity.builder()
                .id(42L)
                .monto(new BigDecimal("100.00"))
                .monedaOrigen("USD")
                .monedaDestino("PEN")
                .tipoCambio(new BigDecimal("3.75"))
                .montoConvertido(new BigDecimal("375.00"))
                .fechaOperacion(ahora)
                .build();

        when(jpaRepository.save(any(CurrencyConversionEntity.class))).thenReturn(savedEntity);

        CurrencyConversion result = adapter.save(domainInput);

        assertThat(result.id()).isEqualTo(42L);
        assertThat(result.monto()).isEqualByComparingTo("100.00");
        assertThat(result.monedaOrigen()).isEqualTo("USD");
        assertThat(result.monedaDestino()).isEqualTo("PEN");
        assertThat(result.tipoCambio()).isEqualByComparingTo("3.75");
        assertThat(result.montoConvertido()).isEqualByComparingTo("375.00");
        assertThat(result.fechaOperacion()).isEqualTo(ahora);
    }

    @Test
    @DisplayName("Debe mapear correctamente todos los campos del dominio al persistir la entidad")
    void debeMapearCorrectamenteTodosLosCamposAlPersistirEntidad() {
        LocalDateTime ahora = LocalDateTime.now();

        CurrencyConversion domainInput = CurrencyConversion.builder()
                .monto(new BigDecimal("500.50"))
                .monedaOrigen("EUR")
                .monedaDestino("PEN")
                .tipoCambio(new BigDecimal("4.12"))
                .montoConvertido(new BigDecimal("2062.06"))
                .fechaOperacion(ahora)
                .build();

        CurrencyConversionEntity returnedEntity = CurrencyConversionEntity.builder()
                .id(1L)
                .monto(new BigDecimal("500.50"))
                .monedaOrigen("EUR")
                .monedaDestino("PEN")
                .tipoCambio(new BigDecimal("4.12"))
                .montoConvertido(new BigDecimal("2062.06"))
                .fechaOperacion(ahora)
                .build();

        when(jpaRepository.save(any(CurrencyConversionEntity.class))).thenReturn(returnedEntity);

        adapter.save(domainInput);

        verify(jpaRepository).save(argThat(entity ->
                entity.getMonto().compareTo(new BigDecimal("500.50")) == 0
                        && "EUR".equals(entity.getMonedaOrigen())
                        && "PEN".equals(entity.getMonedaDestino())
                        && entity.getTipoCambio().compareTo(new BigDecimal("4.12")) == 0
                        && entity.getId() == null
        ));
    }

    private <T> T argThat(org.mockito.ArgumentMatcher<T> matcher) {
        return org.mockito.Mockito.argThat(matcher);
    }

}
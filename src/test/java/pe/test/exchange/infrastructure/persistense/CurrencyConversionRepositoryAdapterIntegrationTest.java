package pe.test.exchange.infrastructure.persistense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import pe.test.exchange.domain.model.CurrencyConversion;
import pe.test.exchange.infrastructure.persistence.CurrencyConversionRepositoryAdapter;
import pe.test.exchange.infrastructure.persistence.JpaCurrencyConversionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(CurrencyConversionRepositoryAdapter.class)
@DisplayName("CurrencyConversionRepositoryAdapter - Tests de Integración JPA")
class CurrencyConversionRepositoryAdapterIntegrationTest {

    @Autowired
    private CurrencyConversionRepositoryAdapter adapter;

    @Autowired
    private JpaCurrencyConversionRepository jpaRepository;

    @Test
    @DisplayName("Debe persistir la conversión y retornar el dominio con un ID generado")
    void debePersistirConversionYRetornarDominioConIdGenerado() {
        LocalDateTime ahora = LocalDateTime.now();

        CurrencyConversion conversion = CurrencyConversion.builder()
                .monto(new BigDecimal("100.00"))
                .monedaOrigen("USD")
                .monedaDestino("PEN")
                .tipoCambio(new BigDecimal("3.75"))
                .montoConvertido(new BigDecimal("375.00"))
                .fechaOperacion(ahora)
                .build();

        CurrencyConversion result = adapter.save(conversion);

        assertThat(result.id()).isNotNull();
        assertThat(result.id()).isPositive();
        assertThat(result.monto()).isEqualByComparingTo("100.00");
        assertThat(result.monedaOrigen()).isEqualTo("USD");
        assertThat(result.monedaDestino()).isEqualTo("PEN");
        assertThat(result.tipoCambio()).isEqualByComparingTo("3.75");
        assertThat(result.montoConvertido()).isEqualByComparingTo("375.00");
    }

    @Test
    @DisplayName("Debe guardar efectivamente en la base de datos")
    void debeGuardarEfectivamenteEnBaseDeDatos() {
        CurrencyConversion conversion = CurrencyConversion.builder()
                .monto(new BigDecimal("200.00"))
                .monedaOrigen("EUR")
                .monedaDestino("PEN")
                .tipoCambio(new BigDecimal("4.12"))
                .montoConvertido(new BigDecimal("824.00"))
                .fechaOperacion(LocalDateTime.now())
                .build();

        CurrencyConversion saved = adapter.save(conversion);

        assertThat(jpaRepository.findById(saved.id())).isPresent();
        jpaRepository.findById(saved.id()).ifPresent(entity -> {
            assertThat(entity.getMonedaOrigen()).isEqualTo("EUR");
            assertThat(entity.getMonto()).isEqualByComparingTo("200.00");
        });
    }

    @Test
    @DisplayName("Debe asignar identificadores distintos al guardar múltiples conversiones")
    void debeAsignarIdsDistintosAlGuardarMultiplesConversiones() {
        CurrencyConversion conversion1 = CurrencyConversion.builder()
                .monto(new BigDecimal("100.00"))
                .monedaOrigen("USD").monedaDestino("PEN")
                .tipoCambio(new BigDecimal("3.75"))
                .montoConvertido(new BigDecimal("375.00"))
                .fechaOperacion(LocalDateTime.now()).build();

        CurrencyConversion conversion2 = CurrencyConversion.builder()
                .monto(new BigDecimal("50.00"))
                .monedaOrigen("EUR").monedaDestino("PEN")
                .tipoCambio(new BigDecimal("4.12"))
                .montoConvertido(new BigDecimal("206.00"))
                .fechaOperacion(LocalDateTime.now()).build();

        CurrencyConversion saved1 = adapter.save(conversion1);
        CurrencyConversion saved2 = adapter.save(conversion2);

        assertThat(saved1.id()).isNotEqualTo(saved2.id());
        assertThat(jpaRepository.count()).isEqualTo(2);
    }
}
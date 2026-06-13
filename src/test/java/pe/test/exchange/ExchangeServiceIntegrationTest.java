package pe.test.exchange;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.test.exchange.application.dto.CurrencyConversionRequest;
import pe.test.exchange.domain.exception.BusinessException;
import pe.test.exchange.domain.exception.ErrorCode;
import pe.test.exchange.infrastructure.external.ExchangeRateApiClient;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;
import pe.test.exchange.infrastructure.persistence.JpaCurrencyConversionRepository;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("ExchangeService - Tests de Integración")
class ExchangeServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JpaCurrencyConversionRepository jpaRepository;

    @MockitoBean
    private ExchangeRateApiClient exchangeRateApiClient;

    @Test
    @DisplayName("Debe guardar en base de datos y retornar 200 cuando la conversión es exitosa")
    void debeGuardarEnBaseDeDatosYRetornarStatus200CuandoConversionEsExitosa() throws Exception {
        ExchangeRateApiResponse apiResponse = new ExchangeRateApiResponse(
                "success",
                "USD",
                Map.of("PEN", new BigDecimal("3.75"), "EUR", new BigDecimal("0.92"))
        );

        when(exchangeRateApiClient.getLatestRates(anyString(), eq("USD")))
                .thenReturn(apiResponse);

        CurrencyConversionRequest request = new CurrencyConversionRequest(
                new BigDecimal("100.00"), "USD", "PEN"
        );

        long countAntes = jpaRepository.count();

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monto").value(100.00))
                .andExpect(jsonPath("$.montoConvertido").value(375.00))
                .andExpect(jsonPath("$.monedaOrigen").value("USD"))
                .andExpect(jsonPath("$.monedaDestino").value("PEN"))
                .andExpect(jsonPath("$.tipoCambio").value(3.75));

        assertThat(jpaRepository.count()).isEqualTo(countAntes + 1);
    }

    @Test
    @DisplayName("Debe retornar 400 y no persistir información cuando la solicitud es inválida")
    void debeRetornarStatus400YNoGuardarEnBaseDeDatosCuandoSolicitudEsInvalida() throws Exception {
        long countAntes = jpaRepository.count();

        String bodyInvalido = """
                {
                    "monto": -50.00,
                    "monedaOrigen": "USD",
                    "monedaDestino": "PEN"
                }
                """;

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest());

        assertThat(jpaRepository.count()).isEqualTo(countAntes);
    }

    @Test
    @DisplayName("Debe retornar 503 y no persistir información cuando el servicio externo falla")
    void debeRetornarStatus503YNoPersistirCuandoServicioExternoFalla() throws Exception {
        when(exchangeRateApiClient.getLatestRates(anyString(), eq("USD")))
                .thenThrow(new BusinessException(
                        ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE,
                        "El servicio de tipo de cambio no se encuentra disponible."
                ));

        long countAntes = jpaRepository.count();

        CurrencyConversionRequest request = new CurrencyConversionRequest(
                new BigDecimal("100.00"), "USD", "PEN"
        );

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("EXTERNAL_SERVICE_UNAVAILABLE"));

        assertThat(jpaRepository.count()).isEqualTo(countAntes);
    }

    @Test
    @DisplayName("Debe acumular los registros en la base de datos cuando se realizan múltiples conversiones")
    void debeAcumularRegistrosEnBaseDeDatosCuandoSeRealizanMultiplesConversiones() throws Exception {
        ExchangeRateApiResponse apiResponse = new ExchangeRateApiResponse(
                "success", "USD", Map.of("PEN", new BigDecimal("3.75"))
        );
        when(exchangeRateApiClient.getLatestRates(anyString(), eq("USD")))
                .thenReturn(apiResponse);

        long countAntes = jpaRepository.count();
        CurrencyConversionRequest request = new CurrencyConversionRequest(
                new BigDecimal("50.00"), "USD", "PEN"
        );

        mockMvc.perform(post("/api/v1/exchange")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/exchange")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        assertThat(jpaRepository.count()).isEqualTo(countAntes + 2);
    }

}
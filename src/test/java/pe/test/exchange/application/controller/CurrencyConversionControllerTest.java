package pe.test.exchange.application.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.test.exchange.JacksonConfig;
import pe.test.exchange.application.dto.CurrencyConversionRequest;
import pe.test.exchange.application.dto.CurrencyConversionResponse;
import pe.test.exchange.application.service.CurrencyConversionServiceImpl;
import pe.test.exchange.domain.exception.BusinessException;
import pe.test.exchange.domain.exception.ErrorCode;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CurrencyConversionController.class)
@Import(JacksonConfig.class)
@DisplayName("CurrencyConversionController - Tests de Integración Web")
class CurrencyConversionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CurrencyConversionServiceImpl currencyConversionService;

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 200 y la respuesta de conversión exitosa")
    void debeRetornarStatus200CuandoConversionEsExitosa() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest(
                new BigDecimal("100.00"), "USD", "PEN"
        );
        CurrencyConversionResponse response = new CurrencyConversionResponse(
                new BigDecimal("100.00"),
                new BigDecimal("375.00"),
                "USD",
                "PEN",
                new BigDecimal("3.75")
        );

        when(currencyConversionService.convert(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monto").value(100.00))
                .andExpect(jsonPath("$.montoConvertido").value(375.00))
                .andExpect(jsonPath("$.monedaOrigen").value("USD"))
                .andExpect(jsonPath("$.monedaDestino").value("PEN"))
                .andExpect(jsonPath("$.tipoCambio").value(3.75));
    }

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 400 cuando el monto es nulo")
    void debeRetornarStatus400CuandoMontoEsNulo() throws Exception {
        String body = """
                {
                    "monedaOrigen": "USD",
                    "monedaDestino": "PEN"
                }
                """;

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.detalles.monto").exists());
    }

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 400 cuando el monto es negativo")
    void debeRetornarStatus400CuandoMontoEsNegativo() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest(
                new BigDecimal("-50.00"), "USD", "PEN"
        );

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("INVALID_REQUEST"));
    }

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 400 cuando monedaOrigen está en blanco")
    void debeRetornarStatus400CuandoMonedaOrigenEstaVacio() throws Exception {
        String body = """
                {
                    "monto": 100.00,
                    "monedaOrigen": "",
                    "monedaDestino": "PEN"
                }
                """;

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.monedaOrigen").exists());
    }

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 400 cuando monedaDestino está en blanco")
    void debeRetornarStatus400CuandoMonedaDestinoEstaVacio() throws Exception {
        String body = """
                {
                    "monto": 100.00,
                    "monedaOrigen": "USD",
                    "monedaDestino": ""
                }
                """;

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.monedaDestino").exists());
    }

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 400 cuando el body es JSON malformado")
    void debeRetornarStatus400CuandoJsonEstaMalformado() throws Exception {
        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("INVALID_REQUEST"));
    }

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 503 cuando el servicio externo no está disponible")
    void debeRetonarStatus503CuandoElServicioExternoNoEstaDisponible() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest(
                new BigDecimal("100.00"), "USD", "PEN"
        );

        when(currencyConversionService.convert(any()))
                .thenThrow(new BusinessException(
                        ErrorCode.EXTERNAL_SERVICE_UNAVAILABLE,
                        "El servicio de tipo de cambio no se encuentra disponible."
                ));

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("EXTERNAL_SERVICE_UNAVAILABLE"));
    }

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 400 cuando la moneda no está soportada")
    void debeRetonarStatus400CuandoMonedaNoEstaSoportada() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest(
                new BigDecimal("100.00"), "USD", "XYZ"
        );

        when(currencyConversionService.convert(any()))
                .thenThrow(new BusinessException(
                        ErrorCode.INVALID_REQUEST,
                        "La solicitud enviada no es válida."
                ));

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("INVALID_REQUEST"));
    }

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 429 cuando se excede la cuota del API")
    void debeRetonarStatus429CuandoExcedeCuotaDeApi() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest(
                new BigDecimal("100.00"), "USD", "PEN"
        );

        when(currencyConversionService.convert(any()))
                .thenThrow(new BusinessException(
                        ErrorCode.EXTERNAL_SERVICE_LIMIT_EXCEEDED,
                        "El servicio no se encuentra disponible temporalmente."
                ));

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.codigo").value("EXTERNAL_SERVICE_LIMIT_EXCEEDED"));
    }

    @Test
    @DisplayName("POST /api/v1/exchange: debe retornar 500 ante una excepción no controlada")
    void debeRetonarStatus500CuandoLaExcepcionNoEstaControlada() throws Exception {
        CurrencyConversionRequest request = new CurrencyConversionRequest(
                new BigDecimal("100.00"), "USD", "PEN"
        );

        when(currencyConversionService.convert(any()))
                .thenThrow(new RuntimeException("Error inesperado"));

        mockMvc.perform(post("/api/v1/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("INTERNAL_SERVER_ERROR"));
    }

}
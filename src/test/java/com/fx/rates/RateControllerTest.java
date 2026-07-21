package com.fx.rates;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-slice tests for GET /api/rates (@WebMvcTest, repository mocked — no DB, runs in CI).
 * Happy path pins the EUR/USD checkpoint (AC3); the second test covers the empty-DB case (AC5).
 */
@WebMvcTest(RateController.class)
class RateControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    RateRepository repo;

        @MockBean
        ConversionService conversionService;

    @Test
    void returnsLatestRatesAsJson() throws Exception {
        when(repo.findLatest()).thenReturn(List.of(
                new Rate("EUR", "USD", new BigDecimal("1.0818"), LocalDate.of(2026, 1, 12))));

        mvc.perform(get("/api/rates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].base").value("EUR"))
                .andExpect(jsonPath("$[0].quote").value("USD"))
                .andExpect(jsonPath("$[0].rate").value(1.0818))
                .andExpect(jsonPath("$[0].rateDate").value("2026-01-12"));
    }

    @Test
    void emptyDatabaseReturnsEmptyArrayNot500() throws Exception {
        when(repo.findLatest()).thenReturn(List.of());

        mvc.perform(get("/api/rates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void returnsSinglePairLookup() throws Exception {
        when(repo.findLatestByPair("EUR", "USD")).thenReturn(Optional.of(
                new Rate("EUR", "USD", new BigDecimal("1.0818"), LocalDate.of(2026, 1, 12))));

        mvc.perform(get("/api/rates/EUR/USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value("EUR"))
                .andExpect(jsonPath("$.quote").value("USD"))
                .andExpect(jsonPath("$.rate").value(1.0818))
                .andExpect(jsonPath("$.rateDate").value("2026-01-12"));
    }

    @Test
    void unknownPairReturns404WithJsonError() throws Exception {
        when(repo.findLatestByPair("EUR", "XXX")).thenReturn(Optional.empty());

        mvc.perform(get("/api/rates/EUR/XXX"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("unknown pair: EUR/XXX"));
    }

    @Test
    void convertsAmountWithFeeAndTotal() throws Exception {
        when(conversionService.convert("EUR", "USD", new BigDecimal("100"))).thenReturn(
                new ConversionResult(
                        new BigDecimal("100.00"),
                        new BigDecimal("1.0818"),
                        new BigDecimal("108.18"),
                        new BigDecimal("1.00"),
                        new BigDecimal("107.18")));

        mvc.perform(get("/api/convert?base=EUR&quote=USD&amount=100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.rate").value(1.0818))
                .andExpect(jsonPath("$.converted").value(108.18))
                .andExpect(jsonPath("$.fee").value(1.00))
                .andExpect(jsonPath("$.total").value(107.18));
    }

    @Test
    void rejectsNonPositiveConversionAmount() throws Exception {
        when(conversionService.convert("EUR", "USD", BigDecimal.ZERO))
                .thenThrow(new IllegalArgumentException("amount must be greater than 0"));

        mvc.perform(get("/api/convert?base=EUR&quote=USD&amount=0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("amount must be greater than 0"));
    }

        @Test
        void missingAmountReturnsCleanJsonError() throws Exception {
                mvc.perform(get("/api/convert?base=EUR&quote=USD"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("amount is required"))
                                .andExpect(jsonPath("$.trace").doesNotExist());
        }

        @Test
        void nonNumericAmountReturnsCleanJsonError() throws Exception {
                mvc.perform(get("/api/convert?base=EUR&quote=USD&amount=abc"))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("amount must be numeric"))
                                .andExpect(jsonPath("$.trace").doesNotExist());
        }
}

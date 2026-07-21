package com.fx.transfers;

import com.fx.rates.ConversionResult;
import com.fx.rates.ConversionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    TransferRepository repo;

    @MockBean
    ConversionService conversionService;

    @Test
    void recordingAConversionPersistsTransferRow() throws Exception {
        when(conversionService.convert("EUR", "USD", new BigDecimal("100")))
                .thenReturn(new ConversionResult(
                        new BigDecimal("100.00"),
                        new BigDecimal("1.0818"),
                        new BigDecimal("108.18"),
                        new BigDecimal("1.00"),
                        new BigDecimal("107.18")));

        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"base":"EUR","quote":"USD","amount":100}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.converted").value(108.18));

        verify(repo).recordConversion("EUR", "USD", new BigDecimal("100.00"));
    }

    @Test
    void listTransfersReturnsNewestFirst() throws Exception {
        when(repo.findAllNewestFirst()).thenReturn(List.of(
                new Transfer(4, 7, new BigDecimal("200.00"), "USD", LocalDateTime.of(2026, 1, 12, 16, 0), "COMPLETED"),
                new Transfer(1, 3, new BigDecimal("100.00"), "EUR", LocalDateTime.of(2026, 1, 12, 15, 0), "COMPLETED")));

        mvc.perform(get("/api/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount").value(200.00))
                .andExpect(jsonPath("$[0].executedAt").value("2026-01-12T16:00:00"))
                .andExpect(jsonPath("$[1].amount").value(100.00))
                .andExpect(jsonPath("$[1].executedAt").value("2026-01-12T15:00:00"));
    }
}

package com.fx.rates;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConversionServiceTest {

    private final RateRepository repo = mock(RateRepository.class);
    private final ConversionService service = new ConversionService(repo);

    @Test
    void convertsUsingTheLatestRateCheckpoint() {
        when(repo.findLatestByPair("EUR", "USD")).thenReturn(Optional.of(
                new Rate("EUR", "USD", new BigDecimal("1.0818"), LocalDate.of(2026, 1, 12))));

        ConversionResult result = service.convert("EUR", "USD", new BigDecimal("100"));

        assertThat(result.amount()).isEqualByComparingTo("100.00");
        assertThat(result.rate()).isEqualByComparingTo("1.0818");
        assertThat(result.converted()).isEqualByComparingTo("108.18");
        assertThat(result.fee()).isEqualByComparingTo("1.00");
        assertThat(result.total()).isEqualByComparingTo("107.18");
    }

    @Test
    void feeUsesMinimumFloorForSmallRetailAmount() {
        assertThat(service.calculateFee(new BigDecimal("100")))
                .isEqualByComparingTo("1.00");
    }

    @Test
    void feeUsesMediumTierCheckpoint() {
        assertThat(service.calculateFee(new BigDecimal("5000")))
                .isEqualByComparingTo("25.00");
    }

    @Test
    void feeUsesSmallTierBelowOneThousand() {
        assertThat(service.calculateFee(new BigDecimal("999.99")))
                .isEqualByComparingTo("10.00");
    }

    @Test
    void feeUsesMediumTierAtOneThousand() {
        assertThat(service.calculateFee(new BigDecimal("1000")))
                .isEqualByComparingTo("5.00");
    }

    @Test
    void feeUsesMediumTierJustBelowTenThousand() {
        assertThat(service.calculateFee(new BigDecimal("9999")))
                .isEqualByComparingTo("50.00");
    }

    @Test
    void feeUsesLargeTierAtTenThousand() {
        assertThat(service.calculateFee(new BigDecimal("10000")))
                .isEqualByComparingTo("25.00");
    }

    @Test
    void rejectsZeroOrNegativeAmounts() {
        assertThatThrownBy(() -> service.convert("EUR", "USD", BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("amount must be greater than 0");

        assertThatThrownBy(() -> service.convert("EUR", "USD", new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("amount must be greater than 0");
    }
}
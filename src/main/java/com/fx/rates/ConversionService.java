package com.fx.rates;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.NoSuchElementException;

@Service
public class ConversionService {

    private static final BigDecimal RETAIL_SMALL_RATE = new BigDecimal("0.01");
    private static final BigDecimal RETAIL_MEDIUM_RATE = new BigDecimal("0.005");
    private static final BigDecimal RETAIL_LARGE_RATE = new BigDecimal("0.0025");
    private static final BigDecimal MIN_FEE = new BigDecimal("1.00");
    private static final BigDecimal THOUSAND = new BigDecimal("1000");
    private static final BigDecimal TEN_THOUSAND = new BigDecimal("10000");

    private final RateRepository repo;

    public ConversionService(RateRepository repo) {
        this.repo = repo;
    }

    public ConversionResult convert(String base, String quote, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }

        String baseCode = requireCode(base, "base");
        String quoteCode = requireCode(quote, "quote");
        Rate rate = repo.findLatestByPair(baseCode, quoteCode)
                .orElseThrow(() -> new NoSuchElementException("unknown pair: " + baseCode + "/" + quoteCode));

        BigDecimal normalizedAmount = amount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal converted = normalizedAmount.multiply(rate.rate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = calculateFee(normalizedAmount);
        BigDecimal total = converted.subtract(fee).setScale(2, RoundingMode.HALF_UP);

        return new ConversionResult(normalizedAmount, rate.rate(), converted, fee, total);
    }

    BigDecimal calculateFee(BigDecimal amount) {
        BigDecimal rate = feeRateFor(amount);
        BigDecimal fee = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        return fee.max(MIN_FEE);
    }

    private BigDecimal feeRateFor(BigDecimal amount) {
        if (amount.compareTo(THOUSAND) < 0) {
            return RETAIL_SMALL_RATE;
        }
        if (amount.compareTo(TEN_THOUSAND) < 0) {
            return RETAIL_MEDIUM_RATE;
        }
        return RETAIL_LARGE_RATE;
    }

    private String requireCode(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
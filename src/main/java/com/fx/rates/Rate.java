package com.fx.rates;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Rates feature — one currency pair's latest exchange rate.
 * Mirrors the `com.fx.sample.Currency` shape: a plain record read from JDBC.
 */
public record Rate(String base, String quote, BigDecimal rate, LocalDate rateDate) {
}

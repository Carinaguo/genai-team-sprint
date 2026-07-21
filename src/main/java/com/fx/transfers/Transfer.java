package com.fx.transfers;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One transfer row exposed by GET /api/transfers.
 */
public record Transfer(
        int fromAccount,
        int toAccount,
        BigDecimal amount,
        String currency,
        LocalDateTime executedAt,
        String status
) {
}

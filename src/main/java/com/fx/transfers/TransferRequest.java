package com.fx.transfers;

import java.math.BigDecimal;

/**
 * Request body for recording a conversion as a transfer.
 */
public record TransferRequest(
        String base,
        String quote,
        BigDecimal amount
) {
}

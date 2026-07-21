package com.fx.transfers;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Transfer reads and writes against the seeded transfer/account tables.
 */
@Repository
public class TransferRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Transfer> MAPPER = (rs, rowNum) -> new Transfer(
            rs.getInt("from_account"),
            rs.getInt("to_account"),
            rs.getBigDecimal("amount"),
            rs.getString("currency_code"),
            rs.getTimestamp("executed_at").toLocalDateTime(),
            rs.getString("status"));

    public TransferRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Transfer> findAllNewestFirst() {
        return jdbc.query("""
                SELECT from_account, to_account, amount, currency_code, executed_at, status
                FROM transfer
                ORDER BY executed_at DESC, id DESC
                """, MAPPER);
    }

    public int recordConversion(String baseCurrency, String quoteCurrency, BigDecimal amount) {
        int fromAccount = firstAccountIdForCurrency(baseCurrency);
        int toAccount = firstAccountIdForCurrency(quoteCurrency);

        return jdbc.update("""
                INSERT INTO transfer (from_account, to_account, amount, currency_code, executed_at, status)
                VALUES (?, ?, ?, ?, NOW(), ?)
                """, fromAccount, toAccount, amount, baseCurrency, "COMPLETED");
    }

    private int firstAccountIdForCurrency(String currencyCode) {
        Integer id = jdbc.queryForObject("""
                SELECT id
                FROM account
                WHERE currency_code = ?
                ORDER BY id
                LIMIT 1
                """, Integer.class, currencyCode);
        if (id == null) {
            throw new IllegalArgumentException("no account for currency: " + currencyCode);
        }
        return id;
    }
}

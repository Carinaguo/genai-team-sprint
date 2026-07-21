package com.fx.rates;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Rates feature — data access over the seeded `fx_rate` table (history: many rows per pair).
 * findLatest() returns exactly one row per (base, quote) pair: the one with the max rate_date,
 * via a self-join against the per-pair MAX(rate_date). Copy of the com.fx.sample JDBC pattern.
 */
@Repository
public class RateRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Rate> MAPPER = (rs, rowNum) -> new Rate(
            rs.getString("base"),
            rs.getString("quote"),
            rs.getBigDecimal("rate"),
            rs.getDate("rate_date").toLocalDate());

    public RateRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Rate> findLatest() {
        return jdbc.query("""
                SELECT r.base_code AS base, r.quote_code AS quote, r.rate, r.rate_date
                FROM fx_rate r
                INNER JOIN (
                    SELECT base_code, quote_code, MAX(rate_date) AS max_date
                    FROM fx_rate
                    GROUP BY base_code, quote_code
                ) latest
                  ON r.base_code = latest.base_code
                 AND r.quote_code = latest.quote_code
                 AND r.rate_date = latest.max_date
                ORDER BY r.base_code, r.quote_code
                """, MAPPER);
    }

        public Optional<Rate> findLatestByPair(String base, String quote) {
                List<Rate> rows = jdbc.query("""
                                SELECT r.base_code AS base, r.quote_code AS quote, r.rate, r.rate_date
                                FROM fx_rate r
                                WHERE r.base_code = ?
                                    AND r.quote_code = ?
                                ORDER BY r.rate_date DESC
                                LIMIT 1
                                """, MAPPER, base, quote);
                return rows.stream().findFirst();
        }
}

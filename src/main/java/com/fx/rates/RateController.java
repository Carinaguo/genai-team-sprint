package com.fx.rates;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

/**
 * Rates feature — GET /api/rates -> 200 + JSON array of the latest rate per pair.
 * Read-only, thin controller: delegates straight to the repository. An empty DB naturally
 * returns [] with 200 (no branching needed) — never a 500.
 */
@RestController
public class RateController {

    private final RateRepository repo;
    private final ConversionService conversionService;

    public RateController(RateRepository repo, ConversionService conversionService) {
        this.repo = repo;
        this.conversionService = conversionService;
    }

    @GetMapping("/api/rates")
    public List<Rate> all() {
        return repo.findLatest();
    }

    @GetMapping("/api/rates/{base}/{quote}")
    public Rate one(@PathVariable String base, @PathVariable String quote) {
        String baseCode = base.toUpperCase(Locale.ROOT);
        String quoteCode = quote.toUpperCase(Locale.ROOT);
        return repo.findLatestByPair(baseCode, quoteCode)
                .orElseThrow(() -> new NoSuchElementException("unknown pair: " + baseCode + "/" + quoteCode));
    }

    @GetMapping("/api/convert")
    public ConversionResult convert(@RequestParam String base,
                                    @RequestParam String quote,
                                    @RequestParam BigDecimal amount) {
        return conversionService.convert(base, quote, amount);
    }
}

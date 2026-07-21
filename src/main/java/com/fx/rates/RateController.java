package com.fx.rates;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Rates feature — GET /api/rates -> 200 + JSON array of the latest rate per pair.
 * Read-only, thin controller: delegates straight to the repository. An empty DB naturally
 * returns [] with 200 (no branching needed) — never a 500.
 */
@RestController
public class RateController {

    private final RateRepository repo;

    public RateController(RateRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/api/rates")
    public List<Rate> all() {
        return repo.findLatest();
    }
}

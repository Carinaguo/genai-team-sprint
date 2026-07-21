package com.fx.transfers;

import com.fx.rates.ConversionResult;
import com.fx.rates.ConversionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Record conversions as transfers and list transfer history.
 */
@RestController
public class TransferController {

    private final TransferRepository repo;
    private final ConversionService conversionService;

    public TransferController(TransferRepository repo, ConversionService conversionService) {
        this.repo = repo;
        this.conversionService = conversionService;
    }

    @GetMapping("/api/transfers")
    public List<Transfer> all() {
        return repo.findAllNewestFirst();
    }

    @PostMapping("/api/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public ConversionResult record(@RequestBody TransferRequest request) {
        if (request == null || request.base() == null || request.quote() == null || request.amount() == null) {
            throw new IllegalArgumentException("base, quote and amount are required");
        }

        ConversionResult result = conversionService.convert(request.base(), request.quote(), request.amount());
        repo.recordConversion(request.base().trim().toUpperCase(), request.quote().trim().toUpperCase(), result.amount());
        return result;
    }
}

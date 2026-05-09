package com.micromart.controller;

import com.micromart.dto.response.CurrencyRateDto;
import com.micromart.entity.CurrencyRate;
import com.micromart.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/currency")
@RequiredArgsConstructor
public class CurrencyController {

    private final CurrencyService currencyService;

    @GetMapping
    public ResponseEntity<List<CurrencyRateDto>> getActiveCurrencies() {
        List<CurrencyRateDto> currencies = currencyService.getActiveCurrencies().stream()
                .map(c -> CurrencyRateDto.builder()
                        .code(c.getCurrencyCode())
                        .name(c.getCurrencyName())
                        .symbol(c.getCurrencySymbol())
                        .rateToUsd(c.getRateToUsd())
                        .build())
                .toList();
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/{code}")
    public ResponseEntity<CurrencyRateDto> getCurrency(@PathVariable String code) {
        return currencyService.getCurrency(code)
                .map(c -> ResponseEntity.ok(CurrencyRateDto.builder()
                        .code(c.getCurrencyCode())
                        .name(c.getCurrencyName())
                        .symbol(c.getCurrencySymbol())
                        .rateToUsd(c.getRateToUsd())
                        .build()))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/convert")
    public ResponseEntity<Map<String, Object>> convert(
            @RequestParam BigDecimal amount,
            @RequestParam(defaultValue = "USD") String from,
            @RequestParam String to) {
        BigDecimal amountInUsd = from.equals("USD") ? amount : amount.divide(
                currencyService.getCurrency(from).map(CurrencyRate::getRateToUsd).orElse(BigDecimal.ONE), 10, BigDecimal.ROUND_HALF_UP);
        BigDecimal converted = currencyService.convert(amountInUsd, to);

        return ResponseEntity.ok(Map.of(
                "from", from,
                "to", to,
                "amount", amount,
                "convertedAmount", converted,
                "symbol", currencyService.getCurrencySymbol(to)
        ));
    }
}

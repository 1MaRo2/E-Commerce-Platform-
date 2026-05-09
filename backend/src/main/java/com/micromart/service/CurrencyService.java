package com.micromart.service;

import com.micromart.entity.CurrencyRate;
import com.micromart.repository.CurrencyRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CurrencyService {

    private final CurrencyRateRepository currencyRateRepository;

    public Optional<CurrencyRate> getCurrency(String code) {
        return currencyRateRepository.findByCurrencyCode(code);
    }

    public List<CurrencyRate> getActiveCurrencies() {
        return currencyRateRepository.findByActiveTrue();
    }

    public BigDecimal convert(BigDecimal amountUsd, String targetCurrency) {
        if (targetCurrency.equals("USD")) {
            return amountUsd.setScale(2, RoundingMode.HALF_UP);
        }

        CurrencyRate rate = currencyRateRepository.findByCurrencyCode(targetCurrency)
                .orElseThrow(() -> new RuntimeException("Currency not found: " + targetCurrency));

        return amountUsd.multiply(rate.getRateToUsd()).setScale(2, RoundingMode.HALF_UP);
    }

    public double convert(double amountUsd, String targetCurrency) {
        return convert(BigDecimal.valueOf(amountUsd), targetCurrency).doubleValue();
    }

    public String getCurrencySymbol(String code) {
        return currencyRateRepository.findByCurrencyCode(code)
                .map(CurrencyRate::getCurrencySymbol)
                .orElse("$");
    }

    @Transactional
    public CurrencyRate addCurrency(CurrencyRate currency) {
        return currencyRateRepository.save(currency);
    }
}

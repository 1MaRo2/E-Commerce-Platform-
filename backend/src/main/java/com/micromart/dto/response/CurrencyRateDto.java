package com.micromart.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CurrencyRateDto {
    private String code;
    private String name;
    private String symbol;
    private BigDecimal rateToUsd;
}

package com.micromart.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "currency_rates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", unique = true, nullable = false)
    private String currencyCode;

    @Column(name = "name")
    private String currencyName;

    @Column(name = "symbol")
    private String currencySymbol;

    @Column(nullable = false)
    private BigDecimal rateToUsd;

    @Builder.Default
    private boolean active = true;

    private LocalDateTime lastUpdated;
}

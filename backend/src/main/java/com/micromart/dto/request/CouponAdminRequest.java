package com.micromart.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CouponAdminRequest {

    @NotBlank(message = "Coupon code is required")
    private String code;

    @NotNull(message = "Discount value is required")
    @Positive(message = "Discount must be positive")
    private Double discountValue;

    @NotNull(message = "Discount type is required")
    private String discountType;

    private Double minimumOrderAmount;

    private Double maximumDiscount;

    @NotNull(message = "Usage limit is required")
    private Integer usageLimit;

    private LocalDateTime validFrom;

    private LocalDateTime validUntil;

    private List<Long> categoryIds;
}

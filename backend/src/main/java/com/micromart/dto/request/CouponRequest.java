package com.micromart.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CouponRequest {

    @NotBlank(message = "Coupon code is required")
    private String code;
}

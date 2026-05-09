package com.micromart.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponResponse {

    private String code;
    private Double discountValue;
    private String discountType;
    private Double discountAmount;
    private Double newTotal;
}

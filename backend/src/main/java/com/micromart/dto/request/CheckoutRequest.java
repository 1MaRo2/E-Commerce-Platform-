package com.micromart.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CheckoutRequest {

    @NotBlank(message = "Payment method ID is required")
    private String paymentMethodId;

    private boolean useWalletBalance;

    private String couponCode;
}

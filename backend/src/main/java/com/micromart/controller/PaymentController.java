package com.micromart.controller;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.micromart.service.StripeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final StripeService stripeService;

    @PostMapping("/create-intent")
    public ResponseEntity<Map<String, String>> createPaymentIntent(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Double amount,
            @RequestParam(required = false) String description) throws StripeException {
        String desc = description != null ? description : "MicroMart Payment - User: " + getUserId(userDetails);
        PaymentIntent intent = stripeService.createPaymentIntent(amount, "usd", desc);
        return ResponseEntity.ok(Map.of(
                "clientSecret", intent.getClientSecret(),
                "paymentIntentId", intent.getId()
        ));
    }

    @PostMapping("/confirm")
    public ResponseEntity<Map<String, Object>> confirmPayment(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String paymentIntentId,
            @RequestParam String paymentMethodId) throws StripeException {
        PaymentIntent intent = stripeService.getPaymentIntent(paymentIntentId);
        intent.confirm(com.stripe.param.PaymentIntentConfirmParams.builder()
                .setPaymentMethod(paymentMethodId)
                .build());
        return ResponseEntity.ok(Map.of(
                "status", intent.getStatus(),
                "paymentIntentId", intent.getId()
        ));
    }

    private Long getUserId(UserDetails userDetails) {
        return ((com.micromart.entity.User) userDetails).getId();
    }
}

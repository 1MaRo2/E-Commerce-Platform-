package com.micromart.controller;

import com.micromart.service.MicrotransactionService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/micro")
@RequiredArgsConstructor
public class MicrotransactionController {

    private final MicrotransactionService microtransactionService;

    @PostMapping("/purchase")
    public ResponseEntity<Map<String, String>> purchaseDigitalItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Double amount,
            @RequestParam String description) {
        Long userId = getUserId(userDetails);
        microtransactionService.purchaseWithWallet(userId, amount, description);
        return ResponseEntity.ok(Map.of("message", "Purchase successful"));
    }

    @PostMapping("/tip")
    public ResponseEntity<Map<String, String>> tipCreator(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long creatorId,
            @RequestParam Double amount) {
        Long userId = getUserId(userDetails);
        microtransactionService.tipCreator(userId, creatorId, amount);
        return ResponseEntity.ok(Map.of("message", "Tip sent successfully"));
    }

    @PostMapping("/unlock")
    public ResponseEntity<Map<String, String>> unlockFeature(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String feature,
            @RequestParam Double price) {
        Long userId = getUserId(userDetails);
        microtransactionService.unlockPremiumFeature(userId, feature, price);
        return ResponseEntity.ok(Map.of("message", "Feature unlocked: " + feature));
    }

    private Long getUserId(UserDetails userDetails) {
        return ((com.micromart.entity.User) userDetails).getId();
    }

    @Data
    static class TipRequest {
        @NotNull
        private Long creatorId;

        @NotNull
        @Min(value = 1, message = "Tip must be at least $0.01")
        @Max(value = 100, message = "Tip cannot exceed $100")
        private Double amount;
    }

    @Data
    static class UnlockRequest {
        @NotBlank
        private String feature;

        @NotNull
        private Double price;
    }
}

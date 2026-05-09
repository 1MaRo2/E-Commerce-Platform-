package com.micromart.controller;

import com.micromart.dto.request.LoginRequest;
import com.micromart.dto.request.RegisterRequest;
import com.micromart.dto.response.AuthResponse;
import com.micromart.dto.response.SellerResponse;
import com.micromart.entity.User;
import com.micromart.repository.SellerRepository;
import com.micromart.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SellerRepository sellerRepository;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> getCurrentUser(@RequestHeader("Authorization") String token) {
        String email = token.substring(7);
        User user = authService.getUserByEmail(email);

        AuthResponse.AuthResponseBuilder builder = AuthResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .walletBalance(user.getWalletBalance());

        if (user.getRole() == User.Role.SELLER) {
            sellerRepository.findByUserId(user.getId()).ifPresent(seller ->
                builder.seller(SellerResponse.builder()
                        .id(seller.getId())
                        .storeName(seller.getStoreName())
                        .description(seller.getDescription())
                        .verified(seller.isVerified())
                        .totalSales(seller.getTotalSales())
                        .build())
            );
        }

        return ResponseEntity.ok(builder.build());
    }
}

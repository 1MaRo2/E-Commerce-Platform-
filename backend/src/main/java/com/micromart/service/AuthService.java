package com.micromart.service;

import com.micromart.dto.request.RegisterRequest;
import com.micromart.dto.request.LoginRequest;
import com.micromart.dto.response.AuthResponse;
import com.micromart.dto.response.SellerResponse;
import com.micromart.entity.Seller;
import com.micromart.entity.User;
import com.micromart.exception.BadRequestException;
import com.micromart.repository.SellerRepository;
import com.micromart.repository.UserRepository;
import com.micromart.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SellerRepository sellerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        boolean isSeller = "SELLER".equalsIgnoreCase(request.getRole());

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(isSeller ? User.Role.SELLER : User.Role.USER)
                .build();

        userRepository.save(user);

        SellerResponse sellerResponse = null;
        if (isSeller) {
            if (request.getStoreName() == null || request.getStoreName().isBlank()) {
                throw new BadRequestException("Store name is required for seller registration");
            }
            if (sellerRepository.findByStoreName(request.getStoreName()).isPresent()) {
                throw new BadRequestException("Store name already taken");
            }

            Seller seller = Seller.builder()
                    .user(user)
                    .storeName(request.getStoreName())
                    .description(request.getStoreDescription())
                    .verified(false)
                    .build();

            sellerRepository.save(seller);
            sellerResponse = SellerResponse.builder()
                    .id(seller.getId())
                    .storeName(seller.getStoreName())
                    .description(seller.getDescription())
                    .verified(seller.isVerified())
                    .totalSales(seller.getTotalSales())
                    .build();
        }

        String token = jwtTokenProvider.generateToken(user);
        emailService.sendWelcomeEmail(user);

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .walletBalance(user.getWalletBalance())
                .seller(sellerResponse)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        SellerResponse sellerResponse = null;
        if (user.getRole() == User.Role.SELLER) {
            sellerResponse = sellerRepository.findByUserId(user.getId())
                    .map(seller -> SellerResponse.builder()
                            .id(seller.getId())
                            .storeName(seller.getStoreName())
                            .description(seller.getDescription())
                            .verified(seller.isVerified())
                            .totalSales(seller.getTotalSales())
                            .build())
                    .orElse(null);
        }

        String token = jwtTokenProvider.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .walletBalance(user.getWalletBalance())
                .seller(sellerResponse)
                .build();
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));
    }
}

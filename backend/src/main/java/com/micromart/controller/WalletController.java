package com.micromart.controller;

import com.micromart.dto.response.TransactionResponse;
import com.micromart.entity.Transaction;
import com.micromart.entity.User;
import com.micromart.entity.WalletTopUp;
import com.micromart.exception.BadRequestException;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.TransactionRepository;
import com.micromart.repository.UserRepository;
import com.micromart.repository.WalletTopUpRepository;
import com.micromart.service.StripeService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final UserRepository userRepository;
    private final WalletTopUpRepository walletTopUpRepository;
    private final TransactionRepository transactionRepository;
    private final StripeService stripeService;

    @GetMapping("/balance")
    public ResponseEntity<Map<String, Double>> getBalance(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(Map.of("balance", user.getWalletBalance()));
    }

    @PostMapping("/topup")
    public ResponseEntity<?> createTopUp(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Double amount,
            @RequestParam String paymentMethodId) throws StripeException {
        Long userId = getUserId(userDetails);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (amount < 1.0) {
            throw new BadRequestException("Minimum top-up amount is $1.00");
        }

        PaymentIntent paymentIntent = stripeService.createPaymentIntentWithMethod(
                amount, "usd", paymentMethodId, "Wallet Top-Up"
        );

        WalletTopUp topUp = WalletTopUp.builder()
                .user(user)
                .amount(amount)
                .stripePaymentId(paymentIntent.getId())
                .status("succeeded".equals(paymentIntent.getStatus()) ?
                        WalletTopUp.TopUpStatus.COMPLETED : WalletTopUp.TopUpStatus.PENDING)
                .build();

        walletTopUpRepository.save(topUp);

        if ("succeeded".equals(paymentIntent.getStatus())) {
            user.setWalletBalance(user.getWalletBalance() + amount);
            userRepository.save(user);

            Transaction creditTx = Transaction.builder()
                    .user(user)
                    .type(Transaction.TransactionType.CREDIT)
                    .amount(amount)
                    .stripePaymentId(paymentIntent.getId())
                    .description("Wallet top-up")
                    .build();
            transactionRepository.save(creditTx);
        }

        return ResponseEntity.ok(Map.of(
                "topUpId", topUp.getId(),
                "status", topUp.getStatus(),
                "newBalance", user.getWalletBalance()
        ));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        List<TransactionResponse> transactions = transactionRepository
                .findByUserIdOrderByCreatedAtDesc(userId, org.springframework.data.domain.PageRequest.of(0, 50))
                .getContent().stream()
                .map(tx -> TransactionResponse.builder()
                        .id(tx.getId())
                        .type(tx.getType())
                        .amount(tx.getAmount())
                        .description(tx.getDescription())
                        .createdAt(tx.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(transactions);
    }

    private Long getUserId(UserDetails userDetails) {
        return ((com.micromart.entity.User) userDetails).getId();
    }
}

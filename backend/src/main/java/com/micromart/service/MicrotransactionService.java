package com.micromart.service;

import com.micromart.entity.Transaction;
import com.micromart.entity.User;
import com.micromart.exception.BadRequestException;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.TransactionRepository;
import com.micromart.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MicrotransactionService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public void purchaseWithWallet(Long userId, Double amount, String description) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getWalletBalance() < amount) {
            throw new BadRequestException("Insufficient wallet balance");
        }

        user.setWalletBalance(user.getWalletBalance() - amount);
        userRepository.save(user);

        Transaction debit = Transaction.builder()
                .user(user)
                .type(Transaction.TransactionType.DEBIT)
                .amount(amount)
                .description(description)
                .build();
        transactionRepository.save(debit);
    }

    @Transactional
    public void tipCreator(Long userId, Long creatorId, Double amount) {
        if (amount <= 0) {
            throw new BadRequestException("Tip amount must be positive");
        }
        if (amount > 100) {
            throw new BadRequestException("Maximum tip amount is $100");
        }

        User tipper = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found"));

        if (tipper.getWalletBalance() < amount) {
            throw new BadRequestException("Insufficient wallet balance");
        }

        tipper.setWalletBalance(tipper.getWalletBalance() - amount);
        creator.setWalletBalance(creator.getWalletBalance() + amount);
        userRepository.save(tipper);
        userRepository.save(creator);

        Transaction tipperDebit = Transaction.builder()
                .user(tipper)
                .type(Transaction.TransactionType.DEBIT)
                .amount(amount)
                .description("Tip to " + creator.getEmail())
                .build();
        transactionRepository.save(tipperDebit);

        Transaction creatorCredit = Transaction.builder()
                .user(creator)
                .type(Transaction.TransactionType.CREDIT)
                .amount(amount)
                .description("Tip from " + tipper.getEmail())
                .build();
        transactionRepository.save(creatorCredit);
    }

    @Transactional
    public void unlockPremiumFeature(Long userId, String featureName, Double price) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getWalletBalance() < price) {
            throw new BadRequestException("Insufficient wallet balance to unlock " + featureName);
        }

        user.setWalletBalance(user.getWalletBalance() - price);
        userRepository.save(user);

        Transaction transaction = Transaction.builder()
                .user(user)
                .type(Transaction.TransactionType.DEBIT)
                .amount(price)
                .description("Premium feature: " + featureName)
                .build();
        transactionRepository.save(transaction);
    }
}

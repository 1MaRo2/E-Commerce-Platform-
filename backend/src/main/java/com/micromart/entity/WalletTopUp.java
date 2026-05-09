package com.micromart.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "wallet_top_ups")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletTopUp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Double amount;

    private String stripePaymentId;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TopUpStatus status = TopUpStatus.PENDING;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum TopUpStatus {
        PENDING, COMPLETED, FAILED
    }
}

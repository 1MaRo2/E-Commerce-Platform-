package com.micromart.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "sellers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seller {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String storeName;

    private String description;

    private String logoUrl;

    private String bannerUrl;

    private boolean verified;

    @Builder.Default
    private Double commissionRate = 10.0;

    @Builder.Default
    private Double totalEarnings = 0.0;

    @Builder.Default
    private Double totalSales = 0.0;

    private String contactEmail;

    private String phone;

    private String country;
}

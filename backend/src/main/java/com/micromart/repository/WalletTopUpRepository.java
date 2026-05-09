package com.micromart.repository;

import com.micromart.entity.WalletTopUp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WalletTopUpRepository extends JpaRepository<WalletTopUp, Long> {
    List<WalletTopUp> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<WalletTopUp> findByUserIdAndStatus(Long userId, WalletTopUp.TopUpStatus status);
}

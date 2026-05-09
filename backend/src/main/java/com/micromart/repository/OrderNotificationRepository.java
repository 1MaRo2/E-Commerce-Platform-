package com.micromart.repository;

import com.micromart.entity.OrderNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderNotificationRepository extends JpaRepository<OrderNotification, Long> {
    Page<OrderNotification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Long countByUserIdAndIsReadFalse(Long userId);
}

package com.micromart.repository;

import com.micromart.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    List<Order> findByUserId(Long userId);
    Page<Order> findByStatus(Order.OrderStatus status, Pageable pageable);

    @Query("SELECT DISTINCT o FROM Order o JOIN o.items i JOIN i.product p WHERE p.seller.id = :sellerId ORDER BY o.createdAt DESC")
    Page<Order> findBySellerId(@Param("sellerId") Long sellerId, Pageable pageable);

    @Query("SELECT COUNT(DISTINCT o) FROM Order o JOIN o.items i JOIN i.product p WHERE p.seller.id = :sellerId")
    long countBySellerId(@Param("sellerId") Long sellerId);

    @Query("SELECT o.status, COUNT(DISTINCT o) FROM Order o JOIN o.items i JOIN i.product p WHERE p.seller.id = :sellerId GROUP BY o.status")
    List<Object[]> countBySellerIdGroupByStatus(@Param("sellerId") Long sellerId);

    @Query("SELECT COALESCE(SUM(i.price * i.quantity), 0) FROM OrderItem i JOIN i.product p WHERE p.seller.id = :sellerId AND i.order.status NOT IN ('CANCELLED', 'REFUNDED')")
    Double sumRevenueBySeller(@Param("sellerId") Long sellerId);

    @Query("SELECT FUNCTION('date_trunc', 'month', o.createdAt) as month, SUM(i.price * i.quantity) FROM Order o JOIN o.items i JOIN i.product p WHERE p.seller.id = :sellerId AND o.status NOT IN ('CANCELLED', 'REFUNDED') GROUP BY FUNCTION('date_trunc', 'month', o.createdAt) ORDER BY month DESC")
    List<Object[]> findMonthlyRevenueBySeller(@Param("sellerId") Long sellerId, Pageable pageable);

    @Query("SELECT p.id, p.name, SUM(i.quantity), SUM(i.price * i.quantity) FROM OrderItem i JOIN i.product p WHERE p.seller.id = :sellerId AND i.order.status NOT IN ('CANCELLED', 'REFUNDED') GROUP BY p.id, p.name ORDER BY SUM(i.quantity) DESC")
    List<Object[]> findTopProductsBySeller(@Param("sellerId") Long sellerId, Pageable pageable);
}

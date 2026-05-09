package com.micromart.controller;

import com.micromart.dto.response.SellerAnalyticsResponse;
import com.micromart.entity.Order;
import com.micromart.entity.Seller;
import com.micromart.entity.User;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.OrderRepository;
import com.micromart.repository.ProductRepository;
import com.micromart.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/seller/analytics")
@RequiredArgsConstructor
public class SellerAnalyticsController {

    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @GetMapping
    public ResponseEntity<SellerAnalyticsResponse> getAnalytics(
            @AuthenticationPrincipal UserDetails userDetails) {
        Seller seller = getSeller(userDetails);

        long totalProducts = productRepository.countBySellerId(seller.getId());
        long totalOrders = orderRepository.countBySellerId(seller.getId());
        double totalRevenue = orderRepository.sumRevenueBySeller(seller.getId());
        if (totalRevenue < 0) totalRevenue = 0;

        List<Object[]> statusRows = orderRepository.countBySellerIdGroupByStatus(seller.getId());
        Map<String, Long> ordersByStatus = new LinkedHashMap<>();
        for (Order.OrderStatus s : Order.OrderStatus.values()) {
            ordersByStatus.put(s.name(), 0L);
        }
        for (Object[] row : statusRows) {
            ordersByStatus.put(((Order.OrderStatus) row[0]).name(), (Long) row[1]);
        }

        List<Object[]> monthlyRows = orderRepository.findMonthlyRevenueBySeller(
                seller.getId(), PageRequest.of(0, 12));
        List<SellerAnalyticsResponse.MonthlyRevenue> monthlyRevenue = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        for (Object[] row : monthlyRows) {
            String month;
            if (row[0] instanceof LocalDateTime) {
                month = ((LocalDateTime) row[0]).format(formatter);
            } else {
                month = row[0].toString().substring(0, 7);
            }
            monthlyRevenue.add(SellerAnalyticsResponse.MonthlyRevenue.builder()
                    .month(month)
                    .revenue(((Number) row[1]).doubleValue())
                    .build());
        }
        Collections.reverse(monthlyRevenue);

        List<Object[]> topRows = orderRepository.findTopProductsBySeller(
                seller.getId(), PageRequest.of(0, 10));
        List<SellerAnalyticsResponse.TopProduct> topProducts = new ArrayList<>();
        for (Object[] row : topRows) {
            topProducts.add(SellerAnalyticsResponse.TopProduct.builder()
                    .id(((Number) row[0]).longValue())
                    .name((String) row[1])
                    .totalSold(((Number) row[2]).longValue())
                    .totalRevenue(((Number) row[3]).doubleValue())
                    .build());
        }

        return ResponseEntity.ok(SellerAnalyticsResponse.builder()
                .totalProducts(totalProducts)
                .totalOrders(totalOrders)
                .totalRevenue(totalRevenue)
                .ordersByStatus(ordersByStatus)
                .monthlyRevenue(monthlyRevenue)
                .topProducts(topProducts)
                .build());
    }

    private Seller getSeller(UserDetails userDetails) {
        User user = (User) userDetails;
        return sellerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found"));
    }
}

package com.micromart.controller;

import com.micromart.dto.response.OrderResponse;
import com.micromart.entity.Order;
import com.micromart.entity.Seller;
import com.micromart.entity.User;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.OrderRepository;
import com.micromart.repository.SellerRepository;
import com.micromart.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seller/orders")
@RequiredArgsConstructor
public class SellerOrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final SellerRepository sellerRepository;

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getSellerOrders(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Seller seller = getSeller(userDetails);
        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orders = orderRepository.findBySellerId(seller.getId(), pageable);
        return ResponseEntity.ok(orders.map(orderService::toResponse));
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId,
            @RequestBody StatusRequest request) {
        Seller seller = getSeller(userDetails);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        boolean belongsToSeller = order.getItems().stream()
                .anyMatch(item -> item.getProduct().getSeller() != null
                        && item.getProduct().getSeller().getId().equals(seller.getId()));
        if (!belongsToSeller) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, request.status()));
    }

    private Seller getSeller(UserDetails userDetails) {
        User user = (User) userDetails;
        return sellerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found"));
    }

    public record StatusRequest(Order.OrderStatus status) {}
}

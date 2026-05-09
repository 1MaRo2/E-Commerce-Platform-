package com.micromart.service;

import com.micromart.dto.response.ProductResponse;
import com.micromart.entity.OrderItem;
import com.micromart.entity.Product;
import com.micromart.repository.OrderRepository;
import com.micromart.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    public List<ProductResponse> getRecommendations(Long productId, int limit) {
        List<Long> productIds = orderRepository.findAll().stream()
                .flatMap(order -> order.getItems().stream())
                .filter(item -> item.getProduct().getId().equals(productId))
                .map(OrderItem::getOrder)
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getId())
                .filter(id -> !id.equals(productId))
                .collect(Collectors.groupingBy(id -> id, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .limit(limit)
                .collect(Collectors.toList());

        if (productIds.isEmpty()) {
            return productRepository.findByActiveTrue(org.springframework.data.domain.PageRequest.of(0, limit))
                    .stream()
                    .filter(p -> !p.getId().equals(productId))
                    .limit(limit)
                    .map(productService::toResponsePublic)
                    .collect(Collectors.toList());
        }

        return productIds.stream()
                .map(id -> productRepository.findById(id).orElse(null))
                .filter(Objects::nonNull)
                .filter(Product::isActive)
                .map(productService::toResponsePublic)
                .collect(Collectors.toList());
    }

    public List<ProductResponse> getPersonalizedRecommendations(Long userId, int limit) {
        Set<Long> purchasedProductIds = orderRepository.findByUserId(userId).stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getId())
                .collect(Collectors.toSet());

        Set<Long> categoryIds = orderRepository.findByUserId(userId).stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getCategory())
                .filter(Objects::nonNull)
                .map(category -> category.getId())
                .collect(Collectors.toSet());

        if (categoryIds.isEmpty()) {
            return productRepository.findByActiveTrueAndStockGreaterThan(0)
                    .stream()
                    .filter(p -> !purchasedProductIds.contains(p.getId()))
                    .limit(limit)
                    .map(productService::toResponsePublic)
                    .collect(Collectors.toList());
        }

        Map<Long, Long> categoryScores = orderRepository.findByUserId(userId).stream()
                .flatMap(order -> order.getItems().stream())
                .filter(item -> item.getProduct().getCategory() != null)
                .collect(Collectors.groupingBy(
                        item -> item.getProduct().getCategory().getId(),
                        Collectors.counting()
                ));

        List<Product> candidates = productRepository.findByActiveTrueAndStockGreaterThan(0)
                .stream()
                .filter(p -> !purchasedProductIds.contains(p.getId()))
                .filter(p -> p.getCategory() != null && categoryIds.contains(p.getCategory().getId()))
                .sorted(Comparator.<Product>comparingLong(p -> categoryScores.getOrDefault(p.getCategory().getId(), 0L)).reversed())
                .limit(limit)
                .collect(Collectors.toList());

        return candidates.stream()
                .map(productService::toResponsePublic)
                .collect(Collectors.toList());
    }
}

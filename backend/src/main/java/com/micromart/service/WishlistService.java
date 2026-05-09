package com.micromart.service;

import com.micromart.dto.response.WishlistResponse;
import com.micromart.entity.Product;
import com.micromart.entity.User;
import com.micromart.entity.Wishlist;
import com.micromart.exception.BadRequestException;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.ProductRepository;
import com.micromart.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public Page<WishlistResponse> getUserWishlist(Long userId, Pageable pageable) {
        return wishlistRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public boolean isInWishlist(Long userId, Long productId) {
        return wishlistRepository.existsByUserIdAndProductId(userId, productId);
    }

    @Transactional
    public WishlistResponse addToWishlist(Long userId, Long productId) {
        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new BadRequestException("Product already in wishlist");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Wishlist wishlist = Wishlist.builder()
                .user(User.builder().id(userId).build())
                .product(product)
                .build();

        wishlistRepository.save(wishlist);
        return toResponse(wishlist);
    }

    @Transactional
    public void removeFromWishlist(Long userId, Long productId) {
        if (!wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new BadRequestException("Product not in wishlist");
        }
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }

    private WishlistResponse toResponse(Wishlist wishlist) {
        return WishlistResponse.builder()
                .id(wishlist.getId())
                .product(com.micromart.dto.response.ProductResponse.builder()
                        .id(wishlist.getProduct().getId())
                        .name(wishlist.getProduct().getName())
                        .description(wishlist.getProduct().getDescription())
                        .price(wishlist.getProduct().getPrice())
                        .stock(wishlist.getProduct().getStock())
                        .isDigital(wishlist.getProduct().isDigital())
                        .active(wishlist.getProduct().isActive())
                        .images(wishlist.getProduct().getImages())
                        .build())
                .createdAt(wishlist.getCreatedAt())
                .build();
    }
}

package com.micromart.service;

import com.micromart.dto.request.ProductRequest;
import com.micromart.dto.response.ProductResponse;
import com.micromart.entity.Category;
import com.micromart.entity.Product;
import com.micromart.entity.Seller;
import com.micromart.exception.BadRequestException;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.CategoryRepository;
import com.micromart.repository.ProductRepository;
import com.micromart.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;

    @Cacheable(value = "products", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable)
                .map(this::toResponsePublic);
    }

    @Cacheable(value = "products", key = "'category_' + #categoryId + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryIdAndActiveTrue(categoryId, pageable)
                .map(this::toResponsePublic);
    }

    public Page<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchProducts(keyword, pageable)
                .map(this::toResponsePublic);
    }

    @Cacheable(value = "products", key = "#id")
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toResponsePublic(product);
    }

    public Page<ProductResponse> getProductsBySeller(Seller seller, Pageable pageable) {
        return productRepository.findBySellerAndActiveTrue(seller, pageable)
                .map(this::toResponsePublic);
    }

    public Page<ProductResponse> getSellerAllProducts(Seller seller, Pageable pageable) {
        return productRepository.findBySeller(seller, pageable)
                .map(this::toResponsePublic);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse createProduct(ProductRequest request) {
        return createProduct(request, null);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse createProduct(ProductRequest request, Seller seller) {
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .isDigital(request.isDigital())
                .active(true)
                .build();

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            product.setCategory(category);
        }

        if (seller != null) {
            product.setSeller(seller);
        }

        if (request.getImages() != null) {
            product.setImages(new ArrayList<>(request.getImages()));
        }

        productRepository.save(product);
        return toResponsePublic(product);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setDigital(request.isDigital());
        product.setUpdatedAt(LocalDateTime.now());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            product.setCategory(category);
        }

        if (request.getImages() != null) {
            product.setImages(new ArrayList<>(request.getImages()));
        }

        productRepository.save(product);
        return toResponsePublic(product);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product.setActive(false);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);
    }

    public ProductResponse toResponsePublic(Product product) {
        Double avgRating = reviewRepository.getAverageRatingForProduct(product.getId());
        Long reviewCount = reviewRepository.getReviewCountForProduct(product.getId());

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .isDigital(product.isDigital())
                .active(product.isActive())
                .averageRating(avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : null)
                .reviewCount(reviewCount)
                .createdAt(product.getCreatedAt())
                .category(product.getCategory() != null ?
                        com.micromart.dto.response.CategoryResponse.builder()
                                .id(product.getCategory().getId())
                                .name(product.getCategory().getName())
                                .slug(product.getCategory().getSlug())
                                .build() : null)
                .seller(product.getSeller() != null ?
                        com.micromart.dto.response.SellerResponse.builder()
                                .id(product.getSeller().getId())
                                .storeName(product.getSeller().getStoreName())
                                .verified(product.getSeller().isVerified())
                                .build() : null)
                .images(product.getImages())
                .build();
    }
}

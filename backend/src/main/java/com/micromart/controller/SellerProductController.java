package com.micromart.controller;

import com.micromart.dto.request.ProductRequest;
import com.micromart.dto.response.ProductResponse;
import com.micromart.dto.response.SellerResponse;
import com.micromart.entity.Seller;
import com.micromart.entity.User;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.SellerRepository;
import com.micromart.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seller/products")
@RequiredArgsConstructor
public class SellerProductController {

    private final ProductService productService;
    private final SellerRepository sellerRepository;

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getMyProducts(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Seller seller = getSeller(userDetails);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(productService.getSellerAllProducts(seller, pageable));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ProductRequest request) {
        Seller seller = getSeller(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(request, seller));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        Seller seller = getSeller(userDetails);
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        Seller seller = getSeller(userDetails);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    private Seller getSeller(UserDetails userDetails) {
        User user = (User) userDetails;
        return sellerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found"));
    }
}

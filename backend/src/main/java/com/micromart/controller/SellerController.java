package com.micromart.controller;

import com.micromart.dto.request.SellerRequest;
import com.micromart.dto.response.ProductResponse;
import com.micromart.dto.response.SellerResponse;
import com.micromart.entity.Seller;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.SellerRepository;
import com.micromart.service.ProductService;
import com.micromart.service.SellerService;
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

import java.util.List;

@RestController
@RequestMapping("/api/sellers")
@RequiredArgsConstructor
public class SellerController {

    private final SellerService sellerService;
    private final ProductService productService;
    private final SellerRepository sellerRepository;

    @GetMapping
    public ResponseEntity<List<SellerResponse>> getVerifiedSellers() {
        return ResponseEntity.ok(sellerService.getVerifiedSellers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SellerResponse> getSeller(@PathVariable Long id) {
        return ResponseEntity.ok(sellerService.getSellerById(id));
    }

    @GetMapping("/store/{storeName}")
    public ResponseEntity<SellerResponse> getByStoreName(@PathVariable String storeName) {
        return ResponseEntity.ok(sellerService.getSellerByStoreName(storeName));
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<Page<ProductResponse>> getSellerProducts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Seller seller = sellerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(productService.getProductsBySeller(seller, pageable));
    }

    @PostMapping
    public ResponseEntity<SellerResponse> createSeller(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SellerRequest request) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sellerService.createSeller(userId, request));
    }

    @PutMapping
    public ResponseEntity<SellerResponse> updateSeller(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SellerRequest request) {
        Long userId = getUserId(userDetails);
        Seller seller = sellerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found"));
        return ResponseEntity.ok(sellerService.updateSeller(seller.getId(), request));
    }

    @GetMapping("/me")
    public ResponseEntity<SellerResponse> getMySellerProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(sellerService.getSellerByUserId(userId));
    }

    private Long getUserId(UserDetails userDetails) {
        return ((com.micromart.entity.User) userDetails).getId();
    }
}

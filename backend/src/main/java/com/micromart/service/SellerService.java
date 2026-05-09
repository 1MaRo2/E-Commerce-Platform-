package com.micromart.service;

import com.micromart.dto.request.SellerRequest;
import com.micromart.dto.response.SellerResponse;
import com.micromart.entity.Seller;
import com.micromart.entity.User;
import com.micromart.exception.BadRequestException;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.SellerRepository;
import com.micromart.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SellerService {

    private final SellerRepository sellerRepository;
    private final UserRepository userRepository;

    public Page<SellerResponse> getAllSellers(Pageable pageable) {
        return sellerRepository.findAll(pageable).map(this::toResponse);
    }

    public List<SellerResponse> getVerifiedSellers() {
        return sellerRepository.findByVerifiedTrue().stream()
                .map(this::toResponse)
                .toList();
    }

    public SellerResponse getSellerById(Long id) {
        Seller seller = sellerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
        return toResponse(seller);
    }

    public SellerResponse getSellerByUserId(Long userId) {
        Seller seller = sellerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile not found"));
        return toResponse(seller);
    }

    public SellerResponse getSellerByStoreName(String storeName) {
        Seller seller = sellerRepository.findByStoreName(storeName)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
        return toResponse(seller);
    }

    @Transactional
    public SellerResponse createSeller(Long userId, SellerRequest request) {
        if (sellerRepository.existsByUserId(userId)) {
            throw new BadRequestException("User already has a seller account");
        }

        if (sellerRepository.findByStoreName(request.getStoreName()).isPresent()) {
            throw new BadRequestException("Store name already taken");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Seller seller = Seller.builder()
                .user(user)
                .storeName(request.getStoreName())
                .description(request.getDescription())
                .logoUrl(request.getLogoUrl())
                .bannerUrl(request.getBannerUrl())
                .contactEmail(request.getContactEmail())
                .phone(request.getPhone())
                .country(request.getCountry())
                .verified(false)
                .build();

        sellerRepository.save(seller);
        return toResponse(seller);
    }

    @Transactional
    public SellerResponse updateSeller(Long sellerId, SellerRequest request) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found"));

        seller.setStoreName(request.getStoreName());
        seller.setDescription(request.getDescription());
        seller.setLogoUrl(request.getLogoUrl());
        seller.setBannerUrl(request.getBannerUrl());
        seller.setContactEmail(request.getContactEmail());
        seller.setPhone(request.getPhone());
        seller.setCountry(request.getCountry());

        sellerRepository.save(seller);
        return toResponse(seller);
    }

    @Transactional
    public void verifySeller(Long sellerId) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
        seller.setVerified(true);
        sellerRepository.save(seller);
    }

    private SellerResponse toResponse(Seller seller) {
        return SellerResponse.builder()
                .id(seller.getId())
                .storeName(seller.getStoreName())
                .description(seller.getDescription())
                .logoUrl(seller.getLogoUrl())
                .verified(seller.isVerified())
                .totalSales(seller.getTotalSales())
                .build();
    }
}

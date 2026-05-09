package com.micromart.service;

import com.micromart.dto.request.CouponAdminRequest;
import com.micromart.dto.response.CouponResponse;
import com.micromart.entity.Category;
import com.micromart.entity.Coupon;
import com.micromart.exception.BadRequestException;
import com.micromart.exception.ResourceNotFoundException;
import com.micromart.repository.CategoryRepository;
import com.micromart.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CategoryRepository categoryRepository;

    public CouponResponse validateAndApply(String code, Double orderTotal) {
        Coupon coupon = couponRepository.findByCodeAndActiveTrue(code)
                .orElseThrow(() -> new BadRequestException("Invalid coupon code"));

        if (coupon.getValidFrom() != null && LocalDateTime.now().isBefore(coupon.getValidFrom())) {
            throw new BadRequestException("Coupon is not yet valid");
        }

        if (coupon.getValidUntil() != null && LocalDateTime.now().isAfter(coupon.getValidUntil())) {
            throw new BadRequestException("Coupon has expired");
        }

        if (coupon.getUsageCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("Coupon usage limit reached");
        }

        if (coupon.getMinimumOrderAmount() != null && orderTotal < coupon.getMinimumOrderAmount()) {
            throw new BadRequestException("Order total must be at least $" + coupon.getMinimumOrderAmount());
        }

        double discountAmount = calculateDiscount(coupon, orderTotal);
        double newTotal = orderTotal - discountAmount;

        return CouponResponse.builder()
                .code(coupon.getCode())
                .discountValue(coupon.getDiscountValue())
                .discountType(coupon.getDiscountType().name())
                .discountAmount(Math.round(discountAmount * 100.0) / 100.0)
                .newTotal(Math.round(newTotal * 100.0) / 100.0)
                .build();
    }

    @Transactional
    public void applyCoupon(String code) {
        Coupon coupon = couponRepository.findByCodeAndActiveTrue(code)
                .orElseThrow(() -> new BadRequestException("Invalid coupon code"));
        coupon.setUsageCount(coupon.getUsageCount() + 1);
        couponRepository.save(coupon);
    }

    @Transactional
    public Coupon createCoupon(CouponAdminRequest request) {
        if (couponRepository.existsByCode(request.getCode())) {
            throw new BadRequestException("Coupon code already exists");
        }

        Coupon coupon = Coupon.builder()
                .code(request.getCode().toUpperCase())
                .discountValue(request.getDiscountValue())
                .discountType(Coupon.DiscountType.valueOf(request.getDiscountType()))
                .minimumOrderAmount(request.getMinimumOrderAmount())
                .maximumDiscount(request.getMaximumDiscount())
                .usageLimit(request.getUsageLimit())
                .validFrom(request.getValidFrom())
                .validUntil(request.getValidUntil())
                .active(true)
                .build();

        if (request.getCategoryIds() != null && !request.getCategoryIds().isEmpty()) {
            var categories = new HashSet<Category>();
            for (Long categoryId : request.getCategoryIds()) {
                Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + categoryId));
                categories.add(category);
            }
            coupon.setApplicableCategories(categories);
        }

        return couponRepository.save(coupon);
    }

    @Transactional
    public Coupon updateCoupon(Long id, CouponAdminRequest request) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));

        coupon.setCode(request.getCode().toUpperCase());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setDiscountType(Coupon.DiscountType.valueOf(request.getDiscountType()));
        coupon.setMinimumOrderAmount(request.getMinimumOrderAmount());
        coupon.setMaximumDiscount(request.getMaximumDiscount());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setValidFrom(request.getValidFrom());
        coupon.setValidUntil(request.getValidUntil());

        if (request.getCategoryIds() != null) {
            var categories = new HashSet<Category>();
            for (Long categoryId : request.getCategoryIds()) {
                Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + categoryId));
                categories.add(category);
            }
            coupon.setApplicableCategories(categories);
        }

        return couponRepository.save(coupon);
    }

    @Transactional
    public void toggleCouponActive(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        coupon.setActive(!coupon.isActive());
        couponRepository.save(coupon);
    }

    private double calculateDiscount(Coupon coupon, Double orderTotal) {
        double discountAmount;

        if (coupon.getDiscountType() == Coupon.DiscountType.PERCENTAGE) {
            discountAmount = orderTotal * (coupon.getDiscountValue() / 100.0);
            if (coupon.getMaximumDiscount() != null) {
                discountAmount = Math.min(discountAmount, coupon.getMaximumDiscount());
            }
        } else {
            discountAmount = coupon.getDiscountValue();
        }

        return Math.min(discountAmount, orderTotal);
    }
}

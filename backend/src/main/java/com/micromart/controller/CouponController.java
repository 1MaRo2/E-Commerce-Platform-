package com.micromart.controller;

import com.micromart.dto.request.CouponRequest;
import com.micromart.dto.response.CouponResponse;
import com.micromart.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @PostMapping("/validate")
    public ResponseEntity<CouponResponse> validateCoupon(
            @RequestParam Double orderTotal,
            @Valid @RequestBody CouponRequest request) {
        CouponResponse response = couponService.validateAndApply(request.getCode(), orderTotal);
        return ResponseEntity.ok(response);
    }
}

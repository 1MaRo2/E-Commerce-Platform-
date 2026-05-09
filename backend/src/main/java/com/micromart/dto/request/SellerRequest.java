package com.micromart.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SellerRequest {

    @NotBlank(message = "Store name is required")
    private String storeName;

    private String description;

    private String logoUrl;

    private String bannerUrl;

    private String contactEmail;

    private String phone;

    private String country;
}

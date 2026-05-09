package com.micromart.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse implements Serializable {

    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer stock;
    private CategoryResponse category;
    private SellerResponse seller;
    private List<String> images;
    private boolean isDigital;
    private boolean active;
    private Double averageRating;
    private Long reviewCount;
    private LocalDateTime createdAt;
}

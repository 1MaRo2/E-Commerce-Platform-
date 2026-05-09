package com.micromart.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SellerResponse implements Serializable {

    private Long id;
    private String storeName;
    private String description;
    private String logoUrl;
    private boolean verified;
    private Double totalSales;
}

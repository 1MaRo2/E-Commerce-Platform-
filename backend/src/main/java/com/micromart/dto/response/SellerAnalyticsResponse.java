package com.micromart.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SellerAnalyticsResponse implements Serializable {

    private long totalProducts;
    private long totalOrders;
    private double totalRevenue;
    private Map<String, Long> ordersByStatus;
    private List<MonthlyRevenue> monthlyRevenue;
    private List<TopProduct> topProducts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyRevenue implements Serializable {
        private String month;
        private double revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopProduct implements Serializable {
        private long id;
        private String name;
        private long totalSold;
        private double totalRevenue;
    }
}

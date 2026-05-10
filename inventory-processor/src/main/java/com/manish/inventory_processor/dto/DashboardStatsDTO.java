package com.manish.inventory_processor.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class DashboardStatsDTO {
    private long totalProducts;
    private long lowStockCount;
    private long totalEventsToday;
    private int queueSize;
}
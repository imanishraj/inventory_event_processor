package com.manish.inventory_processor.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class InventoryItemDTO {
    private String sku;
    private String productName;
    private Integer stockLevel;
    private Integer reorderPoint;
    private boolean lowStock;        // computed field — not in DB
    private String stockStatus;      // "OK", "LOW", "CRITICAL"
}
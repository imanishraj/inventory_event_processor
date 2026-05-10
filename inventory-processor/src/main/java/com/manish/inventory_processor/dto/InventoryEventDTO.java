package com.manish.inventory_processor.dto;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data @Builder
public class InventoryEventDTO {
    private Long id;
    private String sku;
    private String productName;      // joined from inventory_items
    private String eventType;
    private Integer quantity;
    private Instant occurredAt;
    private String source;
    private String notes;
}
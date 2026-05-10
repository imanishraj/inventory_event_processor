package com.manish.inventory_processor.domain;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventory_items")
@Getter @Setter @Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItem {
    @Id

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer stockLevel;

    @Column(nullable = false)
    private Integer reorderPoint;


}

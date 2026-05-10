package com.manish.inventory_processor.domain;


import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "inventory_events")
@Getter @Setter @Builder
@AllArgsConstructor
@NoArgsConstructor
public class InventoryEvent {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sku;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType eventType;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Instant occurredAt;
    @Column(nullable = false)
    private String source;

    private String notes;


}

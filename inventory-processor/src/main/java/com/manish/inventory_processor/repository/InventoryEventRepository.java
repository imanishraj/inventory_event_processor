package com.manish.inventory_processor.repository;

import com.manish.inventory_processor.domain.InventoryEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface InventoryEventRepository extends JpaRepository<InventoryEvent, Long> {
    List<InventoryEvent> findBySkuOrderByOccurredAtDesc(String sku);
    List<InventoryEvent> findTop50ByOrderByOccurredAtDesc();

    // JPQL query — looks like SQL but operates on Java class names, not table names
    @Query("SELECT COUNT(e) FROM InventoryEvent e WHERE e.occurredAt >= :since")
    long countEventsSince(@Param("since")Instant since);

}

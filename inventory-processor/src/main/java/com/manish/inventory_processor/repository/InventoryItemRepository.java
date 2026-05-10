package com.manish.inventory_processor.repository;

import com.manish.inventory_processor.domain.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, String> {

    List<InventoryItem> findByStockLevelLessThanEqual(Integer threshold);
}

package com.manish.inventory_processor.Controller;

import com.manish.inventory_processor.dto.DashboardStatsDTO;
import com.manish.inventory_processor.dto.InventoryEventDTO;
import com.manish.inventory_processor.dto.InventoryItemDTO;
import com.manish.inventory_processor.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/inventory")
    public ResponseEntity<List<InventoryItemDTO>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllItems());
    }

    @GetMapping("/inventory/{sku}")
    public ResponseEntity<InventoryItemDTO> getItemBySku(@PathVariable String sku) {
        return ResponseEntity.ok(inventoryService.getItemBySku(sku));
    }

    @GetMapping("/inventory/low-stock")
    public ResponseEntity<List<InventoryItemDTO>> getLowStock() {
        return ResponseEntity.ok(inventoryService.getLowStockItems());
    }

    @GetMapping("/events")
    public ResponseEntity<List<InventoryEventDTO>> getRecentEvents() {
        return ResponseEntity.ok(inventoryService.getRecentEvents());
    }

    @GetMapping("/events/{sku}")
    public ResponseEntity<List<InventoryEventDTO>> getEventsBySku(@PathVariable String sku) {
        return ResponseEntity.ok(inventoryService.getEventsBySku(sku));
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDTO> getStats() {
        return ResponseEntity.ok(inventoryService.getDashboardStats());
    }
}
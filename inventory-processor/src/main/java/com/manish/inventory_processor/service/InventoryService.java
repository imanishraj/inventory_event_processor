package com.manish.inventory_processor.service;

import com.manish.inventory_processor.queue.EventQueueService;
import com.manish.inventory_processor.domain.InventoryItem;
import com.manish.inventory_processor.dto.DashboardStatsDTO;
import com.manish.inventory_processor.dto.InventoryEventDTO;
import com.manish.inventory_processor.dto.InventoryItemDTO;
import com.manish.inventory_processor.repository.InventoryEventRepository;
import com.manish.inventory_processor.repository.InventoryItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // all methods are read-only by default — Hibernate optimizes this
public class InventoryService {

    private final InventoryItemRepository itemRepository;
    private final InventoryEventRepository eventRepository;
    private final EventQueueService eventQueueService;

    public List<InventoryItemDTO> getAllItems() {
        return itemRepository.findAll()
                .stream()
                .map(this::toItemDTO)
                .toList();
    }

    public InventoryItemDTO getItemBySku(String sku) {
        return itemRepository.findById(sku)
                .map(this::toItemDTO)
                .orElseThrow(() -> new ResourceNotFoundException("SKU not found: " + sku));
    }

    public List<InventoryItemDTO> getLowStockItems() {
        // reorder_point is per-item — we fetch all and filter in Java
        // (alternatively you could do this in a @Query — both valid)
        return itemRepository.findAll()
                .stream()
                .filter(item -> item.getStockLevel() <= item.getReorderPoint())
                .map(this::toItemDTO)
                .toList();
    }

    public List<InventoryEventDTO> getRecentEvents() {
        // build a lookup map so we can join productName without extra DB calls
        var skuToName = itemRepository.findAll()
                .stream()
                .collect(java.util.stream.Collectors.toMap(
                        InventoryItem::getSku,
                        InventoryItem::getProductName
                ));

        return eventRepository.findTop50ByOrderByOccurredAtDesc()
                .stream()
                .map(e -> InventoryEventDTO.builder()
                        .id(e.getId())
                        .sku(e.getSku())
                        .productName(skuToName.getOrDefault(e.getSku(), "Unknown"))
                        .eventType(e.getEventType().name())
                        .quantity(e.getQuantity())
                        .occurredAt(e.getOccurredAt())
                        .source(e.getSource())
                        .notes(e.getNotes())
                        .build())
                .toList();
    }

    public List<InventoryEventDTO> getEventsBySku(String sku) {
        // validate SKU exists first
        InventoryItem item = itemRepository.findById(sku)
                .orElseThrow(() -> new ResourceNotFoundException("SKU not found: " + sku));

        return eventRepository.findBySkuOrderByOccurredAtDesc(sku)
                .stream()
                .map(e -> InventoryEventDTO.builder()
                        .id(e.getId())
                        .sku(e.getSku())
                        .productName(item.getProductName())
                        .eventType(e.getEventType().name())
                        .quantity(e.getQuantity())
                        .occurredAt(e.getOccurredAt())
                        .source(e.getSource())
                        .notes(e.getNotes())
                        .build())
                .toList();
    }

    public DashboardStatsDTO getDashboardStats() {
        long totalProducts = itemRepository.count();
        long lowStockCount = itemRepository.findAll()
                .stream()
                .filter(i -> i.getStockLevel() <= i.getReorderPoint())
                .count();
        Instant startOfDay = Instant.now().truncatedTo(ChronoUnit.DAYS);
        long eventsToday = eventRepository.countEventsSince(startOfDay);

        return DashboardStatsDTO.builder()
                .totalProducts(totalProducts)
                .lowStockCount(lowStockCount)
                .totalEventsToday(eventsToday)
                .queueSize(eventQueueService.size())
                .build();
    }

    // ── private mapper ───────────────────────────────────────────────────────
    // This is your "manual mapping" — no MapStruct needed at this scale
    private InventoryItemDTO toItemDTO(InventoryItem item) {
        boolean low = item.getStockLevel() <= item.getReorderPoint();
        String status = item.getStockLevel() == 0 ? "CRITICAL"
                : low                        ? "LOW"
                :                              "OK";
        return InventoryItemDTO.builder()
                .sku(item.getSku())
                .productName(item.getProductName())
                .stockLevel(item.getStockLevel())
                .reorderPoint(item.getReorderPoint())
                .lowStock(low)
                .stockStatus(status)
                .build();
    }
}
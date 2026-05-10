package com.manish.inventory_processor.queue;


import com.manish.inventory_processor.domain.InventoryEvent;
import com.manish.inventory_processor.domain.InventoryItem;
import com.manish.inventory_processor.repository.InventoryEventRepository;
import com.manish.inventory_processor.repository.InventoryItemRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventProcessorJob {
    private final EventQueueService eventQueueService;
    private final InventoryEventRepository eventRepository;
    private final InventoryItemRepository itemRepository;

    @Scheduled(fixedDelay = 2000)
    @Transactional

    public void processEvents(){
        List<InventoryEvent> batch = eventQueueService.drainEvents();

        if(batch.isEmpty()) return;
        log.info("Processing batch of {} events",batch.size());

        for(InventoryEvent event:batch){
            eventRepository.save(event);

            Optional<InventoryItem> maybeItem = itemRepository.findById(event.getSku());

            if(maybeItem.isEmpty()){
                log.warn("No inventory item found for Sku={}. Skipping Stock Update.", event.getSku());
                return;

            }
            InventoryItem item = maybeItem.get();
            int before = item.getStockLevel();

            switch (event.getEventType()){
                case STOCK_IN -> item.setStockLevel(before+ event.getQuantity());
                case STOCK_OUT -> item.setStockLevel(Math.max(0,before- event.getQuantity()));
                case ADJUSTMENT -> item.setStockLevel(event.getQuantity());
            }

            itemRepository.save(item);

            log.info("Sku={} stock:{} -> {} ({})", event.getSku(), before, item.getStockLevel(), event.getEventType());
            if(item.getStockLevel()<=item.getReorderPoint()){
                log.warn("LOW STOCK ALERT: SKU={} '{}' has only {} units (reorder point:{} ",item.getSku(),item.getProductName(),item.getStockLevel(),item.getReorderPoint());
            }


        }
    }
}

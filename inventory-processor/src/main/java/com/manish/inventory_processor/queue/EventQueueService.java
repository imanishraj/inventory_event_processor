package com.manish.inventory_processor.queue;


import com.manish.inventory_processor.domain.InventoryEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

@Service
@Slf4j
public class EventQueueService {
    private final LinkedBlockingQueue<InventoryEvent> queue = new LinkedBlockingQueue<>(1000);

    public boolean publish(InventoryEvent event){
        boolean accepted = queue.offer(event);
        if(accepted){
            log.info("Event queued: {} {} qty={}", event.getEventType(), event.getSku(), event.getQuantity());
        }else{
            log.warn("Queue full! Dropped Event for Sku", event.getSku());
        }
        return accepted;
    }
    public List<InventoryEvent> drainEvents(){
        List<InventoryEvent> batch = new ArrayList<>();
        queue.drainTo(batch);
        return batch;
    }
    public int size(){
        return queue.size();
    }
}

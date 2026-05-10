package com.manish.inventory_processor.Controller;


import com.manish.inventory_processor.queue.EventQueueService;
import com.manish.inventory_processor.domain.EventType;
import com.manish.inventory_processor.domain.InventoryEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventQueueService eventQueueService;

    @PostMapping
    public ResponseEntity<Map<String,Object>> publishEvent(@RequestBody EventRequest request){
        InventoryEvent event = InventoryEvent.builder()
                .sku(request.sku())
                .eventType(EventType.valueOf(request.eventType()))
                .quantity(request.quantity())
                .occurredAt(Instant.now())
                .source(request.source() !=null?request.source() : "api")
                .notes(request.notes())
                .build();

        boolean accepted = eventQueueService.publish(event);
        if(accepted){
            return ResponseEntity.accepted().body(Map.of(
                    "status","queued",
                    "sku", request.sku(),
                    "queueSize" , eventQueueService.size()
            ));
        }else{
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("status","rejected","reason","queue full"));
        }
    }

    public record EventRequest(
        String sku,
        String eventType,
        Integer quantity,
        String source,
        String notes

    ){}
}

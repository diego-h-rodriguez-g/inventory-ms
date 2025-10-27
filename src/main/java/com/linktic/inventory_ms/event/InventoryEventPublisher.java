package com.linktic.inventory_ms.event;


import com.linktic.inventory_ms.event.dto.InventoryUpdatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class InventoryEventPublisher {

    public void publishInventoryUpdatedEvent(InventoryUpdatedEvent event) {
        log.info("Publisher: The inventory quantity for the product with the following data has been reduced: {}", event);
    }
}
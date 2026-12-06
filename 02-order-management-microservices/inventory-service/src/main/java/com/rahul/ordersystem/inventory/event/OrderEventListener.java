package com.rahul.ordersystem.inventory.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rahul.ordersystem.inventory.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final InventoryService inventoryService;
    private final ObjectMapper objectMapper;

    public OrderEventListener(InventoryService inventoryService, ObjectMapper objectMapper) {
        this.inventoryService = inventoryService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-placed", groupId = "inventory-service")
    public void onOrderPlaced(String message) {
        try {
            inventoryService.process(objectMapper.readValue(message, OrderPlacedEvent.class));
        } catch (JsonProcessingException ex) {
            log.error("Skipping malformed order-placed message: {}", message, ex);
        }
    }
}

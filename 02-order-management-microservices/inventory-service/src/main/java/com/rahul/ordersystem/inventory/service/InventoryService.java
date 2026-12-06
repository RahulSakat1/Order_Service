package com.rahul.ordersystem.inventory.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rahul.ordersystem.inventory.event.InventoryResultEvent;
import com.rahul.ordersystem.inventory.event.OrderPlacedEvent;
import com.rahul.ordersystem.inventory.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

	private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

	static final String RESULT_TOPIC = "inventory-result";

	private final ProductRepository products;
	private final KafkaTemplate<String, String> kafka;
	private final ObjectMapper objectMapper;

	public InventoryService(ProductRepository products, KafkaTemplate<String, String> kafka,
			ObjectMapper objectMapper) {
		this.products = products;
		this.kafka = kafka;
		this.objectMapper = objectMapper;
	}

	public void process(OrderPlacedEvent event) {
		boolean reserved = products.reduceStock(event.productId(), event.quantity()) == 1;
		InventoryResultEvent result = reserved ? new InventoryResultEvent(event.orderId(), "CONFIRMED", null)
				: new InventoryResultEvent(event.orderId(), "REJECTED", "Product not found or insufficient stock");
		log.info("Order {} -> {}", event.orderId(), result.status());
		
		try {
			kafka.send(RESULT_TOPIC, String.valueOf(event.orderId()), objectMapper.writeValueAsString(result));
		} 
		catch (JsonProcessingException ex) {
			
			throw new IllegalStateException("Could not serialise inventory result", ex);
		}
	}
}

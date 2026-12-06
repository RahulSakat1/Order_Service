package com.rahul.ordersystem.order.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rahul.ordersystem.order.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryResultListener {

	private static final Logger log = LoggerFactory.getLogger(InventoryResultListener.class);

	private final OrderService orderService;
	private final ObjectMapper objectMapper;

	public InventoryResultListener(OrderService orderService, ObjectMapper objectMapper) {
		this.orderService = orderService;
		this.objectMapper = objectMapper;
	}

	@KafkaListener(topics = "inventory-result", groupId = "order-service")
	public void onInventoryResult(String message) {
		try {
			orderService.applyInventoryResult(objectMapper.readValue(message, InventoryResultEvent.class));
		} 
		catch (JsonProcessingException ex) {
			log.error("Skipping malformed inventory-result message: {}", message, ex);
		}
	}
}

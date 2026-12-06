package com.rahul.ordersystem.inventory.event;

public record OrderPlacedEvent(
		Long orderId, 
		Long productId, 
		int quantity) {
}

package com.rahul.ordersystem.order.event;

public record OrderPlacedEvent(
		Long orderId, 
		Long productId, 
		int quantity) {
}

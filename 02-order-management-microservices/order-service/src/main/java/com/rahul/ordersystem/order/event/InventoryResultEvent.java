package com.rahul.ordersystem.order.event;

public record InventoryResultEvent(
		Long orderId, 
		String status, 
		String reason) {
}

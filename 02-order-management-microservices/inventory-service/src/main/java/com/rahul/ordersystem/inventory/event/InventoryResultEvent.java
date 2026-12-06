package com.rahul.ordersystem.inventory.event;

public record InventoryResultEvent(
		Long orderId, 
		String status, 
		String reason) {
}

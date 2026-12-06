package com.rahul.ordersystem.order.exception;

public class OrderNotFoundException extends RuntimeException {
	
	public OrderNotFoundException(Long id) {
		
		super("Order not found: " + id);
	}
}

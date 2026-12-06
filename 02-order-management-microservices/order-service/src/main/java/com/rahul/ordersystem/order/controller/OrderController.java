package com.rahul.ordersystem.order.controller;

import com.rahul.ordersystem.order.model.Order;
import com.rahul.ordersystem.order.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	public record CreateOrderRequest(
			@NotNull Long productId, 
			@Min(1) int quantity) {
	}

	public record OrderResponse(Long id, Long productId, int quantity, String status, String rejectionReason,
			Instant createdAt) {
		static OrderResponse from(Order o) {
			
			return new OrderResponse(o.getId(), o.getProductId(), o.getQuantity(), o.getStatus().name(),
					o.getRejectionReason(), o.getCreatedAt());
		}
	}

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrderResponse create(@RequestHeader("X-User-Id") Long userId,
			@Valid @RequestBody CreateOrderRequest request) {
		return OrderResponse.from(orderService.placeOrder(userId, request.productId(), request.quantity()));
	}

	@GetMapping("/{id}")
	public OrderResponse get(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
		return OrderResponse.from(orderService.getOrder(userId, id));
	}

	@GetMapping
	public List<OrderResponse> list(@RequestHeader("X-User-Id") Long userId) {
		return orderService.listOrders(userId).stream().map(OrderResponse::from).toList();
	}
}

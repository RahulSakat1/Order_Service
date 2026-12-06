package com.rahul.ordersystem.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rahul.ordersystem.order.event.InventoryResultEvent;
import com.rahul.ordersystem.order.event.OrderPlacedEvent;
import com.rahul.ordersystem.order.exception.OrderNotFoundException;
import com.rahul.ordersystem.order.model.Order;
import com.rahul.ordersystem.order.model.OrderStatus;
import com.rahul.ordersystem.order.repository.OrderRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

	static final String ORDER_PLACED_TOPIC = "order-placed";

	private final OrderRepository orders;
	private final KafkaTemplate<String, String> kafka;
	private final ObjectMapper objectMapper;

	public OrderService(OrderRepository orders, KafkaTemplate<String, String> kafka, ObjectMapper objectMapper) {
		this.orders = orders;
		this.kafka = kafka;
		this.objectMapper = objectMapper;
	}

	
	public Order placeOrder(Long userId, Long productId, int quantity) {
		Order order = new Order();
		order.setUserId(userId);
		order.setProductId(productId);
		order.setQuantity(quantity);
		Order saved = orders.save(order);

		OrderPlacedEvent event = new OrderPlacedEvent(saved.getId(), saved.getProductId(), saved.getQuantity());
		
		try {
			kafka.send(ORDER_PLACED_TOPIC, String.valueOf(saved.getId()), objectMapper.writeValueAsString(event));
		}
		
		catch (JsonProcessingException ex) {
			
			throw new IllegalStateException("Could not serialise order event", ex);
		}
		
		return saved;
	}

	public Order getOrder(Long userId, Long orderId) {
		return orders.findByIdAndUserId(orderId, userId).orElseThrow(() -> new OrderNotFoundException(orderId));
	}

	public List<Order> listOrders(Long userId) {
		return orders.findByUserIdOrderByCreatedAtDesc(userId);
	}

	@Transactional
	public void applyInventoryResult(InventoryResultEvent event) {
		orders.findById(event.orderId()).ifPresent(order -> {
		
			if (order.getStatus() != OrderStatus.PLACED) {
				
				return;
			}
			boolean confirmed = "CONFIRMED".equals(event.status());
		
			order.setStatus(confirmed ? OrderStatus.CONFIRMED : OrderStatus.REJECTED);
		
			order.setRejectionReason(confirmed ? null : event.reason());
		});
	}
}

package com.rahul.ordersystem.order.repository;

import com.rahul.ordersystem.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
	List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

	Optional<Order> findByIdAndUserId(Long id, Long userId);
}

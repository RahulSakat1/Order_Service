package com.rahul.ordersystem.inventory.repository;

import com.rahul.ordersystem.inventory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Atomically reduces stock only if enough is available.
     * Returns 1 when the stock was reduced, 0 when the product does not exist or stock is too low.
     * Because the check and the update happen in one SQL statement, two concurrent orders
     * can never push stock below zero.
     */
    @Modifying
    @Transactional
    @Query("update Product p set p.stock = p.stock - :qty where p.id = :id and p.stock >= :qty")
    int reduceStock(@Param("id") Long id, @Param("qty") int qty);
}

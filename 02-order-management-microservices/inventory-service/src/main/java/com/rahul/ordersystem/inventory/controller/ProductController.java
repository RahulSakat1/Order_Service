package com.rahul.ordersystem.inventory.controller;

import com.rahul.ordersystem.inventory.model.Product;
import com.rahul.ordersystem.inventory.repository.ProductRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	public record CreateProductRequest(
			@NotBlank String name, 
			
			@NotNull @DecimalMin("0.0") BigDecimal price,
			@Min(0) 
			int stock) {
	}

	private final ProductRepository repository;

	public ProductController(ProductRepository repository) {
		this.repository = repository;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Product create(@Valid @RequestBody CreateProductRequest request) {
		Product product = new Product();
		product.setName(request.name());
		product.setPrice(request.price());
		product.setStock(request.stock());
		return repository.save(product);
	}

	@GetMapping
	public List<Product> list() {
		
		return repository.findAll();
	}

	@GetMapping("/{id}")
	public Product get(@PathVariable Long id) 
	{
		return repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
	}
}

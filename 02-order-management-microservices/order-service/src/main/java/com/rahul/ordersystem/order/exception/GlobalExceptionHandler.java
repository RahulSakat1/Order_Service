package com.rahul.ordersystem.order.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(OrderNotFoundException.class)
	public ResponseEntity<Map<String, String>> notFound(OrderNotFoundException ex) {
		
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
	}

	
	@ExceptionHandler(MissingRequestHeaderException.class)
	public ResponseEntity<Map<String, String>> missingHeader(MissingRequestHeaderException ex) {
		
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("error", "Missing identity header. Call this API through the gateway."));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException ex) {
		Map<String, String> details = new LinkedHashMap<>();
	
		ex.getBindingResult().getFieldErrors().forEach(e -> details.put(e.getField(), e.getDefaultMessage()));
		
		Map<String, Object> body = new LinkedHashMap<>();
		
		body.put("error", "Validation failed");
		
		body.put("details", details);
		
		return ResponseEntity.badRequest().body(body);
	}
}

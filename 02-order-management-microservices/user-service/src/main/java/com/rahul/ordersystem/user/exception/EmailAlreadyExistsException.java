package com.rahul.ordersystem.user.exception;

public class EmailAlreadyExistsException extends RuntimeException {
 
	public EmailAlreadyExistsException(String email) {
        
		super("An account with this email already exists: " + email);
    }
}

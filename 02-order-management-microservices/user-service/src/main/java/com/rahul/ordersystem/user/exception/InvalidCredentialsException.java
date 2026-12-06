package com.rahul.ordersystem.user.exception;

public class InvalidCredentialsException extends RuntimeException {
   
	public InvalidCredentialsException() {
    
		super("Invalid email or password");
    }
}

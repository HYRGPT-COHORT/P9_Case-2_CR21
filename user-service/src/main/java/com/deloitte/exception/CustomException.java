package com.deloitte.exception;

// Base custom exception for user-service
public class CustomException extends RuntimeException {

	public CustomException(String message) {
		super(message);
	}
}

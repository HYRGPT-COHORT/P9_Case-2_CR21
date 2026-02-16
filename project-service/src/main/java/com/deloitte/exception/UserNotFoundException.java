package com.deloitte.exception;

// Exception when user is not found in user-service
public class UserNotFoundException extends RuntimeException {
	public UserNotFoundException(String message) {
		super(message);
	}
}

package com.deloitte.exception;

// Exception when user is not found
public class UserNotFoundException extends CustomException {
	public UserNotFoundException(String message) {
		super(message);
	}
}

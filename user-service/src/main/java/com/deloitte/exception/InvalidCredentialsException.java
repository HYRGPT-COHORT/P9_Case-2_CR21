package com.deloitte.exception;

// Exception for invalid login credentials
public class InvalidCredentialsException extends CustomException {
	public InvalidCredentialsException(String message) {
		super(message);
	}
}

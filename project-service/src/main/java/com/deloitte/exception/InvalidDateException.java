package com.deloitte.exception;

// Exception for invalid date range (start after end)
public class InvalidDateException extends RuntimeException {
	public InvalidDateException(String message) {
		super(message);
	}
}

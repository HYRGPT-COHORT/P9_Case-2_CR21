package com.deloitte.exception;

// Exception when external service is unavailable
public class ServiceUnavailableException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public ServiceUnavailableException(String message) {
		super(message);
	}
}

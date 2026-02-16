package com.deloitte.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import feign.FeignException;

// Global exception handler for issue-service
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// Handle resource not found - 404 NOT_FOUND
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<String> handleResourceNotFoundException(ResourceNotFoundException ex) {
		logger.warn("Resource not found: {}", ex.getMessage());
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
	}

	// Handle service unavailable - 503 SERVICE_UNAVAILABLE
	@ExceptionHandler(ServiceUnavailableException.class)
	public ResponseEntity<String> handleServiceUnavailableException(ServiceUnavailableException ex) {
		logger.error("Service unavailable: {}", ex.getMessage());
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
	}

	// Handle invalid role - 400 BAD_REQUEST
	@ExceptionHandler(InvalidRoleException.class)
	public ResponseEntity<String> handleInvalidRoleException(InvalidRoleException ex) {
		logger.warn("Invalid role: {}", ex.getMessage());
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	// Handle Feign communication errors
	@ExceptionHandler(FeignException.class)
	public ResponseEntity<String> handleFeignException(FeignException ex) {
		logger.error("Feign exception: Status {} - {}", ex.status(), ex.getMessage());
		HttpStatus status = HttpStatus.valueOf(ex.status());
		return new ResponseEntity<>("Error communicating with external service", status);
	}

	// Handle all other exceptions - 500 INTERNAL_SERVER_ERROR
	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> handleGlobalException(Exception ex) {
		logger.error("Unexpected error occurred: {}", ex.getMessage(), ex);
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
	}
}

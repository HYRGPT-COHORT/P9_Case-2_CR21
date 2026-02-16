package com.deloitte.exception;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// Global exception handler for centralized error handling
@ControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// Handle validation errors - returns first error only
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
		logger.warn("Validation error occurred: {}", ex.getMessage());
		Map<String, String> errors = new HashMap<>();
		// Return only the first validation error
		FieldError firstError = (FieldError) ex.getBindingResult().getAllErrors().get(0);
		errors.put(firstError.getField(), firstError.getDefaultMessage());
		return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
	}

	// Handle all custom exceptions with appropriate HTTP status
	@ExceptionHandler(CustomException.class)
	public ResponseEntity<String> handleCustomException(CustomException ex) {
		logger.warn("Application exception: {}", ex.getMessage());
		
		// Determine HTTP status based on exception type
		HttpStatus status;
		if (ex instanceof DuplicateEmailException) {
			status = HttpStatus.CONFLICT; // 409
		} else if (ex instanceof UserNotFoundException) {
			status = HttpStatus.NOT_FOUND; // 404
		} else if (ex instanceof InvalidCredentialsException) {
			status = HttpStatus.UNAUTHORIZED; // 401
		} else {
			status = HttpStatus.BAD_REQUEST; // 400 for other custom exceptions
		}
		
		return new ResponseEntity<>(ex.getMessage(), status);
	}

	// Handle invalid arguments (invalid role) - 400 BAD_REQUEST
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
		logger.warn("Invalid argument: {}", ex.getMessage());
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	// Handle all other exceptions - 500 INTERNAL_SERVER_ERROR
	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> handleGenericException(Exception ex) {
		logger.error("Unexpected error occurred: {}", ex.getMessage(), ex);
		return new ResponseEntity<>("An error occurred: " + ex.getMessage(), 
				HttpStatus.INTERNAL_SERVER_ERROR);
	}
}

package com.deloitte.exception;

// Exception when email already exists during registration
public class DuplicateEmailException extends CustomException {

	public DuplicateEmailException(String message) {
		super(message);
	}
}

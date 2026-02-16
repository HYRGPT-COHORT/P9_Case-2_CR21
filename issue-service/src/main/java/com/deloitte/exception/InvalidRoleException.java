package com.deloitte.exception;

// Exception for invalid user role (not owner/assignee)
public class InvalidRoleException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public InvalidRoleException(String message) {
		super(message);
	}
}

package com.deloitte.exception;

// Exception when project is not found
public class ProjectNotFoundException extends RuntimeException {
	public ProjectNotFoundException(String message) {
		super(message);
	}
}

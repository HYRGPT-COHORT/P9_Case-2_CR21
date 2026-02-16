package com.deloitte.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.deloitte.dto.IssueDto;
import com.deloitte.dto.UserLoginDto;
import com.deloitte.entity.User;
import com.deloitte.exception.DuplicateEmailException;
import com.deloitte.exception.UserNotFoundException;
import com.deloitte.service.UserService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// REST controller for user management and authentication
@RestController
@RequestMapping("/users")
@Tag(name = "User Management", description = "APIs for managing users and user authentication")
public class UserController {

	private static final Logger logger = LoggerFactory.getLogger(UserController.class);

	@Autowired
	UserService userService;

	@GetMapping("")
	@Operation(summary = "Get all users", description = "Retrieve a list of all registered users")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved list of users",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class))),
			@ApiResponse(responseCode = "500", description = "Internal server error",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> getAllUsers() {
		logger.info("Request received to get all users");
		List<User> users = userService.getAllUsers();
		logger.info("Successfully retrieved {} users", users.size());
		return ResponseEntity.ok(users);
	}

	@PostMapping("")
	@Operation(
		summary = "Register a new user", 
		description = "Create a new user account. Required fields: email (valid format), name, password (min 6 chars), role (0 or 1). Email must be unique and case-insensitive.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "User successfully created",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class))),
			@ApiResponse(responseCode = "400", description = "Validation failed - Invalid email format, password too short, missing required fields, or invalid role",
					content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "409", description = "Email already exists",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Internal server error",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> addUser(
			@Parameter(description = "User object to be created", required = true)
			@Valid @RequestBody User user) {
		logger.info("Request received to register new user with email: {}", user.getEmail());
		User registeredUser = userService.registerUser(user);
		logger.info("User successfully registered with ID: {}", registeredUser.getUserId());
		return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
	}

	@PostMapping("/login")
	@Operation(
		summary = "User login", 
		description = "Authenticate user with email (case-insensitive) and password. Returns user details on successful authentication.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Login successful - Returns authenticated user details",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class))),
			@ApiResponse(responseCode = "400", description = "Missing email or password in request",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "401", description = "Invalid email or password",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Internal server error",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> validateUser(
			@Parameter(description = "User login credentials (email and password)", required = true)
			@Valid @RequestBody UserLoginDto loginDto) {
		logger.info("Login request received for email: {}", loginDto.getEmail());
		User validatedUser = userService.validateUser(loginDto.getEmail(), loginDto.getPassword());
		logger.info("User successfully authenticated: {}", loginDto.getEmail());
		return ResponseEntity.ok(validatedUser);
	}

	@GetMapping("/{userId}")
	@Operation(
		summary = "Get user by ID", 
		description = "Retrieve a specific user by their ID. Returns user details if found.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "User found successfully",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class))),
			@ApiResponse(responseCode = "404", description = "User not found with the given ID",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Internal server error",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> getUserById(
			@Parameter(description = "ID of the user to retrieve", required = true)
			@PathVariable int userId) {
		logger.info("Request received to get user by ID: {}", userId);
		Optional<User> user = userService.getUserById(userId);
		if (user.isPresent()) {
			logger.info("User found with ID: {}", userId);
			return ResponseEntity.ok(user.get());
		} else {
			logger.warn("User not found with ID: {}", userId);
			throw new UserNotFoundException("User not found with ID: " + userId);
		}
	}

	@GetMapping("/{userId}/issues")
	@Operation(
		summary = "Get issues by user ID", 
		description = "Retrieve all issues assigned to a specific user. Only users with role 1 (assignee) can have assigned issues.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved issues for the assignee",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = IssueDto.class))),
			@ApiResponse(responseCode = "400", description = "User is not an assignee (role must be 1)",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "404", description = "User not found with the given ID",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Error retrieving issues",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> getIssuesByUserId(
			@Parameter(description = "ID of the user (must be an assignee with role=1)", required = true)
			@PathVariable int userId) {
		logger.info("Request received to get issues for user ID: {}", userId);
		List<IssueDto> issues = userService.getIssuesByUserId(userId);
		logger.info("Successfully retrieved {} issues for user ID: {}", issues.size(), userId);
		return ResponseEntity.ok(issues);
	}

	@GetMapping("/username/{username}/issues")
	@Operation(
		summary = "Get issues by username (email)", 
		description = "Retrieve all issues assigned to a specific user by their email. Only users with role 1 (assignee) can have assigned issues.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved issues for the assignee",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = IssueDto.class))),
			@ApiResponse(responseCode = "400", description = "User is not an assignee (role must be 1)",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "404", description = "User not found with the given email",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Error retrieving issues",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> getIssuesByUsername(
			@Parameter(description = "Email of the user (must be an assignee with role=1)", required = true)
			@PathVariable String username) {
		logger.info("Request received to get issues for username: {}", username);
		List<IssueDto> issues = userService.getIssuesByUsername(username);
		logger.info("Successfully retrieved {} issues for username: {}", issues.size(), username);
		return ResponseEntity.ok(issues);
	}

}

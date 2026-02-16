package com.deloitte.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deloitte.client.IssueFeign;
import com.deloitte.dto.IssueDto;
import com.deloitte.entity.User;
import com.deloitte.exception.DuplicateEmailException;
import com.deloitte.exception.InvalidCredentialsException;
import com.deloitte.exception.UserNotFoundException;
import com.deloitte.repository.UserRepository;

// Service layer for user operations
@Service
public class UserService implements IUserService {

	private static final Logger logger = LoggerFactory.getLogger(UserService.class);

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private IssueFeign issueFeign; // Feign client for issue-service

	// Get all users
	@Override
	public List<User> getAllUsers() {
		logger.debug("Fetching all users from database");
		return userRepository.findAll();
	}

	// Register new user (email is case-insensitive)
	@Override
	public User registerUser(User user) {
		logger.debug("Registering new user with email: {}", user.getEmail());
		// Convert email to lowercase for case-insensitive storage
		user.setEmail(user.getEmail().toLowerCase());

		// Check if email already exists
		if (userRepository.findByEmailIgnoreCase(user.getEmail()).isPresent()) {
			logger.warn("Registration failed - Email already exists: {}", user.getEmail());
			throw new DuplicateEmailException("Email already exists: " + user.getEmail());
		}
		User savedUser = userRepository.save(user);
		logger.info("User successfully registered with ID: {} and email: {}", savedUser.getUserId(),
				savedUser.getEmail());
		return savedUser;
	}

	// Validate user credentials for login
	@Override
	public User validateUser(String email, String password) {
		logger.debug("Validating user credentials for email: {}", email);
		return userRepository.findByEmailIgnoreCaseAndPassword(email.toLowerCase(), password).orElseThrow(() -> {
			logger.warn("Authentication failed for email: {}", email);
			return new InvalidCredentialsException("Invalid email or password");
		});
	}

	// Get user by ID
	@Override
	public Optional<User> getUserById(int userId) {
		logger.debug("Fetching user with ID: {}", userId);
		return userRepository.findById(userId);
	}

	// Get issues assigned to a user (must be assignee with role=1)
	@Override
	public List<IssueDto> getIssuesByUserId(int userId) {
		logger.debug("Fetching issues for user ID: {}", userId);
		User user = userRepository.findById(userId).orElseThrow(() -> {
			logger.warn("User not found with ID: {}", userId);
			return new UserNotFoundException("User not found with ID: " + userId);
		});

		// Validate user is an assignee
		if (user.getRole() != 1) {
			logger.warn("User ID {} is not an assignee (role={})", userId, user.getRole());
			throw new IllegalArgumentException("User with ID " + userId + " is not an assignee (role must be 1)");
		}

		logger.debug("Calling issue-service to fetch issues for assignee ID: {}", userId);
		// Fetch issues from issue-service
		return issueFeign.getIssuesByAssigneeId(userId);
	}

	// Get issues by username/email (must be assignee with role=1)
	@Override
	public List<IssueDto> getIssuesByUsername(String username) {
		logger.debug("Fetching issues for username: {}", username);
		User user = userRepository.findByEmailIgnoreCase(username.toLowerCase()).orElseThrow(() -> {
			logger.warn("User not found with email: {}", username);
			return new UserNotFoundException("User not found with email: " + username);
		});

		// Validate user is an assignee
		if (user.getRole() != 1) {
			logger.warn("User {} is not an assignee (role={})", username, user.getRole());
			throw new IllegalArgumentException("User " + username + " is not an assignee (role must be 1)");
		}

		logger.debug("Calling issue-service to fetch issues for assignee ID: {}", user.getUserId());
		// Fetch issues from issue-service
		return issueFeign.getIssuesByAssigneeId(user.getUserId());
	}
}

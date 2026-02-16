package com.deloitte.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.deloitte.entity.User;

// Repository for User entity with custom query methods
public interface UserRepository extends JpaRepository<User, Integer> {
	// Find user by email (case-insensitive)
	Optional<User> findByEmailIgnoreCase(String email);

	// Find user by email and password for authentication
	Optional<User> findByEmailIgnoreCaseAndPassword(String email, String password);
}

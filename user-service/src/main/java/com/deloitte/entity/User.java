package com.deloitte.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// User entity: role 0=owner, role 1=assignee
@Entity
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int userId;

	// Role: 0 = project owner, 1 = assignee
	@NotNull
	@Min(value = 0, message = "Role must be 0 (project owner) or 1 (assignee)")
	@Max(value = 1, message = "Role must be 0 (project owner) or 1 (assignee)")
	@Column(columnDefinition = "TINYINT")
	private int role;

	// Unique email (case-insensitive)
	@NotNull(message = "Email is required")
	@Email(message = "Email should be valid")
	@Column(unique = true)
	private String email;

	@NotNull
	private String name;

	// Password (min 6 characters)
	@NotNull(message = "Password is required")
	@Size(min = 6, message = "Password must be at least 6 characters")
	private String password;
	private String profile;

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public int getRole() {
		return role;
	}

	public void setRole(int role) {
		this.role = role;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getProfile() {
		return profile;
	}

	public void setProfile(String profile) {
		this.profile = profile;
	}

}

package com.deloitte.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.dto.UserDto;

// Feign client to communicate with user-service
@FeignClient(name = "user-service", url = "http://localhost:8081/users")
public interface UserClient {

	// Get user by ID
	@GetMapping("/{userId}")
	public UserDto getUserById(@PathVariable int userId);
}

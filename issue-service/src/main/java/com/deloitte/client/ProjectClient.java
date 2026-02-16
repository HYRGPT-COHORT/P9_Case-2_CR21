package com.deloitte.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.dto.ProjectDto;

// Feign client to communicate with project-service
@FeignClient(name = "project-service", url = "http://localhost:8082/projects")
public interface ProjectClient {

	// Get projects by owner ID
	@GetMapping("/owner/{ownerId}")
	public List<ProjectDto> getProjectByOwnerId(@PathVariable int ownerId);
	
	// Get project by ID
	@GetMapping("/{projectId}")
	public ResponseEntity<?> getProjectById(@PathVariable int projectId);
}

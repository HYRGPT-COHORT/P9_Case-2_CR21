package com.deloitte.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.deloitte.client.IssueClient;
import com.deloitte.dto.IssueDto;
import com.deloitte.entity.Project;
import com.deloitte.exception.ProjectNotFoundException;
import com.deloitte.service.ProjectService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// REST controller for project management and issue retrieval
@RestController
@RequestMapping("/projects")
@Tag(name = "Project Management", description = "APIs for managing projects and retrieving project-related issues")
public class ProjectController {

	private static final Logger logger = LoggerFactory.getLogger(ProjectController.class);

	@Autowired
	ProjectService projectService;
	
	@Autowired
	IssueClient issueClient;

	@GetMapping("")
	@Operation(summary = "Get all projects", description = "Retrieve a list of all projects")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved list of projects",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = Project.class))),
			@ApiResponse(responseCode = "500", description = "Internal server error",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> getAllProjects() {
		logger.info("Request received to get all projects");
		List<Project> projects = projectService.getAllProjects();
		logger.info("Successfully retrieved {} projects", projects.size());
		return ResponseEntity.ok(projects);
	}

	@PostMapping("")
	@Operation(summary = "Create a new project", 
		description = "Add a new project to the system. Validates that the project owner exists in user-service. Start and end dates are optional, but if both are provided, start date cannot be after end date.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "Project successfully created",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = Project.class))),
			@ApiResponse(responseCode = "400", description = "Invalid date range - Start date cannot be after end date",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "404", description = "Project owner (user) not found",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "503", description = "User service unavailable",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Error creating project",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> addProject(
			@Parameter(description = "Project object to be created. Must contain valid projectOwner ID. Start and end dates are optional but start date cannot be after end date", required = true)
			@RequestBody Project project) {
		logger.info("Request received to create new project: {}", project.getProjectName());
		Project createdProject = projectService.addProject(project);
		logger.info("Project successfully created with ID: {}", createdProject.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
	}

	// Retrieve issues within a specific project by project ID - Inter service communication
	@GetMapping("/{projectId}/issues")
	@Operation(summary = "Get issues by project ID", description = "Retrieve all issues within a specific project using inter-service communication. Validates project existence and handles projects with no issues.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved issues (may be empty list if no issues)",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = IssueDto.class))),
			@ApiResponse(responseCode = "404", description = "Project not found",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Error retrieving issues",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> getIssuesByProjectId(
			@Parameter(description = "ID of the project", required = true)
			@PathVariable int projectId) {
		logger.info("Request received to get issues for project ID: {}", projectId);
		// First verify the project exists
		Optional<Project> project = projectService.getProjectById(projectId);
		if (project.isEmpty()) {
			logger.warn("Project not found with ID: {}", projectId);
			throw new ProjectNotFoundException("Project not found with ID: " + projectId);
		}
		
		logger.debug("Fetching issues from issue-service for project ID: {}", projectId);
		// Fetch issues from issue-service using Feign client
		List<IssueDto> issues = issueClient.getIssuesByProjectId(projectId);
		
		// Handle case where project has no issues (return empty list with 200)
		return ResponseEntity.ok(issues != null ? issues : List.of());
	}

	// Retrieve issues within a specific project by project name - Inter service communication
	@GetMapping("/projectName/{projectName}/issues")
	@Operation(summary = "Get issues by project name", description = "Retrieve all issues from all projects with the given name using inter-service communication. Project name search is case-insensitive. Since project names are not unique, this returns issues from all matching projects. Validates project existence and handles projects with no issues.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved issues from all matching projects (may be empty list if no issues)",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = IssueDto.class))),
			@ApiResponse(responseCode = "404", description = "No projects found with given name",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Error retrieving issues",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> getIssuesByProjectName(
			@Parameter(description = "Name of the project (case-insensitive, may match multiple projects)", required = true)
			@PathVariable String projectName) {
		// Find all projects with the given name (case-insensitive)
		List<Project> projects = projectService.getProjectByName(projectName);
		if (projects == null || projects.isEmpty()) {
			throw new ProjectNotFoundException("No projects found with name: " + projectName);
		}
		
		// Collect issues from all matching projects
		List<IssueDto> allIssues = new java.util.ArrayList<>();
		for (Project project : projects) {
			List<IssueDto> projectIssues = issueClient.getIssuesByProjectId(project.getId());
			if (projectIssues != null && !projectIssues.isEmpty()) {
				allIssues.addAll(projectIssues);
			}
		}
		
		return ResponseEntity.ok(allIssues);
	}

	@GetMapping("/owner/{ownerId}")
	@Operation(summary = "Get projects by owner ID", 
		description = "Retrieve all projects owned by a specific user. Validates that the owner exists in user-service and has project owner role (role=0).")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved projects (may be empty list if owner has no projects)",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = Project.class))),
			@ApiResponse(responseCode = "400", description = "Invalid owner ID or owner is not a project owner",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "404", description = "Owner not found",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "503", description = "User service unavailable",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Error retrieving projects",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> getProjectByOwnerId(
			@Parameter(description = "ID of the project owner (must have role=0)", required = true)
			@PathVariable int ownerId) {
		List<Project> projects = projectService.getProjectByOwnerId(ownerId);
		return ResponseEntity.ok(projects != null ? projects : List.of());
	}

	@GetMapping("/{projectId}")
	@Operation(summary = "Get project by ID", description = "Retrieve a specific project by its ID")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved project",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = Project.class))),
			@ApiResponse(responseCode = "404", description = "Project not found",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Internal server error",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> getProjectById(
			@Parameter(description = "ID of the project to retrieve", required = true)
			@PathVariable int projectId) {
		Optional<Project> project = projectService.getProjectById(projectId);
		if (project.isEmpty()) {
			throw new ProjectNotFoundException("Project not found with ID: " + projectId);
		}
		return ResponseEntity.ok(project.get());
	}

	@PutMapping("/{projectId}")
	@Operation(summary = "Update a project", 
		description = "Update an existing project by its ID. Validates that the project owner exists in user-service and has project owner role (role=0). Start and end dates are optional, but if both are provided, start date cannot be after end date.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Project successfully updated",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = Project.class))),
			@ApiResponse(responseCode = "400", description = "Invalid date range or invalid project owner role",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "404", description = "Project or project owner not found",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "503", description = "User service unavailable",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Error updating project",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> updateProduct(
			@Parameter(description = "ID of the project to update", required = true)
			@PathVariable int projectId,
			@Parameter(description = "Updated project object. Must contain valid projectOwner ID with role=0. Start and end dates are optional but start date cannot be after end date", required = true)
			@RequestBody Project project) {
		Project updatedProject = projectService.updateProject(projectId, project);
		return ResponseEntity.ok(updatedProject);
	}

	@DeleteMapping("/{projectId}")
	@Operation(summary = "Delete a project", description = "Delete a project by its ID. Validates that the project exists before deletion.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Project successfully deleted",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "404", description = "Project not found",
					content = @Content(mediaType = "text/plain")),
			@ApiResponse(responseCode = "500", description = "Error deleting project",
					content = @Content(mediaType = "text/plain"))
	})
	public ResponseEntity<?> deleteProject(
			@Parameter(description = "ID of the project to delete", required = true)
			@PathVariable int projectId) {
		projectService.deleteProject(projectId);
		return ResponseEntity.ok("Project with ID " + projectId + " deleted successfully");
	}

}

package com.deloitte.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.deloitte.client.IssueClient;
import com.deloitte.dto.UserDto;
import com.deloitte.entity.Project;
import com.deloitte.exception.InvalidDateException;
import com.deloitte.exception.ProjectNotFoundException;
import com.deloitte.exception.ServiceCommunicationException;
import com.deloitte.exception.UserNotFoundException;
import com.deloitte.repository.ProjectRepository;

// Service layer for project operations
@Service
public class ProjectService implements IProjectService {

	private static final Logger logger = LoggerFactory.getLogger(ProjectService.class);

	@Autowired
	private ProjectRepository projectRepository;

	@Autowired
	private RestTemplate restTemplate; // For calling user-service
	
	@Autowired
	private IssueClient issueClient; // For calling issue-service

	// Get all projects
	@Override
	public List<Project> getAllProjects() {
		logger.debug("Fetching all projects from database");
		return projectRepository.findAll();
	}

	// Create new project with validation
	@Override
	public Project addProject(Project project) {
		logger.debug("Adding new project: {}", project.getProjectName());
		// Check if projectOwner is provided (not 0)
		if (project.getProjectOwner() <= 0) {
			logger.warn("Invalid project owner ID: {}", project.getProjectOwner());
			throw new IllegalArgumentException("Project owner ID is required and must be greater than 0");
		}
		// Validate dates
		validateDates(project);
		// Validate that the project owner exists
		validateProjectOwner(project.getProjectOwner());
		Project savedProject = projectRepository.save(project);
		logger.info("Project successfully created with ID: {}", savedProject.getId());
		return savedProject;
	}

	// Check start date is not after end date
	private void validateDates(Project project) {
		// Dates are optional, only validate if both are provided
		if (project.getStartDate() != null && project.getEndDate() != null) {
			if (project.getStartDate().isAfter(project.getEndDate())) {
				throw new InvalidDateException("Start date cannot be after end date");
			}
		}
	}

	// Validate project owner exists and has role=0
	private void validateProjectOwner(int ownerId) {
		logger.debug("Validating project owner with ID: {}", ownerId);
		try {
			// Call user-service to check owner
			String userServiceUrl = "http://user-service/users/" + ownerId;
			UserDto user = restTemplate.getForObject(userServiceUrl, UserDto.class);
			
			if (user == null) {
				logger.warn("User not found with ID: {}", ownerId);
				throw new UserNotFoundException("User with ID " + ownerId + " not found");
			}
			
			// Validate that the user has project owner role (role = 0)
			if (user.getRole() != 0) {
				logger.warn("User ID {} has invalid role {} for project owner", ownerId, user.getRole());
				throw new IllegalArgumentException("User with ID " + ownerId + " is not a project owner (role must be 0). This user is an assignee.");
			}
			logger.debug("Project owner validated successfully: {}", ownerId);
		} catch (HttpClientErrorException.NotFound e) {
			logger.warn("User not found with ID: {}", ownerId);
			throw new UserNotFoundException("User with ID " + ownerId + " not found");
		} catch (Exception e) {
			if (e instanceof UserNotFoundException || e instanceof IllegalArgumentException) {
				throw e;
			}
			logger.error("Error communicating with user-service: {}", e.getMessage());
			throw new ServiceCommunicationException("Error communicating with user-service: " + e.getMessage(), e);
		}
	}

	// Get project by ID
	@Override
	public Optional<Project> getProjectById(int projectId) {
		return projectRepository.findById(projectId);
	}

	// Update existing project with validation
	@Override
	public Project updateProject(int projectId, Project project) {
		Project projectToUpdate = projectRepository.findById(projectId).orElseThrow(
				() -> new ProjectNotFoundException("Project not found with ID: " + projectId));

		// Validate projectOwner if it's being changed
		if (project.getProjectOwner() <= 0) {
			throw new IllegalArgumentException("Project owner ID is required and must be greater than 0");
		}
		
		// Validate that the project owner exists and has correct role
		validateProjectOwner(project.getProjectOwner());
		
		// Validate dates
		validateDates(project);

		// Update fields
		projectToUpdate.setProjectName(project.getProjectName());
		projectToUpdate.setProjectOwner(project.getProjectOwner());
		projectToUpdate.setStartDate(project.getStartDate());
		projectToUpdate.setEndDate(project.getEndDate());

		return projectRepository.save(projectToUpdate);

	}

	// Delete project by ID
	@Override
	public void deleteProject(int projectId) {
		// Verify project exists
		Project project = projectRepository.findById(projectId).orElseThrow(
				() -> new ProjectNotFoundException("Project not found with ID: " + projectId));
		
		// Delete all related issues first (cascading delete)
		try {
			logger.info("Deleting all issues for project ID: {}", projectId);
			issueClient.deleteIssuesByProjectId(projectId);
		} catch (Exception e) {
			logger.warn("Failed to delete issues for project {}: {}", projectId, e.getMessage());
			// Continue with project deletion even if issue deletion fails
		}
		
		// Delete the project
		projectRepository.deleteById(projectId);
		logger.info("Project ID {} deleted successfully", projectId);
	}

	// Get all projects by owner ID (validates owner exists and has role=0)
	@Override
	public List<Project> getProjectByOwnerId(int ownerId) {
		// Validate ownerId
		if (ownerId <= 0) {
			throw new IllegalArgumentException("Owner ID must be greater than 0");
		}
		
		// Validate that the owner exists and has project owner role
		validateProjectOwner(ownerId);
		
		return projectRepository.findByProjectOwner(ownerId);
	}

	// Get projects by name (case-insensitive, not unique)
	@Override
	public List<Project> getProjectByName(String projectName) {
		return projectRepository.findByProjectNameIgnoreCase(projectName);
	}

}

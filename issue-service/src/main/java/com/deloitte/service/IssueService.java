package com.deloitte.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.deloitte.client.ProjectClient;
import com.deloitte.client.UserClient;
import com.deloitte.dto.ProjectDto;
import com.deloitte.dto.UserDto;
import com.deloitte.entity.Issue;
import com.deloitte.exception.InvalidRoleException;
import com.deloitte.exception.ResourceNotFoundException;
import com.deloitte.exception.ServiceUnavailableException;
import com.deloitte.repository.IssueRepository;

import feign.FeignException;

// Service layer for issue operations with external service validation
@Service
public class IssueService implements IIssueService {

	private static final Logger logger = LoggerFactory.getLogger(IssueService.class);

	@Autowired
	IssueRepository issueRepository;

	@Autowired
	ProjectClient projectClient; // Feign client for project-service
	
	@Autowired
	UserClient userClient; // Feign client for user-service

	// Get all issues
	public List<Issue> getAllIssues() {
		logger.debug("Fetching all issues from database");
		return issueRepository.findAll();
	}

	// Create new issue with validation
	@Override
	public Issue addIssue(Issue issue) {
		logger.debug("Adding new issue: {}", issue.getSummary());
		// Validate assignee exists and has role=1
		try {
			logger.debug("Validating assignee with ID: {}", issue.getAssignee());
			UserDto assignee = userClient.getUserById(issue.getAssignee());
			if (assignee == null) {
				logger.warn("Assignee not found with ID: {}", issue.getAssignee());
				throw new ResourceNotFoundException("Assignee not found with ID: " + issue.getAssignee());
			}
			if (assignee.getRole() != 1) {
				logger.warn("User ID {} has invalid role {} for assignee", issue.getAssignee(), assignee.getRole());
				throw new InvalidRoleException("User with ID " + issue.getAssignee() + " is not an assignee");
			}
		} catch (FeignException.NotFound e) {
			logger.warn("Assignee not found with ID: {}", issue.getAssignee());
			throw new ResourceNotFoundException("Assignee not found with ID: " + issue.getAssignee());
		} catch (FeignException e) {
			logger.error("User service unavailable: {}", e.getMessage());
			throw new ServiceUnavailableException("User service unavailable");
		}
		
		// Validate project exists in project-service
		try {
			logger.debug("Validating project with ID: {}", issue.getProject());
			ResponseEntity<?> projectResponse = projectClient.getProjectById(issue.getProject());
			if (projectResponse.getStatusCode() != HttpStatus.OK) {
				logger.warn("Project not found with ID: {}", issue.getProject());
				throw new ResourceNotFoundException("Project not found with ID: " + issue.getProject());
			}
		} catch (FeignException.NotFound e) {
			logger.warn("Project not found with ID: {}", issue.getProject());
			throw new ResourceNotFoundException("Project not found with ID: " + issue.getProject());
		} catch (FeignException e) {
			logger.error("Project service unavailable: {}", e.getMessage());
			throw new ServiceUnavailableException("Project service unavailable");
		}
		
		// Validate creator exists in user-service
		try {
			logger.debug("Validating creator with ID: {}", issue.getCreatedBy());
			UserDto creator = userClient.getUserById(issue.getCreatedBy());
			if (creator == null) {
				logger.warn("Creator user not found with ID: {}", issue.getCreatedBy());
				throw new ResourceNotFoundException("Creator user not found with ID: " + issue.getCreatedBy());
			}
		} catch (FeignException.NotFound e) {
			logger.warn("Creator user not found with ID: {}", issue.getCreatedBy());
			throw new ResourceNotFoundException("Creator user not found with ID: " + issue.getCreatedBy());
		} catch (FeignException e) {
			logger.error("User service unavailable: {}", e.getMessage());
			throw new ServiceUnavailableException("User service unavailable");
		}
		
		// Set timestamps for new issue
		issue.setCreatedOn(java.time.LocalDate.now());
		issue.setLastUpdated(java.time.LocalDate.now());

		Issue savedIssue = issueRepository.save(issue);
		logger.info("Issue successfully created with ID: {}", savedIssue.getId());
		return savedIssue;
	}

	// Get issue by ID
	@Override
	public Optional<Issue> getIssueById(int issueId) {
		logger.debug("Fetching issue with ID: {}", issueId);
		return issueRepository.findById(issueId);
	}

	// Update existing issue with validation
	@Override
	public Optional<Issue> updateIssue(int issueId, Issue issue) {
		logger.debug("Updating issue with ID: {}", issueId);
		Optional<Issue> existingIssue = issueRepository.findById(issueId);
		
		if (existingIssue.isEmpty()) {
			logger.warn("Issue not found with ID: {}", issueId);
			return Optional.empty();
		}
		
		// Validate assignee exists and has role=1
		try {
			UserDto assignee = userClient.getUserById(issue.getAssignee());
			if (assignee == null) {
				throw new ResourceNotFoundException("Assignee not found with ID: " + issue.getAssignee());
			}
			if (assignee.getRole() != 1) {
				throw new InvalidRoleException("User with ID " + issue.getAssignee() + " is not an assignee");
			}
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Assignee not found with ID: " + issue.getAssignee());
		} catch (FeignException e) {
			throw new ServiceUnavailableException("User service unavailable");
		}
		
		// Validate project exists in project-service
		try {
			ResponseEntity<?> projectResponse = projectClient.getProjectById(issue.getProject());
			if (projectResponse.getStatusCode() != HttpStatus.OK) {
				throw new ResourceNotFoundException("Project not found with ID: " + issue.getProject());
			}
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Project not found with ID: " + issue.getProject());
		} catch (FeignException e) {
			throw new ServiceUnavailableException("Project service unavailable");
		}
		
		// Validate creator exists in user-service
		try {
			UserDto creator = userClient.getUserById(issue.getCreatedBy());
			if (creator == null) {
				throw new ResourceNotFoundException("Creator user not found with ID: " + issue.getCreatedBy());
			}
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Creator user not found with ID: " + issue.getCreatedBy());
		} catch (FeignException e) {
			throw new ServiceUnavailableException("User service unavailable");
		}
		
		Issue issueToUpdate = existingIssue.get();

		// Update all fields
		issueToUpdate.setAssignee(issue.getAssignee());
		issueToUpdate.setProject(issue.getProject());
		issueToUpdate.setDescription(issue.getDescription());
		issueToUpdate.setSummary(issue.getSummary());
		issueToUpdate.setPriority(issue.getPriority());
		issueToUpdate.setStatus(issue.getStatus());
		issueToUpdate.setCreatedBy(issue.getCreatedBy());
		issueToUpdate.setSprint(issue.getSprint());
		issueToUpdate.setStoryPoint(issue.getStoryPoint());
		issueToUpdate.setTags(issue.getTags());
		issueToUpdate.setType(issue.getType());
		issueToUpdate.setLastUpdated(java.time.LocalDate.now());

		Issue updatedIssue = issueRepository.save(issueToUpdate);
		logger.info("Issue successfully updated with ID: {}", updatedIssue.getId());
		return Optional.of(updatedIssue);
	}

	// Get all issues for a project (validates project exists)
	@Override
	public List<Issue> getIssuesByProjectId(int projectId) {
		logger.debug("Fetching issues for project ID: {}", projectId);
		// Validate project exists
		try {
			logger.debug("Validating project with ID: {}", projectId);
			ResponseEntity<?> projectResponse = projectClient.getProjectById(projectId);
			if (projectResponse.getStatusCode() != HttpStatus.OK) {
				logger.warn("Project not found with ID: {}", projectId);
				throw new ResourceNotFoundException("Project not found with ID: " + projectId);
			}
		} catch (FeignException.NotFound e) {
			logger.warn("Project not found with ID: {}", projectId);
			throw new ResourceNotFoundException("Project not found with ID: " + projectId);
		} catch (FeignException e) {
			logger.error("Project service unavailable: {}", e.getMessage());
			throw new ServiceUnavailableException("Project service unavailable");
		}
		
		return issueRepository.findByProject(projectId);
	}

	// Get issues from projects owned by a user (validates owner exists and has role=0)
	@Override
	public List<Issue> getIssuesByOwnerId(int ownerId) {
		logger.debug("Fetching issues for owner ID: {}", ownerId);
		// Validate owner exists
		UserDto owner = null;
		try {
			logger.debug("Validating owner with ID: {}", ownerId);
			owner = userClient.getUserById(ownerId);
			if (owner == null) {
				logger.warn("Owner not found with ID: {}", ownerId);
				throw new ResourceNotFoundException("Owner not found with ID: " + ownerId);
			}
		} catch (FeignException.NotFound e) {
			logger.warn("Owner not found with ID: {}", ownerId);
			throw new ResourceNotFoundException("Owner not found with ID: " + ownerId);
		} catch (FeignException e) {
			logger.error("User service unavailable: {}", e.getMessage());
			throw new ServiceUnavailableException("User service unavailable");
		}
		
		// Check if user has project owner role (role = 0)
		if (owner.getRole() != 0) {
			logger.warn("User ID {} has invalid role {} for project owner", ownerId, owner.getRole());
			throw new InvalidRoleException("User with ID " + ownerId + " is not a project owner. Only users with project owner role can be queried.");
		}
		
		logger.debug("Fetching projects for owner ID: {}", ownerId);
		// Get all projects owned by the ownerId from project-service
		List<ProjectDto> projects = projectClient.getProjectByOwnerId(ownerId);

		// Extract project IDs
		List<Integer> projectIds = projects.stream().map(ProjectDto::getId).toList();

		// Return issues for those projects
		if (projectIds.isEmpty()) {
			return List.of();
		}
		return issueRepository.findByProjectIn(projectIds);
	}

	// Get issues assigned to a user (validates assignee exists and has role=1)
	@Override
	public List<Issue> getIssuesByAssigneeId(int assigneeId) {
		logger.debug("Fetching issues for assignee ID: {}", assigneeId);
		// Validate assignee exists
		UserDto assignee = null;
		try {
			logger.debug("Validating assignee with ID: {}", assigneeId);
			assignee = userClient.getUserById(assigneeId);
			if (assignee == null) {
				logger.warn("Assignee not found with ID: {}", assigneeId);
				throw new ResourceNotFoundException("Assignee not found with ID: " + assigneeId);
			}
		} catch (FeignException.NotFound e) {
			logger.warn("Assignee not found with ID: {}", assigneeId);
			throw new ResourceNotFoundException("Assignee not found with ID: " + assigneeId);
		} catch (FeignException e) {
			logger.error("User service unavailable: {}", e.getMessage());
			throw new ServiceUnavailableException("User service unavailable");
		}
		
		// Check if user has assignee role (role = 1)
		if (assignee.getRole() != 1) {
			logger.warn("User ID {} has invalid role {} for assignee", assigneeId, assignee.getRole());
			throw new InvalidRoleException("User with ID " + assigneeId + " is not an assignee. Only users with assignee role can be queried.");
		}
		
		return issueRepository.findByAssignee(assigneeId);
	}
	
	// Delete all issues by project ID (for cascading delete)
	@Override
	@Transactional
	public void deleteIssuesByProjectId(int projectId) {
		logger.info("Deleting all issues for project ID: {}", projectId);
		issueRepository.deleteByProject(projectId);
		logger.info("Successfully deleted all issues for project ID: {}", projectId);
	}

}

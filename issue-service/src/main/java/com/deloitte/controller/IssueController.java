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

import com.deloitte.entity.Issue;
import com.deloitte.exception.ResourceNotFoundException;
import com.deloitte.service.IssueService;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// REST controller for issue tracking and management
@RestController
@RequestMapping("/issues")
@Tag(name = "Issue Management", description = "APIs for managing issues and tracking")
public class IssueController {

	private static final Logger logger = LoggerFactory.getLogger(IssueController.class);

	@Autowired
	IssueService issueService;

	@GetMapping("")
	@Operation(summary = "Get all issues", description = "Retrieve a list of all issues in the system")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved list of issues", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Issue.class))),
			@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json")) })
	public ResponseEntity<?> getAllIssues() {
		logger.info("Request received to get all issues");
		List<Issue> issues = issueService.getAllIssues();
		logger.info("Successfully retrieved {} issues", issues.size());
		return ResponseEntity.ok(issues);
	}

	@PostMapping("")
	@Operation(summary = "Create a new issue", description = "Add a new issue to the tracking system. Validates that assignee, project, and creator exist.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "Issue successfully created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Issue.class))),
			@ApiResponse(responseCode = "404", description = "Assignee, project, or creator not found", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "503", description = "User or Project service unavailable", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "500", description = "Error creating issue", content = @Content(mediaType = "application/json")) })
	public ResponseEntity<?> addProject(
			@Parameter(description = "Issue object to be created", required = true) @RequestBody Issue issue) {
		logger.info("Request received to create new issue: {}", issue.getSummary());
		Issue createdIssue = issueService.addIssue(issue);
		logger.info("Issue successfully created with ID: {}", createdIssue.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(createdIssue);
	}

	@GetMapping("/{issueId}")
	@Operation(summary = "Get issue by ID", description = "Retrieve a specific issue by its ID")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Issue found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Issue.class))),
			@ApiResponse(responseCode = "404", description = "Issue not found", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json")) })
	public ResponseEntity<?> getIssueByIssueId(
			@Parameter(description = "ID of the issue to retrieve", required = true) @PathVariable int issueId) {
		logger.info("Request received to get issue with ID: {}", issueId);
		Optional<Issue> issue = issueService.getIssueById(issueId);
		if (issue.isEmpty()) {
			logger.warn("Issue not found with ID: {}", issueId);
		}
		return ResponseEntity
				.ok(issue.orElseThrow(() -> new ResourceNotFoundException("Issue not found with ID: " + issueId)));
	}

	@PutMapping("/{issueId}")
	@Operation(summary = "Update an issue", description = "Update an existing issue by its ID. Validates that assignee, project, and creator exist.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Issue successfully updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Issue.class))),
			@ApiResponse(responseCode = "404", description = "Issue, assignee, project, or creator not found", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "503", description = "User or Project service unavailable", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "500", description = "Error updating issue", content = @Content(mediaType = "application/json")) })
	public ResponseEntity<?> updateIssue(
			@Parameter(description = "ID of the issue to update", required = true) @PathVariable int issueId,
			@Parameter(description = "Updated issue object", required = true) @RequestBody Issue issue) {
		logger.info("Request received to update issue with ID: {}", issueId);
		Optional<Issue> updatedIssue = issueService.updateIssue(issueId, issue);
		if (updatedIssue.isPresent()) {
			logger.info("Issue successfully updated with ID: {}", issueId);
		} else {
			logger.warn("Issue not found with ID: {}", issueId);
		}
		return ResponseEntity.ok(
				updatedIssue.orElseThrow(() -> new ResourceNotFoundException("Issue not found with ID: " + issueId)));
	}

	@GetMapping("/owner/{ownerId}")
	@Operation(summary = "Get issues by project owner ID", description = "Retrieve all issues from projects owned by a specific user. Validates that the owner exists and has project owner role (role=0).")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved issues (may be empty list if owner has no projects or projects have no issues)", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Issue.class))),
			@ApiResponse(responseCode = "400", description = "User is not a project owner", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "404", description = "Owner not found", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "503", description = "User service unavailable", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "500", description = "Error retrieving issues", content = @Content(mediaType = "application/json")) })
	public ResponseEntity<?> getIssuesByOwnerId(
			@Parameter(description = "ID of the project owner", required = true) @PathVariable int ownerId) {
		logger.info("Request received to get issues for owner ID: {}", ownerId);
		List<Issue> issues = issueService.getIssuesByOwnerId(ownerId);
		logger.info("Successfully retrieved {} issues for owner ID: {}", issues.size(), ownerId);
		return ResponseEntity.ok(issues);
	}

	@GetMapping("/project/{projectId}")
	@Operation(summary = "Get issues by project ID", description = "Retrieve all issues associated with a specific project. Validates that the project exists.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved issues (may be empty list if project has no issues)", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Issue.class))),
			@ApiResponse(responseCode = "404", description = "Project not found", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "503", description = "Project service unavailable", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "500", description = "Error retrieving issues", content = @Content(mediaType = "application/json")) })
	public ResponseEntity<?> getIssuesByProjectId(
			@Parameter(description = "ID of the project", required = true) @PathVariable int projectId) {
		logger.info("Request received to get issues for project ID: {}", projectId);
		List<Issue> issues = issueService.getIssuesByProjectId(projectId);
		logger.info("Successfully retrieved {} issues for project ID: {}", issues.size(), projectId);
		return ResponseEntity.ok(issues);
	}

	@GetMapping("/assignee/{assigneeId}")
	@Operation(summary = "Get issues by assignee ID", description = "Retrieve all issues assigned to a specific user. Validates that the assignee exists and has assignee role (role=1).")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved issues (may be empty list if assignee has no issues)", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Issue.class))),
			@ApiResponse(responseCode = "400", description = "User is not an assignee", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "404", description = "Assignee not found", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "503", description = "User service unavailable", content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "500", description = "Error retrieving issues", content = @Content(mediaType = "application/json")) })
	public ResponseEntity<?> getIssuesByAssigneeId(
			@Parameter(description = "ID of the assignee", required = true) @PathVariable int assigneeId) {
		logger.info("Request received to get issues for assignee ID: {}", assigneeId);
		List<Issue> issues = issueService.getIssuesByAssigneeId(assigneeId);
		logger.info("Successfully retrieved {} issues for assignee ID: {}", issues.size(), assigneeId);
		return ResponseEntity.ok(issues);
	}
	
	@DeleteMapping("/project/{projectId}")
	@Hidden // Hidden from Swagger documentation - internal use only
	public ResponseEntity<?> deleteIssuesByProjectId(
			@Parameter(description = "ID of the project", required = true) @PathVariable int projectId) {
		logger.info("Request received to delete all issues for project ID: {}", projectId);
		issueService.deleteIssuesByProjectId(projectId);
		return ResponseEntity.ok("All issues for project " + projectId + " deleted successfully");
	}

}

package com.deloitte.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

// Issue entity for tracking tasks/bugs/features
@Entity
@Table(name = "issue")
public class Issue {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	// Reference to user ID with role=1 (assignee)
	@NotNull(message = "Assignee ID is required")
	@Column(nullable = false)
	private int assignee;

	// Auto-set timestamps
	private LocalDate createdOn;
	private LocalDate lastUpdated;

	// Reference to project ID
	@NotNull(message = "Project ID is required")
	@Column(nullable = false)
	private int project;

	private String description;
	private String summary;

	// Priority: LOW, MEDIUM, HIGH, CRITICAL
	@Enumerated(EnumType.STRING)
	private Priority priority;

	// Status: OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED
	@Enumerated(EnumType.STRING)
	private Status status;

	// Reference to creator user ID
	@NotNull(message = "Creator ID is required")
	@Column(nullable = false)
	private int createdBy;

	private String sprint;

	// Effort estimation
	@NotNull(message = "Story Point is required")
	@Column(nullable = false)
	private int storyPoint;

	private String tags;

	// Type: BUG, FEATURE, TASK, STORY, EPIC
	@Enumerated(EnumType.STRING)
	private Type type;

	// Enum definitions
	public enum Priority {
		LOW, MEDIUM, HIGH, CRITICAL
	}

	public enum Status {
		OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED
	}

	public enum Type {
		BUG, FEATURE
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getAssignee() {
		return assignee;
	}

	public void setAssignee(int assignee) {
		this.assignee = assignee;
	}

	public LocalDate getCreatedOn() {
		return createdOn;
	}

	public void setCreatedOn(LocalDate createdOn) {
		this.createdOn = createdOn;
	}

	public LocalDate getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(LocalDate lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

	public int getProject() {
		return project;
	}

	public void setProject(int project) {
		this.project = project;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public Priority getPriority() {
		return priority;
	}

	public void setPriority(Priority priority) {
		this.priority = priority;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public int getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(int createdBy) {
		this.createdBy = createdBy;
	}

	public String getSprint() {
		return sprint;
	}

	public void setSprint(String sprint) {
		this.sprint = sprint;
	}

	public int getStoryPoint() {
		return storyPoint;
	}

	public void setStoryPoint(int storyPoint) {
		this.storyPoint = storyPoint;
	}

	public String getTags() {
		return tags;
	}

	public void setTags(String tags) {
		this.tags = tags;
	}

	public Type getType() {
		return type;
	}

	public void setType(Type type) {
		this.type = type;
	}

}

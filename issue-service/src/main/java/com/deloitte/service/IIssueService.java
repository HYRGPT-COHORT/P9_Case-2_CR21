package com.deloitte.service;

import java.util.List;
import java.util.Optional;

import com.deloitte.entity.Issue;

public interface IIssueService {
	public List<Issue> getAllIssues();

	public Issue addIssue(Issue issue);

	public Optional<Issue> getIssueById(int issueId);

	public Optional<Issue> updateIssue(int issueId, Issue issue);

	public List<Issue> getIssuesByProjectId(int projectId);

	public List<Issue> getIssuesByOwnerId(int ownerId);
	
	public List<Issue> getIssuesByAssigneeId(int assigneeId);
	
	public void deleteIssuesByProjectId(int projectId);
}

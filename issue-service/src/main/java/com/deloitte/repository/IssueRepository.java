package com.deloitte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.entity.Issue;

// Repository for Issue entity with custom query methods
@Repository
public interface IssueRepository extends JpaRepository<Issue, Integer> {
	
	// Find issues by project ID
	List<Issue> findByProject(int projectId);
	
	// Find issues by assignee ID
	List<Issue> findByAssignee(int assignee);
	
	// Find issues by list of project IDs
	List<Issue> findByProjectIn(List<Integer> projectIds);
	
	// Delete all issues by project ID
	void deleteByProject(int projectId);

}

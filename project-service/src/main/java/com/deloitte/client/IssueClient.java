package com.deloitte.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.dto.IssueDto;

// Feign client to communicate with issue-service
@FeignClient(name = "issue-service", url = "http://localhost:8083")
public interface IssueClient {

	// Get issues by project ID
	@GetMapping("/issues/project/{projectId}")
	List<IssueDto> getIssuesByProjectId(@PathVariable("projectId") int projectId);
	
	// Delete all issues by project ID
	@DeleteMapping("/issues/project/{projectId}")
	void deleteIssuesByProjectId(@PathVariable("projectId") int projectId);

}

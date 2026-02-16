package com.deloitte.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.dto.IssueDto;

// Feign client to communicate with issue-service
@FeignClient(name = "issue-service", url = "http://localhost:8083/issues")
public interface IssueFeign {
	// Get issues assigned to a user
	@GetMapping("/assignee/{assigneeId}")
	public List<IssueDto> getIssuesByAssigneeId(@PathVariable int assigneeId);
}

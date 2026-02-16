package com.deloitte.service;

import java.util.List;
import java.util.Optional;

import com.deloitte.entity.Project;

public interface IProjectService {
	public List<Project> getAllProjects();

	public Project addProject(Project project);

	public Optional<Project> getProjectById(int projectId);

	public Project updateProject(int projectId, Project project);

	public void deleteProject(int projectId);

	public List<Project> getProjectByOwnerId(int ownerId);
	
	public List<Project> getProjectByName(String projectName);
}

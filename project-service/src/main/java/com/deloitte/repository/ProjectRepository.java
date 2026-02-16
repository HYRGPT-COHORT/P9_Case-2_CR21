package com.deloitte.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.entity.Project;

// Repository for Project entity with custom query methods
@Repository
public interface ProjectRepository extends JpaRepository<Project, Integer> {

	// Find projects by owner ID
	List<Project> findByProjectOwner(int ownerId);
	
	// Find projects by name (case-insensitive)
	List<Project> findByProjectNameIgnoreCase(String projectName);

}

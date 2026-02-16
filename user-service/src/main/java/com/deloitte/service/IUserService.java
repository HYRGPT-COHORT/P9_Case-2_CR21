package com.deloitte.service;

import java.util.List;
import java.util.Optional;

import com.deloitte.dto.IssueDto;
import com.deloitte.entity.User;

public interface IUserService {
	public List<User> getAllUsers();

	public User registerUser(User user);

	public User validateUser(String email, String password);

	public Optional<User> getUserById(int userId);

	public List<IssueDto> getIssuesByUserId(int userId);

	public List<IssueDto> getIssuesByUsername(String username);
}

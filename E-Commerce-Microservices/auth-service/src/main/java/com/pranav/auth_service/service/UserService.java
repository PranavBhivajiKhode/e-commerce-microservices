package com.pranav.auth_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.pranav.auth_service.dto.response.MeResponse;
import com.pranav.auth_service.entity.User;
import com.pranav.auth_service.exception.ResourceNotFoundException;
import com.pranav.auth_service.repository.UserRepository;

@Service
public class UserService {
	
	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		super();
		this.userRepository = userRepository;
	}
	
	public Boolean existsByUserId(Long userId) {
		return userRepository.existsById(userId);
	}

	public List<User> getVerifiedUsers() {
		return userRepository.findVerifiedUsers();
	}

	public MeResponse getCurrentUser(String userId) {
		Optional<User> user = userRepository.findById(Long.valueOf(userId));
		if(user == null) {
			throw new ResourceNotFoundException("User with id " + " does not exists");
		}
		
		User user1 = user.get();
		
		MeResponse response = new MeResponse(user1.getName(), user1.getEmail(), user1.getRole().toString());
		
		return response;
	}
}

package com.pranav.user_service.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pranav.user_service.dto.request.MeResponse;
import com.pranav.user_service.dto.request.UserProfileRequest;
import com.pranav.user_service.dto.response.UserProfileResponse;
import com.pranav.user_service.entity.UserProfile;
import com.pranav.user_service.repository.UserProfileRepository;

@Service
public class UserService {

	private final UserProfileRepository userProfileRepository;

	public UserService(UserProfileRepository userProfileRepository) {
		this.userProfileRepository = userProfileRepository;
	}

	@Transactional
	public UserProfileResponse createUserProfile(UserProfileRequest request) {

		UserProfile profile = new UserProfile();

		profile.setUserCredentialId(request.getUserCredentialId());
		profile.setFirstName(request.getFirstName());
		profile.setLastName(request.getLastName());
		profile.setPhone(request.getPhone());
		profile.setGender(request.getGender());
		profile.setEmail(request.getEmail());

		UserProfile savedProfile = userProfileRepository.save(profile);

		return mapToResponse(savedProfile);
	}

	private UserProfileResponse mapToResponse(UserProfile profile) {
		return new UserProfileResponse(profile.getUserCredentialId(), profile.getFirstName(), profile.getLastName(),
				profile.getPhone(), profile.getGender(), profile.getProfilePictureUrl(), profile.getEmail());
	}

	public MeResponse getUserDetails(UUID userId, String role) {
		UserProfile userProfile = userProfileRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("User not found"));

		return new MeResponse(userProfile.getFirstName(), userProfile.getEmail(), role);
	}
}

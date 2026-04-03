package com.pranav.user_service.dto.response;

import java.util.UUID;

public class UserProfileResponse {

	private UUID userCredentialId;
	private String firstName;
	private String lastName;
	private String phone;
	private String gender;
	private String profilePictureUrl;
	private String email;

	public UserProfileResponse(UUID userCredentialId, String firstName, String lastName, String phone, String gender,
			String profilePictureUrl, String email) {

		this.userCredentialId = userCredentialId;
		this.firstName = firstName;
		this.lastName = lastName;
		this.phone = phone;
		this.gender = gender;
		this.profilePictureUrl = profilePictureUrl;
		this.email = email;
	}

	public UUID getUserCredentialId() {
		return userCredentialId;
	}

	public void setUserCredentialId(UUID userCredentialId) {
		this.userCredentialId = userCredentialId;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getProfilePictureUrl() {
		return profilePictureUrl;
	}

	public void setProfilePictureUrl(String profilePictureUrl) {
		this.profilePictureUrl = profilePictureUrl;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

}

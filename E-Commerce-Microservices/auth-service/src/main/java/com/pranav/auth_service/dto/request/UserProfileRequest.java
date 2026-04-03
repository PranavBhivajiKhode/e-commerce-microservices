package com.pranav.auth_service.dto.request;

import java.util.UUID;

public class UserProfileRequest {

	private UUID userCredentialId;

	private String firstName;

	private String lastName;

	private String email;

	private String phone;

	private String gender;

	public UserProfileRequest(UUID userCredentialId, String firstName, String lastName, String email, String phone,
			String gender) {
		super();
		this.userCredentialId = userCredentialId;
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.phone = phone;
		this.gender = gender;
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

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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

}

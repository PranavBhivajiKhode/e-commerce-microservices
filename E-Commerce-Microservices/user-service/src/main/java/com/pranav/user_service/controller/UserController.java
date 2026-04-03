package com.pranav.user_service.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pranav.user_service.dto.request.MeResponse;
import com.pranav.user_service.dto.request.UserProfileRequest;
import com.pranav.user_service.dto.response.UserProfileResponse;
import com.pranav.user_service.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/profile")
    public ResponseEntity<UserProfileResponse> createUserProfile(
            @Valid @RequestBody UserProfileRequest request) {

        UserProfileResponse response = userService.createUserProfile(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/me")
	public MeResponse me(@RequestHeader("X-User-Id") String userId, @RequestHeader("X-User-Role") String role) {
    	return userService.getUserDetails(UUID.fromString(userId), role);
	}
}


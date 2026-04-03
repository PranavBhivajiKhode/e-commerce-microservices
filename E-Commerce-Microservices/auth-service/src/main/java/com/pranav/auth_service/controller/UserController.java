package com.pranav.auth_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pranav.auth_service.dto.response.MeResponse;
import com.pranav.auth_service.entity.User;
import com.pranav.auth_service.service.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		super();
		this.userService = userService;
	}

	@GetMapping("/exists")
	public Boolean existsById(@RequestParam("userId") Long userId) {
		return userService.existsByUserId(userId);
	}

	@GetMapping("/verified-users")
	public List<User> fetchVerifiedUsers() {
		return userService.getVerifiedUsers();
	}

	@GetMapping("/me")
	public MeResponse me(@RequestHeader("X-User-Id") String userId) {
		System.out.println("From me");
		return userService.getCurrentUser(userId);
	}
}

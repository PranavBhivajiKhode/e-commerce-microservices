package com.pranav.notification_service.proxy;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.pranav.notification_service.dto.User;


@FeignClient(name = "auth-service", path = "api/user")
public interface UserServiceProxy {
	
	@GetMapping("/verified-users")
	public List<User> fetchVerifiedUsers();
}
package com.pranav.cart_service.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "auth-service", path = "/api/user")
public interface UserServiceProxy {

	@GetMapping("/exists")
	Boolean existsById(@RequestParam("userId") Long userId);
}
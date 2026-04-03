package com.pranav.auth_service.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.pranav.auth_service.dto.request.OtpRequest;

import jakarta.validation.Valid;

@FeignClient(name = "notification-service", path = "api/notifications")
public interface NotificationServiceProxy {

	@PostMapping("/send-otp")
	ResponseEntity<String> sendOtpToMail(@Valid @RequestBody OtpRequest request);
}
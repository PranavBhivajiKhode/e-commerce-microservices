package com.pranav.auth_service.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.pranav.auth_service.dto.request.UserProfileRequest;
import com.pranav.auth_service.dto.response.UserProfileResponse;

import jakarta.validation.Valid;


@FeignClient(name = "user-service", path = "/api/users")
public interface UserServiceProxy {

    @PostMapping("/profile")
    ResponseEntity<UserProfileResponse> createUserProfile(
            @Valid @RequestBody UserProfileRequest request);
}
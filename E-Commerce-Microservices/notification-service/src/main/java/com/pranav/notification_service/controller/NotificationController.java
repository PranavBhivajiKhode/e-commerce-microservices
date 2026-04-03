package com.pranav.notification_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pranav.notification_service.dto.request.OfferEmailRequest;
import com.pranav.notification_service.dto.request.OtpRequest;
import com.pranav.notification_service.service.EmailService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

	private final EmailService emailService;

	public NotificationController(EmailService emailService) {
		this.emailService = emailService;
	}

	@PostMapping("/send-otp")
	public ResponseEntity<String> sendOtpToMail(@Valid @RequestBody OtpRequest request) {
		System.out.println("Inside send otp");
		emailService.sendOtp(request.getEmail(), request.getOtp());
		return ResponseEntity.ok("OTP sent successfully");
	}

	@PostMapping("/send-offer-email")
	public ResponseEntity<String> sendOfferEmail(@RequestHeader("X-User-Role") String role,
			@RequestBody OfferEmailRequest request) {

		if (!"ADMIN".equals(role)) {
			throw new RuntimeException("Access Denied: USER only");
		}

		int totalUsers = emailService.sendBulkOffer(request.getSubject(), request.getMessage());
		return ResponseEntity.ok("Offer email sent successfully to " + totalUsers + " users.");
	}

}
package com.pranav.notification_service.service;

import java.util.List;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.pranav.notification_service.dto.User;
import com.pranav.notification_service.proxy.UserServiceProxy;

@Service
public class EmailService {

	private final JavaMailSender mailSender;
	private final UserServiceProxy userServiceProxy;

	public EmailService(JavaMailSender mailSender, UserServiceProxy userServiceProxy) {
		this.mailSender = mailSender;
		this.userServiceProxy = userServiceProxy;
	}

	public void sendOtp(String to, String otp) {

		SimpleMailMessage message = new SimpleMailMessage();

		message.setFrom("E-commerce website <pranavedu16@gmail.com>");
		message.setTo(to);
		message.setSubject("Your Registration Verification Code");

		message.setText("Hello,\n\nYour verification code for registration is: " + otp
				+ "\n\nThis code is valid for 5 minutes." + "\nIf you did not request this, please ignore this email."
				+ "\n\nBest regards,\nE-commerce Team");

		mailSender.send(message);
	}

	public int sendBulkOffer(String subject, String message) {

		List<User> users = userServiceProxy.fetchVerifiedUsers();

		if (users == null || users.isEmpty()) {
			return 0;
		}

		for (User user : users) {
			sendOfferEmail(user.getEmail(), subject, message);
		}
		return users.size();
	}

	public void sendOfferEmail(String to, String subject, String message) {
		SimpleMailMessage email = new SimpleMailMessage();
		email.setFrom("E-commerce website <pranavedu16@gmail.com>");
		email.setTo(to);
		email.setSubject(subject);
		email.setText("Hello,\n\n" + message + "\n\nBest regards,\nE-commerce Team");

		mailSender.send(email);
	}
}

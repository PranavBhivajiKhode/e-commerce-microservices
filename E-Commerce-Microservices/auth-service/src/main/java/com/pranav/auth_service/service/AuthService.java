package com.pranav.auth_service.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.pranav.auth_service.dto.request.LoginRequest;
import com.pranav.auth_service.dto.request.OtpRequest;
import com.pranav.auth_service.dto.request.OtpVerifyRequest;
import com.pranav.auth_service.dto.request.RegisterRequest;
import com.pranav.auth_service.dto.response.MeResponse;
import com.pranav.auth_service.entity.EmailOtp;
import com.pranav.auth_service.entity.Role;
import com.pranav.auth_service.entity.User;
import com.pranav.auth_service.exception.ResourceNotFoundException;
import com.pranav.auth_service.proxy.NotificationServiceProxy;
import com.pranav.auth_service.repository.EmailOtpRepository;
import com.pranav.auth_service.repository.RoleRepository;
import com.pranav.auth_service.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class AuthService {

	private final PasswordEncoder passwordEncoder;
	private final NotificationServiceProxy notificationServiceProxy;
	private final JwtEncoder jwtEncoder;
	private final UserRepository userRepository;
	private final EmailOtpRepository emailOtpRepository;
	private final RoleRepository roleRepository;

	public AuthService(PasswordEncoder passwordEncoder, NotificationServiceProxy notificationServiceProxy,
			JwtEncoder jwtEncoder, UserRepository userRepository, EmailOtpRepository emailOtpRepository,
			RoleRepository roleRepository) {
		this.passwordEncoder = passwordEncoder;
		this.notificationServiceProxy = notificationServiceProxy;
		this.jwtEncoder = jwtEncoder;
		this.userRepository = userRepository;
		this.emailOtpRepository = emailOtpRepository;
		this.roleRepository = roleRepository;

	}

	@Transactional
	public String registerUser(RegisterRequest request) {

		Optional<User> existingUser = userRepository.findByEmail(request.getEmail());

		Role userRole = roleRepository.findByName("USER")
				.orElseThrow(() -> new ResourceNotFoundException("Role USER not found"));

		User user;

		if (existingUser.isPresent()) {
			user = existingUser.get();

			if (user.isVerified()) {
				throw new RuntimeException("Email already registered");
			}
			user.setName(request.getName());
			user.setPassword(passwordEncoder.encode(request.getPassword()));
			user.setRole(userRole);
		} else {
			user = new User();
			user.setName(request.getName());
			user.setEmail(request.getEmail());
			user.setPassword(passwordEncoder.encode(request.getPassword()));
			user.setRole(userRole);
			user.setVerified(false);
		}

		userRepository.save(user);

		// Generate OTP
		String otp = String.valueOf((int) ((Math.random() * 900000) + 100000));

		EmailOtp emailOtp = new EmailOtp();
		emailOtp.setEmail(user.getEmail());
		emailOtp.setOtp(otp);
		emailOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

		emailOtpRepository.save(emailOtp);

		sendOtp(user.getEmail(), otp);

		return "OTP sent to email";
	}

//	@Transactional
//	private UserCredential handleExistingUser(RegisterRequest request) {
//
//		UserCredential existingUser = userCredentialRepository.findByEmail(request.getEmail());
//
//		if (existingUser != null) {
//
//			if (existingUser.isVerified()) {
//				throw new RuntimeException("User already registered with email: " + request.getEmail());
//			}
//
//			// ✅ Update existing unverified user
//			existingUser.setPasswordHash(passwordEncoder.encode(request.getPassword()));
//
//			// delete old OTP (if exists)
////            otpTokenRepository.deleteByUserCredential(existingUser);
//
//			return existingUser;
//		}
//
//		return null;
//	}

//	private UserCredential createUserCredential(RegisterRequest request) {
//		UserCredential credential = new UserCredential();
//		credential.setEmail(request.getEmail());
//		credential.setPasswordHash(passwordEncoder.encode(request.getPassword()));
//		credential.setVerified(false);
//		credential.setRole(Role.USER);
//		return credential;
//	}

//	private String generateOtp() {
//		return String.valueOf((int) ((Math.random() * 900000) + 100000));
//	}
//
//	private void saveOtp(UserCredential credential, String otp) {
//
//		OtpToken otpToken = otpTokenRepository.findByUserCredential(credential);
//
//		if (otpToken == null) {
//			OtpToken token = new OtpToken();
//			token.setUserCredential(credential);
//			token.setOtp(otp);
//			token.setExpiryTime(LocalDateTime.now().plusMinutes(5));
//			otpTokenRepository.save(token);
//		} else {
//			otpToken.setOtp(otp);
//			otpToken.setExpiryTime(LocalDateTime.now().plusMinutes(5));
//			otpTokenRepository.save(otpToken);
//		}
//	}
//
//	private void callUserService(UUID userId, RegisterRequest request) {
//		try {
//			UserProfileRequest profileRequest = new UserProfileRequest(userId, request.getFirstName(),
//					request.getLastName(), request.getEmail(), request.getPhone(), request.getGender());
//
//			userServiceProxy.createUserProfile(profileRequest);
//
//		} catch (Exception ex) {
//			throw new RuntimeException("User profile creation failed");
//		}
//	}

	private void sendOtp(String email, String otp) {
		try {
			OtpRequest otpRequest = new OtpRequest(email, otp);
			notificationServiceProxy.sendOtpToMail(otpRequest);
		} catch (Exception ex) {
			ex.printStackTrace();
			throw new RuntimeException("OTP sending failed: " + ex.getMessage());
		}
	}

	public String verifyOtp(OtpVerifyRequest request) {

		EmailOtp emailOtp = emailOtpRepository.findTopByEmailOrderByIdDesc(request.getEmail())
				.orElseThrow(() -> new RuntimeException("OTP not found"));

		if (emailOtp.isUsed()) {
			throw new RuntimeException("OTP already used");
		}

		if (!emailOtp.getOtp().equals(request.getOtp())) {
			throw new RuntimeException("Invalid OTP");
		}

		if (emailOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
			throw new RuntimeException("OTP expired");
		}

		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("User not found"));

		user.setVerified(true);

		userRepository.save(user);

		emailOtp.setUsed(true);
		emailOtpRepository.save(emailOtp);

		return "Email verified successfully";
	}

	public String login(LoginRequest request) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("User with email " + request.getEmail() + " does not exists"));

		if (!user.isVerified()) {
			throw new RuntimeException("Email not verified");
		}

		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new RuntimeException("Invalid password");
		}

		return createToken(user);
	}

	public String createToken(User user) {
		var claims = JwtClaimsSet.builder().issuer("E-Commerce-App").subject(user.getEmail()).issuedAt(Instant.now())
				.expiresAt(Instant.now().plusSeconds(3600))
//				.claim("role","USER").claim("userId", user.getId()).build();
				.claim("role", user.getRole().getName().equals("USER") ? "USER" : "ADMIN").claim("userId", user.getId()).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
	}

	public MeResponse getCurrentUser(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		String roleName = user.getRole() != null ? user.getRole().getName() : "USER";
		return new MeResponse(user.getName(), user.getEmail(), roleName);

	}
}
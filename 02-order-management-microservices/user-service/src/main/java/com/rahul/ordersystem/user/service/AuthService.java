package com.rahul.ordersystem.user.service;

import com.rahul.ordersystem.user.dto.LoginRequest;
import com.rahul.ordersystem.user.dto.RegisterRequest;
import com.rahul.ordersystem.user.dto.TokenResponse;
import com.rahul.ordersystem.user.dto.UserResponse;
import com.rahul.ordersystem.user.exception.EmailAlreadyExistsException;
import com.rahul.ordersystem.user.exception.InvalidCredentialsException;
import com.rahul.ordersystem.user.model.User;
import com.rahul.ordersystem.user.repository.UserRepository;
import com.rahul.ordersystem.user.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private final UserRepository users;
	private final PasswordEncoder encoder;
	private final JwtUtil jwtUtil;

	public AuthService(UserRepository users, PasswordEncoder encoder, JwtUtil jwtUtil) {
		this.users = users;
		this.encoder = encoder;
		this.jwtUtil = jwtUtil;
	}

	public UserResponse register(RegisterRequest request) {
		String email = request.email().trim().toLowerCase();
		
		if (users.existsByEmail(email)) {
			throw new EmailAlreadyExistsException(email);
		}
		User user = new User();
		user.setEmail(email);
		user.setPasswordHash(encoder.encode(request.password()));
		User saved = users.save(user);
		return new UserResponse(saved.getId(), saved.getEmail(), saved.getRole());
	}

	public TokenResponse login(LoginRequest request) {
	
		User user = users.findByEmail(request.email().trim().toLowerCase())
				.orElseThrow(InvalidCredentialsException::new);
		
		if (!encoder.matches(request.password(), user.getPasswordHash())) {
		
			throw new InvalidCredentialsException();
		}
		
		return new TokenResponse(jwtUtil.generate(user.getId(), user.getRole()));
	}
}

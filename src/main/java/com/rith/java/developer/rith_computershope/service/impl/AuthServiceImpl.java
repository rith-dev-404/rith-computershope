package com.rith.java.developer.rith_computershope.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.rith.java.developer.rith_computershope.dto.LoginRequestDTO;
import com.rith.java.developer.rith_computershope.dto.LoginResponseDTO;
import com.rith.java.developer.rith_computershope.dto.RegisterRequestDTO;
import com.rith.java.developer.rith_computershope.entity.Role;
import com.rith.java.developer.rith_computershope.entity.User;
import com.rith.java.developer.rith_computershope.exception.ApiException;
import com.rith.java.developer.rith_computershope.repository.UserRepository;
import com.rith.java.developer.rith_computershope.security.JwtService;
import com.rith.java.developer.rith_computershope.service.AuthService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
	public static final int MIN_PASSWORD_LENGTH = 6;

	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	@Override
	public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
		if (loginRequestDTO == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Login request is required");
		}
		String username = normalizeUsername(loginRequestDTO.getUsername());
		String password = loginRequestDTO.getPassword();

		Authentication authentication;
		try {
			authentication = authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(username, password));
		} catch (BadCredentialsException e) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
		} catch (DisabledException e) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Account is disabled");
		} catch (LockedException e) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Account is locked");
		} catch (AuthenticationException e) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication failed");
		}

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();
		User user = userRepository.findByUsername(userDetails.getUsername())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));

		String token = jwtService.generateToken(userDetails);
		return new LoginResponseDTO(token, "Bearer", user.getUsername(), user.getRole(), jwtService.getExpirationMs());
	}

	@Override
	public User register(RegisterRequestDTO registerRequestDTO) {
		if (registerRequestDTO == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Register request is required");
		}
		String username = normalizeUsername(registerRequestDTO.getUsername());
		String password = registerRequestDTO.getPassword();
		validatePassword(password);

		if (userRepository.existsByUsername(username)) {
			throw new ApiException(HttpStatus.CONFLICT, String.format("Username '%s' already exists", username));
		}

		User user = new User();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(password));
		// Public registration always creates SALER for security; ADMIN can assign other roles via /users
		user.setRole(Role.SALER);
		user.setEnabled(true);
		return userRepository.save(user);
	}

	@Override
	public User getCurrentUser(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, String.format("User '%s' not found", username)));
	}

	static String normalizeUsername(String username) {
		if (username == null || username.isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Username is required");
		}
		return username.trim();
	}

	static void validatePassword(String password) {
		if (password == null || password.isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Password is required");
		}
		if (password.length() < MIN_PASSWORD_LENGTH) {
			throw new ApiException(HttpStatus.BAD_REQUEST,
					"Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
		}
	}
}

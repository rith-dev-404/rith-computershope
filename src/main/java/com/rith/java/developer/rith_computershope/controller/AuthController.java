package com.rith.java.developer.rith_computershope.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rith.java.developer.rith_computershope.dto.LoginRequestDTO;
import com.rith.java.developer.rith_computershope.dto.LoginResponseDTO;
import com.rith.java.developer.rith_computershope.dto.RegisterRequestDTO;
import com.rith.java.developer.rith_computershope.dto.UserDTO;
import com.rith.java.developer.rith_computershope.entity.User;
import com.rith.java.developer.rith_computershope.mapper.UserMapper;
import com.rith.java.developer.rith_computershope.service.AuthService;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Login, public registration and current user profile")
public class AuthController {
	private final AuthService authService;
	private final UserMapper userMapper;

	@SecurityRequirements
	@PostMapping("/login")
	public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequestDTO) {
		LoginResponseDTO response = authService.login(loginRequestDTO);
		return ResponseEntity.ok(response);
	}

	@SecurityRequirements
	@PostMapping("/register")
	public ResponseEntity<UserDTO> register(@RequestBody RegisterRequestDTO registerRequestDTO) {
		// Public registration always assigns SALER role; use POST /users (ADMIN) to create other roles
		User user = authService.register(registerRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toUserDTO(user));
	}

	@GetMapping("/me")
	public ResponseEntity<UserDTO> getCurrentUser(Authentication authentication) {
		User user = authService.getCurrentUser(authentication.getName());
		return ResponseEntity.ok(userMapper.toUserDTO(user));
	}
}

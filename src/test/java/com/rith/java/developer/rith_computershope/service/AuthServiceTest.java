package com.rith.java.developer.rith_computershope.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.rith.java.developer.rith_computershope.dto.LoginRequestDTO;
import com.rith.java.developer.rith_computershope.dto.LoginResponseDTO;
import com.rith.java.developer.rith_computershope.dto.RegisterRequestDTO;
import com.rith.java.developer.rith_computershope.entity.Role;
import com.rith.java.developer.rith_computershope.entity.User;
import com.rith.java.developer.rith_computershope.exception.ApiException;
import com.rith.java.developer.rith_computershope.repository.UserRepository;
import com.rith.java.developer.rith_computershope.security.JwtService;
import com.rith.java.developer.rith_computershope.service.impl.AuthServiceImpl;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
	@Mock
	AuthenticationManager authenticationManager;
	@Mock
	UserRepository userRepository;
	@Mock
	PasswordEncoder passwordEncoder;
	@Mock
	JwtService jwtService;

	AuthServiceImpl authService;

	@BeforeEach
	public void setUp() {
		authService = new AuthServiceImpl(authenticationManager, userRepository, passwordEncoder, jwtService);
	}

	@Test
	public void loginSuccessTest() {
		//Given
		LoginRequestDTO request = new LoginRequestDTO("admin", "admin123");
		UserDetails userDetails = org.springframework.security.core.userdetails.User
				.withUsername("admin").password("encoded").roles("ADMIN").build();
		Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null,
				userDetails.getAuthorities());
		User user = new User(1, "admin", "encoded", Role.ADMIN, true);

		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenReturn(authentication);
		when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
		when(jwtService.generateToken(userDetails)).thenReturn("jwt-token-value");
		when(jwtService.getExpirationMs()).thenReturn(86400000L);
		//When
		LoginResponseDTO response = authService.login(request);
		//Then
		assertEquals("jwt-token-value", response.getToken());
		assertEquals("Bearer", response.getTokenType());
		assertEquals("admin", response.getUsername());
		assertEquals(Role.ADMIN, response.getRole());
		assertEquals(86400000L, response.getExpiresIn());
	}

	@Test
	public void loginWrongPasswordThrows401Test() {
		//Given
		LoginRequestDTO request = new LoginRequestDTO("admin", "wrongpass");
		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenThrow(new BadCredentialsException("Bad credentials"));
		//When
		ApiException ex = assertThrows(ApiException.class, () -> authService.login(request));
		//Then
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
		assertEquals("Invalid username or password", ex.getMessage());
	}

	@Test
	public void loginDisabledAccountThrows401Test() {
		//Given
		LoginRequestDTO request = new LoginRequestDTO("admin", "admin123");
		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenThrow(new DisabledException("Disabled"));
		//When
		ApiException ex = assertThrows(ApiException.class, () -> authService.login(request));
		//Then
		assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
		assertEquals("Account is disabled", ex.getMessage());
	}

	@Test
	public void loginBlankUsernameThrows400Test() {
		//Given
		LoginRequestDTO request = new LoginRequestDTO("  ", "admin123");
		//When
		ApiException ex = assertThrows(ApiException.class, () -> authService.login(request));
		//Then
		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
		verify(authenticationManager, never()).authenticate(any());
	}

	@Test
	public void registerCreatesSalerRoleWithEncodedPasswordTest() {
		//Given
		RegisterRequestDTO request = new RegisterRequestDTO("newuser", "secret123");
		when(userRepository.existsByUsername("newuser")).thenReturn(false);
		when(passwordEncoder.encode("secret123")).thenReturn("encoded-secret");
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
			User saved = invocation.getArgument(0);
			saved.setId(10);
			return saved;
		});
		//When
		User result = authService.register(request);
		//Then
		assertNotNull(result.getId());
		assertEquals("newuser", result.getUsername());
		assertEquals("encoded-secret", result.getPassword());
		assertEquals(Role.SALER, result.getRole());
		assertTrue(result.isEnabled());
	}

	@Test
	public void registerDuplicateUsernameThrows409Test() {
		//Given
		RegisterRequestDTO request = new RegisterRequestDTO("admin", "secret123");
		when(userRepository.existsByUsername("admin")).thenReturn(true);
		//When
		ApiException ex = assertThrows(ApiException.class, () -> authService.register(request));
		//Then
		assertEquals(HttpStatus.CONFLICT, ex.getStatus());
		verify(userRepository, never()).save(any());
	}

	@Test
	public void registerShortPasswordThrows400Test() {
		//Given
		RegisterRequestDTO request = new RegisterRequestDTO("newuser", "123");
		//When
		ApiException ex = assertThrows(ApiException.class, () -> authService.register(request));
		//Then
		assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
		verify(userRepository, never()).save(any());
	}

	@Test
	public void getCurrentUserNotFoundThrows404Test() {
		//Given
		when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
		//When
		ApiException ex = assertThrows(ApiException.class, () -> authService.getCurrentUser("ghost"));
		//Then
		assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
	}
}

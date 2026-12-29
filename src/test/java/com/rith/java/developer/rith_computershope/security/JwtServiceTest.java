package com.rith.java.developer.rith_computershope.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import io.jsonwebtoken.JwtException;

public class JwtServiceTest {
	private static final String SECRET = "test-jwt-secret-key-at-least-32-bytes-long-for-unit-and-integration-tests";

	private final JwtService jwtService = new JwtService(SECRET, 3600000L);

	@Test
	public void generateAndValidateTokenTest() {
		//Given
		UserDetails userDetails = User.withUsername("admin").password("pass").roles("ADMIN").build();
		//When
		String token = jwtService.generateToken(userDetails);
		String username = jwtService.extractUsername(token);
		//Then
		assertEquals("admin", username);
		assertTrue(jwtService.isTokenValid(token, userDetails));
	}

	@Test
	public void tokenForDifferentUserIsInvalidTest() {
		//Given
		UserDetails admin = User.withUsername("admin").password("pass").roles("ADMIN").build();
		UserDetails saler = User.withUsername("saler").password("pass").roles("SALER").build();
		//When
		String token = jwtService.generateToken(admin);
		//Then
		assertFalse(jwtService.isTokenValid(token, saler));
	}

	@Test
	public void expiredTokenIsInvalidTest() {
		//Given
		JwtService shortLivedJwtService = new JwtService(SECRET, -10000L);
		UserDetails userDetails = User.withUsername("admin").password("pass").roles("ADMIN").build();
		String token = shortLivedJwtService.generateToken(userDetails);
		//When
		boolean valid = shortLivedJwtService.isTokenValid(token, userDetails);
		//Then
		assertFalse(valid);
		assertThrows(JwtException.class, () -> shortLivedJwtService.extractUsername(token));
	}

	@Test
	public void tamperedTokenIsRejectedTest() {
		//Given
		UserDetails userDetails = User.withUsername("admin").password("pass").roles("ADMIN").build();
		String token = jwtService.generateToken(userDetails);
		String tamperedToken = token.substring(0, token.length() - 2) + (token.endsWith("aa") ? "bb" : "aa");
		//When
		boolean valid = jwtService.isTokenValid(tamperedToken, userDetails);
		//Then
		assertFalse(valid);
	}
}

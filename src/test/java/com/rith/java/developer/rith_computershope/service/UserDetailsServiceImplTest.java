package com.rith.java.developer.rith_computershope.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.rith.java.developer.rith_computershope.entity.Role;
import com.rith.java.developer.rith_computershope.entity.User;
import com.rith.java.developer.rith_computershope.repository.UserRepository;
import com.rith.java.developer.rith_computershope.service.impl.UserDetailsServiceImpl;

@ExtendWith(MockitoExtension.class)
public class UserDetailsServiceImplTest {
	@Mock
	UserRepository userRepository;

	@InjectMocks
	UserDetailsServiceImpl userDetailsService;

	@Test
	public void loadUserByUsernameSuccessTest() {
		//Given
		User user = new User(1, "saler", "encoded-pass", Role.SALER, true);
		when(userRepository.findByUsername("saler")).thenReturn(Optional.of(user));
		//When
		UserDetails details = userDetailsService.loadUserByUsername("saler");
		//Then
		assertEquals("saler", details.getUsername());
		assertEquals("encoded-pass", details.getPassword());
		assertEquals("ROLE_SALER", details.getAuthorities().iterator().next().getAuthority());
		assertTrue(details.isEnabled());
	}

	@Test
	public void loadDisabledUserReturnsDisabledUserDetailsTest() {
		//Given
		User user = new User(1, "staff", "encoded-pass", Role.STAFF, false);
		when(userRepository.findByUsername("staff")).thenReturn(Optional.of(user));
		//When
		UserDetails details = userDetailsService.loadUserByUsername("staff");
		//Then
		assertFalse(details.isEnabled());
		assertEquals("ROLE_STAFF", details.getAuthorities().iterator().next().getAuthority());
	}

	@Test
	public void loadUserByUsernameNotFoundThrowsExceptionTest() {
		//Given
		when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());
		//When + Then
		assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername("unknown"));
	}
}

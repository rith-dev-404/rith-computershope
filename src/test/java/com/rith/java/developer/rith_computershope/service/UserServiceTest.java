package com.rith.java.developer.rith_computershope.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.rith.java.developer.rith_computershope.dto.UserCreateDTO;
import com.rith.java.developer.rith_computershope.dto.UserUpdateDTO;
import com.rith.java.developer.rith_computershope.entity.Role;
import com.rith.java.developer.rith_computershope.entity.User;
import com.rith.java.developer.rith_computershope.exception.ApiException;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.UserRepository;
import com.rith.java.developer.rith_computershope.service.impl.UserServiceImpl;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
	@Mock
	UserRepository userRepository;
	@Mock
	PasswordEncoder passwordEncoder;

	UserServiceImpl userService;

	@BeforeEach
	public void setUp() {
		userService = new UserServiceImpl(userRepository, passwordEncoder);
	}

	@Test
	public void adminCreateStaffUserTest() {
		//Given
		UserCreateDTO dto = new UserCreateDTO("staff1", "staff123", Role.STAFF);
		when(userRepository.existsByUsername("staff1")).thenReturn(false);
		when(passwordEncoder.encode("staff123")).thenReturn("encoded-staff");
		when(userRepository.save(any(User.class))).thenAnswer(inv -> {
			User u = inv.getArgument(0);
			u.setId(5);
			return u;
		});
		//When
		User result = userService.create(dto);
		//Then
		assertEquals(5, result.getId());
		assertEquals(Role.STAFF, result.getRole());
		assertEquals("encoded-staff", result.getPassword());
		assertEquals(true, result.isEnabled());
	}

	@Test
	public void createUserWithNullRoleDefaultsToSalerTest() {
		//Given
		UserCreateDTO dto = new UserCreateDTO("seller1", "saler123", null);
		when(userRepository.existsByUsername("seller1")).thenReturn(false);
		when(passwordEncoder.encode("saler123")).thenReturn("encoded-saler");
		when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
		//When
		User result = userService.create(dto);
		//Then
		assertEquals(Role.SALER, result.getRole());
	}

	@Test
	public void createDuplicateUserThrows409Test() {
		//Given
		UserCreateDTO dto = new UserCreateDTO("admin", "admin123", Role.ADMIN);
		when(userRepository.existsByUsername("admin")).thenReturn(true);
		//When
		ApiException ex = assertThrows(ApiException.class, () -> userService.create(dto));
		//Then
		assertEquals(HttpStatus.CONFLICT, ex.getStatus());
	}

	@Test
	public void getByIdNotFoundTest() {
		//Given
		when(userRepository.findById(99)).thenReturn(Optional.empty());
		//When + Then
		assertThrows(ResourceNotFoundException.class, () -> userService.getById(99));
	}

	@Test
	public void updateUserRolePasswordAndEnabledTest() {
		//Given
		User existing = new User(2, "saler1", "oldPass", Role.SALER, true);
		UserUpdateDTO update = new UserUpdateDTO("newPass123", Role.STAFF, false);
		when(userRepository.findById(2)).thenReturn(Optional.of(existing));
		when(passwordEncoder.encode("newPass123")).thenReturn("encoded-new");
		when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
		//When
		User updated = userService.update(2, update);
		//Then
		assertEquals(Role.STAFF, updated.getRole());
		assertEquals("encoded-new", updated.getPassword());
		assertFalse(updated.isEnabled());
	}

	@Test
	public void updateUserKeepsFieldsWhenNullTest() {
		//Given
		User existing = new User(2, "saler1", "oldPass", Role.SALER, true);
		UserUpdateDTO update = new UserUpdateDTO(null, null, null);
		when(userRepository.findById(2)).thenReturn(Optional.of(existing));
		when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
		//When
		User updated = userService.update(2, update);
		//Then
		assertEquals(Role.SALER, updated.getRole());
		assertEquals("oldPass", updated.getPassword());
		assertEquals(true, updated.isEnabled());
	}

	@Test
	public void deleteByIdTest() {
		//Given
		User existing = new User(2, "saler1", "pass", Role.SALER, true);
		when(userRepository.findById(2)).thenReturn(Optional.of(existing));
		//When
		userService.deleteById(2);
		//Then
		verify(userRepository, times(1)).deleteById(2);
	}
}

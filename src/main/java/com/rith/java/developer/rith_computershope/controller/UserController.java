package com.rith.java.developer.rith_computershope.controller;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rith.java.developer.rith_computershope.dto.PageDTO;
import com.rith.java.developer.rith_computershope.dto.UserCreateDTO;
import com.rith.java.developer.rith_computershope.dto.UserDTO;
import com.rith.java.developer.rith_computershope.dto.UserUpdateDTO;
import com.rith.java.developer.rith_computershope.entity.User;
import com.rith.java.developer.rith_computershope.mapper.UserMapper;
import com.rith.java.developer.rith_computershope.service.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "User Management", description = "ADMIN only APIs for creating and managing users (ADMIN, STAFF, SALER)")
public class UserController {
	private final UserService userService;
	private final UserMapper userMapper;

	@PostMapping
	public ResponseEntity<UserDTO> createUser(@RequestBody UserCreateDTO userCreateDTO) {
		User user = userService.create(userCreateDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toUserDTO(user));
	}

	@GetMapping("/{id}")
	public ResponseEntity<UserDTO> getUserById(@PathVariable Integer id) {
		User user = userService.getById(id);
		return ResponseEntity.ok(userMapper.toUserDTO(user));
	}

	@PutMapping("/{id}")
	public ResponseEntity<UserDTO> updateUser(@PathVariable("id") Integer userId,
			@RequestBody UserUpdateDTO userUpdateDTO) {
		User userUpdated = userService.update(userId, userUpdateDTO);
		return ResponseEntity.ok(userMapper.toUserDTO(userUpdated));
	}

	@GetMapping
	public ResponseEntity<PageDTO> getUsers(@RequestParam Map<String, String> params) {
		Page<User> page = userService.getUsers(params);
		// Map to UserDTO so password hashes are never exposed
		Page<UserDTO> userDTOPage = page.map(userMapper::toUserDTO);
		return ResponseEntity.ok(new PageDTO(userDTOPage));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteUser(@PathVariable("id") Integer userId) {
		userService.deleteById(userId);
		String response = "User deleted successfully";
		return ResponseEntity.ok(response);
	}
}

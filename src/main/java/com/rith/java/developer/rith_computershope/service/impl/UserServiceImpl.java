package com.rith.java.developer.rith_computershope.service.impl;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.rith.java.developer.rith_computershope.dto.UserCreateDTO;
import com.rith.java.developer.rith_computershope.dto.UserUpdateDTO;
import com.rith.java.developer.rith_computershope.entity.Role;
import com.rith.java.developer.rith_computershope.entity.User;
import com.rith.java.developer.rith_computershope.exception.ApiException;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.UserRepository;
import com.rith.java.developer.rith_computershope.service.UserService;
import com.rith.java.developer.rith_computershope.service.util.PageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public User create(UserCreateDTO userCreateDTO) {
		if (userCreateDTO == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "User request is required");
		}
		String username = AuthServiceImpl.normalizeUsername(userCreateDTO.getUsername());
		AuthServiceImpl.validatePassword(userCreateDTO.getPassword());

		if (userRepository.existsByUsername(username)) {
			throw new ApiException(HttpStatus.CONFLICT, String.format("Username '%s' already exists", username));
		}

		User user = new User();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(userCreateDTO.getPassword()));
		user.setRole(userCreateDTO.getRole() != null ? userCreateDTO.getRole() : Role.SALER);
		user.setEnabled(true);
		return userRepository.save(user);
	}

	@Override
	public User getById(Integer id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User", id));
	}

	@Override
	public Page<User> getUsers(Map<String, String> params) {
		int pageLimit = PageUtil.DEFAULT_PAGE_LIMIT;
		if (params.containsKey(PageUtil.PAGE_LIMIT)) {
			pageLimit = Integer.parseInt(params.get(PageUtil.PAGE_LIMIT));
		}
		int pageNumber = PageUtil.DEFAULT_PAGE_NUMBER;
		if (params.containsKey(PageUtil.PAGE_NUMBER)) {
			pageNumber = Integer.parseInt(params.get(PageUtil.PAGE_NUMBER));
		}
		Pageable pageable = PageUtil.getPageable(pageNumber, pageLimit);
		return userRepository.findAll(pageable);
	}

	@Override
	public User update(Integer id, UserUpdateDTO userUpdateDTO) {
		User user = getById(id);
		if (userUpdateDTO != null) {
			if (userUpdateDTO.getPassword() != null && !userUpdateDTO.getPassword().isBlank()) {
				AuthServiceImpl.validatePassword(userUpdateDTO.getPassword());
				user.setPassword(passwordEncoder.encode(userUpdateDTO.getPassword()));
			}
			if (userUpdateDTO.getRole() != null) {
				user.setRole(userUpdateDTO.getRole());
			}
			if (userUpdateDTO.getEnabled() != null) {
				user.setEnabled(userUpdateDTO.getEnabled());
			}
		}
		return userRepository.save(user);
	}

	@Override
	public void deleteById(Integer id) {
		User user = getById(id);
		userRepository.deleteById(user.getId());
	}
}

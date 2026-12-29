package com.rith.java.developer.rith_computershope.service;

import java.util.Map;

import org.springframework.data.domain.Page;

import com.rith.java.developer.rith_computershope.dto.UserCreateDTO;
import com.rith.java.developer.rith_computershope.dto.UserUpdateDTO;
import com.rith.java.developer.rith_computershope.entity.User;

public interface UserService {
	User create(UserCreateDTO userCreateDTO);

	User getById(Integer id);

	Page<User> getUsers(Map<String, String> params);

	User update(Integer id, UserUpdateDTO userUpdateDTO);

	void deleteById(Integer id);
}

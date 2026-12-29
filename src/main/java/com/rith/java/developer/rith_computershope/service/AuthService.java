package com.rith.java.developer.rith_computershope.service;

import com.rith.java.developer.rith_computershope.dto.LoginRequestDTO;
import com.rith.java.developer.rith_computershope.dto.LoginResponseDTO;
import com.rith.java.developer.rith_computershope.dto.RegisterRequestDTO;
import com.rith.java.developer.rith_computershope.entity.User;

public interface AuthService {
	LoginResponseDTO login(LoginRequestDTO loginRequestDTO);

	User register(RegisterRequestDTO registerRequestDTO);

	User getCurrentUser(String username);
}

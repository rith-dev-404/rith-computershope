package com.rith.java.developer.rith_computershope.dto;

import com.rith.java.developer.rith_computershope.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {
	private String token;
	private String tokenType;
	private String username;
	private Role role;
	private Long expiresIn;
}

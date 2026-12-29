package com.rith.java.developer.rith_computershope.dto;

import com.rith.java.developer.rith_computershope.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {
	// Only non-null fields are updated
	private String password;
	private Role role;
	private Boolean enabled;
}

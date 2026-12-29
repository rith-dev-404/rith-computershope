package com.rith.java.developer.rith_computershope.dto;

import com.rith.java.developer.rith_computershope.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
	private Integer id;
	private String username;
	private Role role;
	private boolean enabled;
}

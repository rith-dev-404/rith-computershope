package com.rith.java.developer.rith_computershope.mapper;

import org.mapstruct.Mapper;

import com.rith.java.developer.rith_computershope.dto.UserDTO;
import com.rith.java.developer.rith_computershope.entity.User;

@Mapper(componentModel = "Spring")
public interface UserMapper {
	UserDTO toUserDTO(User user);
}

package com.rith.java.developer.rith_computershope.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.rith.java.developer.rith_computershope.dto.ColorDTO;
import com.rith.java.developer.rith_computershope.entity.Color;

@Mapper(componentModel = "Spring")
public interface ColorMapper {
	ColorMapper INSTANCE = Mappers.getMapper(ColorMapper.class);

	Color toColor(ColorDTO colorDTO);

	ColorDTO toColorDTO(Color color);
}

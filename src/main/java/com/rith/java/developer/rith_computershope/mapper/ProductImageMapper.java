package com.rith.java.developer.rith_computershope.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.rith.java.developer.rith_computershope.dto.ImageUploadDTO;
import com.rith.java.developer.rith_computershope.entity.ProductImage;

@Mapper(componentModel = "Spring")
public interface ProductImageMapper {
	ProductImageMapper INSTANCE = Mappers.getMapper(ProductImageMapper.class);

	default ImageUploadDTO toImageUploadDTO(ProductImage image) {
		return new ImageUploadDTO(image.getId(), "/images/" + image.getId(), image.getFileName());
	}
}

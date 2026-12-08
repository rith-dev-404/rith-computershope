package com.rith.java.developer.rith_computershope.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.rith.java.developer.rith_computershope.dto.ProductDTO;
import com.rith.java.developer.rith_computershope.entity.Product;
import com.rith.java.developer.rith_computershope.service.ColorService;
import com.rith.java.developer.rith_computershope.service.ModelService;

@Mapper(componentModel = "Spring", uses = {ColorService.class, ModelService.class})
public interface ProductMapper {
	ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

	@Mapping(target = "color", source = "colorId")
	@Mapping(target = "model", source = "modelId")
	Product toProduct(ProductDTO productDTO);

	@Mapping(target = "colorId", source = "color.id")
	@Mapping(target = "modelId", source = "model.id")
	ProductDTO toProductDTO(Product product);
}

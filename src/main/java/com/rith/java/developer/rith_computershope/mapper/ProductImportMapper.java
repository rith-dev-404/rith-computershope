package com.rith.java.developer.rith_computershope.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.rith.java.developer.rith_computershope.dto.ProductImportDTO;
import com.rith.java.developer.rith_computershope.entity.ProductImportHistory;
import com.rith.java.developer.rith_computershope.service.ProductService;

@Mapper(componentModel = "Spring", uses = {ProductService.class})
public interface ProductImportMapper {
	ProductImportMapper INSTANCE = Mappers.getMapper(ProductImportMapper.class);

	@Mapping(target = "product", source = "productId")
	ProductImportHistory toProductImportHistory(ProductImportDTO productImportDTO);

	@Mapping(target = "productId", source = "product.id")
	ProductImportDTO toProductImportDTO(ProductImportHistory productImportHistory);
}

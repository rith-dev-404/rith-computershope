package com.rith.java.developer.rith_computershope.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.rith.java.developer.rith_computershope.dto.ModelDTO;
import com.rith.java.developer.rith_computershope.entity.Model;
import com.rith.java.developer.rith_computershope.service.BrandService;

@Mapper (componentModel ="Spring", uses = {BrandService.class})// Instead default function blow + Component Spring
public interface ModelMapper {

	ModelMapper INSTANCE = Mappers.getMapper(ModelMapper.class);
	
	@Mapping(target = "brand", source = "brandId")
	@Mapping(target = "id", ignore = true)
	Model toModel(ModelDTO modelDTO);

	@Mapping(target = "brandId", source = "brand.id")
	@Mapping(target = "brandName", source = "brand.name")
	ModelDTO toModelDTO(Model model);
	
}

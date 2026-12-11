package com.rith.java.developer.rith_computershope.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.rith.java.developer.rith_computershope.dto.SaleDetailDTO;
import com.rith.java.developer.rith_computershope.entity.SaleDetail;
import com.rith.java.developer.rith_computershope.service.ProductService;
import com.rith.java.developer.rith_computershope.service.SaleService;

@Mapper(componentModel = "Spring", uses = { SaleService.class, ProductService.class })
public interface SaleDetailMapper {
	SaleDetailMapper INSTANCE = Mappers.getMapper(SaleDetailMapper.class);

	@Mapping(target = "sale", source = "saleId")
	@Mapping(target = "product", source = "productId")
	SaleDetail toSaleDetail(SaleDetailDTO saleDetailDTO);

	@Mapping(target = "saleId", source = "sale.id")
	@Mapping(target = "productId", source = "product.id")
	SaleDetailDTO toSaleDetailDTO(SaleDetail saleDetail);
}

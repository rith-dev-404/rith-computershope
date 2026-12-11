package com.rith.java.developer.rith_computershope.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.rith.java.developer.rith_computershope.dto.SaleDTO;
import com.rith.java.developer.rith_computershope.entity.Sale;

@Mapper(componentModel = "Spring")
public interface SaleMapper {
	SaleMapper INSTANCE = Mappers.getMapper(SaleMapper.class);

	Sale toSale(SaleDTO saleDTO);

	SaleDTO toSaleDTO(Sale sale);
}

package com.rith.java.developer.rith_computershope.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.rith.java.developer.rith_computershope.dto.ReportDTO;
import com.rith.java.developer.rith_computershope.entity.Report;
import com.rith.java.developer.rith_computershope.service.SaleService;

@Mapper(componentModel = "Spring", uses = { SaleService.class })
public interface ReportMapper {
	ReportMapper INSTANCE = Mappers.getMapper(ReportMapper.class);

	@Mapping(target = "sale", source = "saleId")
	Report toReport(ReportDTO reportDTO);

	@Mapping(target = "saleId", source = "sale.id")
	ReportDTO toReportDTO(Report report);
}

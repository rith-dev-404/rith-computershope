package com.rith.java.developer.rith_computershope.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ProductImportDTO {
	private Integer id;
	private LocalDateTime dateImport;
	private Integer importUnit;
	private BigDecimal pricePerUnit;
	private Integer productId;

}

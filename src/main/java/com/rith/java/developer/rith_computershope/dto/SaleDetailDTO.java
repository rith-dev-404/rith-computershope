package com.rith.java.developer.rith_computershope.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class SaleDetailDTO {
	private Integer id;
	private Integer saleId;
	private Integer productId;
	private BigDecimal amount;
	private Integer unit;
	
}

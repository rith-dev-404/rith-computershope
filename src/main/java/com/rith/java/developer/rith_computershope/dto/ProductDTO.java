package com.rith.java.developer.rith_computershope.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ProductDTO {
	private Integer id;
	private String name;
	private Integer availableUnit;
	private String imagePath;
	private BigDecimal saleUnitPrice;
	private Integer colorId;
	private Integer modelId;

}

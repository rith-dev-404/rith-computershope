package com.rith.java.developer.rith_computershope.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ReportDTO {
	private Integer id;
	private LocalDateTime reportDate;
	private Integer saleId;
	private BigDecimal totalAmount;
	private Integer totalUnit;
	private String note;
}

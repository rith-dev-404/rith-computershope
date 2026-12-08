package com.rith.java.developer.rith_computershope.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name="products")
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="product_id")
	private Integer id;
	@Column(name="product_name")
	private String name;
	@Column(name="available_unit")
	private Integer availableUnit;
	@Column(name="image_path")
	private String imagePath;
	@Column(name="sale_unit_price")
	private BigDecimal saleUnitPrice;
	@ManyToOne
	@JoinColumn(name="color_id")
	private Color color;
	@ManyToOne
	@JoinColumn(name="model_id")
	private Model model;

}

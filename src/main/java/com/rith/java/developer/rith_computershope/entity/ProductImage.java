package com.rith.java.developer.rith_computershope.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "product_images")
public class ProductImage {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "image_id")
	private Integer id;
	@Column(name = "file_name")
	private String fileName;
	@Column(name = "content_type")
	private String contentType;
	@Column(name = "data", nullable = false)
	private byte[] data;
	@Column(name = "time_created")
	private LocalDateTime timeCreated;
}

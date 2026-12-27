package com.rith.java.developer.rith_computershope.service;

import org.springframework.web.multipart.MultipartFile;

import com.rith.java.developer.rith_computershope.entity.ProductImage;

public interface ProductImageService {
	ProductImage upload(MultipartFile file);
	ProductImage getById(Integer id);
	void deleteById(Integer id);
}

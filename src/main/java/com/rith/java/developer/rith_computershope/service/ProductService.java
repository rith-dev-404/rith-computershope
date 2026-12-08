package com.rith.java.developer.rith_computershope.service;

import java.util.Map;

import org.springframework.data.domain.Page;

import com.rith.java.developer.rith_computershope.entity.Product;

public interface ProductService {
	Product create(Product product);
	Product getById(Integer id);
	Product update(Integer id, Product productUpdated);
	Page<Product> getProducts(Map<String, String> params);
	void deleteById(Integer id);
}

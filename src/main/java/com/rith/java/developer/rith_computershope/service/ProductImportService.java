package com.rith.java.developer.rith_computershope.service;

import java.util.Map;

import org.springframework.data.domain.Page;

import com.rith.java.developer.rith_computershope.entity.ProductImportHistory;

public interface ProductImportService {
	ProductImportHistory create(ProductImportHistory productImportHistory);
	ProductImportHistory getById(Integer id);
	ProductImportHistory update(Integer id, ProductImportHistory productImportUpdated);
	Page<ProductImportHistory> getProductImports(Map<String, String> params);
	void deleteById(Integer id);
}

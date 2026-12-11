package com.rith.java.developer.rith_computershope.service;

import java.util.Map;

import org.springframework.data.domain.Page;

import com.rith.java.developer.rith_computershope.entity.Sale;

public interface SaleService {
	Sale create(Sale sale);
	Sale getById(Integer id);
	Sale update(Integer id, Sale saleUpdated);
	Page<Sale> getSales(Map<String, String> params);
	void deleteById(Integer id);
}

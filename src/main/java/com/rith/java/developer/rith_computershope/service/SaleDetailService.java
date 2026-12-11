package com.rith.java.developer.rith_computershope.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import com.rith.java.developer.rith_computershope.entity.SaleDetail;

public interface SaleDetailService {
	SaleDetail create(SaleDetail saleDetail);
	SaleDetail getById(Integer id);
	SaleDetail update(Integer id, SaleDetail saleDetailUpdated);
	Page<SaleDetail> getSaleDetails(Map<String, String> params);
	List<SaleDetail> getBySaleId(Integer saleId);
	List<SaleDetail> getByProductId(Integer productId);
	void deleteById(Integer id);
}

package com.rith.java.developer.rith_computershope.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rith.java.developer.rith_computershope.entity.SaleDetail;

public interface SaleDetailRepository extends JpaRepository<SaleDetail, Integer> {

	List<SaleDetail> findBySaleId(Integer saleId);

	List<SaleDetail> findByProductId(Integer productId);
}

package com.rith.java.developer.rith_computershope.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rith.java.developer.rith_computershope.entity.SaleDetail;

public interface SaleDetailRepository extends JpaRepository<SaleDetail, Integer> {

	List<SaleDetail> findBySaleId(Integer saleId);

	List<SaleDetail> findByProductId(Integer productId);

	Page<SaleDetail> findBySaleId(Integer saleId, Pageable pageable);

	Page<SaleDetail> findByProductId(Integer productId, Pageable pageable);
}

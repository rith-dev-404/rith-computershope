package com.rith.java.developer.rith_computershope.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rith.java.developer.rith_computershope.entity.ProductImportHistory;

public interface ProductImportRepository extends JpaRepository<ProductImportHistory, Integer> {

	List<ProductImportHistory> findByProductId(Integer productId);

	Page<ProductImportHistory> findByProductId(Integer productId, Pageable pageable);
}

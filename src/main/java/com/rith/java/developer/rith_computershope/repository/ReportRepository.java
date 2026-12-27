package com.rith.java.developer.rith_computershope.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.rith.java.developer.rith_computershope.entity.Report;

public interface ReportRepository extends JpaRepository<Report, Integer> {

	List<Report> findBySaleId(Integer saleId);

	Page<Report> findBySaleId(Integer saleId, Pageable pageable);
}

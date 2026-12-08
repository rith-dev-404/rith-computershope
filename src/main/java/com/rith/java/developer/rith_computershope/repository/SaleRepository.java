package com.rith.java.developer.rith_computershope.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rith.java.developer.rith_computershope.entity.Sale;

public interface SaleRepository extends JpaRepository<Sale, Integer> {

	List<Sale> findBySoldDateBetween(LocalDateTime start, LocalDateTime end);
}

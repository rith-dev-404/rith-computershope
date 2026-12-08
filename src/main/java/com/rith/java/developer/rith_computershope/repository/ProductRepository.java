package com.rith.java.developer.rith_computershope.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rith.java.developer.rith_computershope.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

	List<Product> findByColorId(Integer colorId);

	List<Product> findByModelId(Integer modelId);
}

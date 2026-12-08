package com.rith.java.developer.rith_computershope.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rith.java.developer.rith_computershope.entity.Color;

public interface ColorRepository extends JpaRepository<Color, Integer> {

	List<Color> findByNameLike(String name);
}

package com.rith.java.developer.rith_computershope.service;

import java.util.Map;

import org.springframework.data.domain.Page;

import com.rith.java.developer.rith_computershope.entity.Color;

public interface ColorService {
	Color create(Color color);
	Color getById(Integer id);
	Color update(Integer id, Color colorUpdated);
	Page<Color> getColors(Map<String, String> params);
	void deleteById(Integer id);
}

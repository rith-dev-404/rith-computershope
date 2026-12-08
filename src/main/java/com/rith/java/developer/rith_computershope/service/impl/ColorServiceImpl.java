package com.rith.java.developer.rith_computershope.service.impl;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.rith.java.developer.rith_computershope.entity.Color;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.ColorRepository;
import com.rith.java.developer.rith_computershope.service.ColorService;
import com.rith.java.developer.rith_computershope.service.util.PageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ColorServiceImpl implements ColorService {
	private final ColorRepository colorRepository;

	@Override
	public Color create(Color color) {
		return colorRepository.save(color);
	}

	@Override
	public Color getById(Integer id) {
		return colorRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Color", id));
	}

	@Override
	public Color update(Integer id, Color colorUpdated) {
		Color color = getById(id);
		color.setName(colorUpdated.getName());
		return colorRepository.save(color);
	}

	@Override
	public Page<Color> getColors(Map<String, String> params) {
		int pageLimit = PageUtil.DEFAULT_PAGE_LIMIT;
		if (params.containsKey(PageUtil.PAGE_LIMIT)) {
			pageLimit = Integer.parseInt(params.get(PageUtil.PAGE_LIMIT));
		}
		int pageNumber = PageUtil.DEFAULT_PAGE_NUMBER;
		if (params.containsKey(PageUtil.PAGE_NUMBER)) {
			pageNumber = Integer.parseInt(params.get(PageUtil.PAGE_NUMBER));
		}
		Pageable pageable = PageUtil.getPageable(pageNumber, pageLimit);
		return colorRepository.findAll(pageable);
	}

	@Override
	public void deleteById(Integer id) {
		Color color = getById(id);
		colorRepository.deleteById(color.getId());
	}
}

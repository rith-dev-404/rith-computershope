package com.rith.java.developer.rith_computershope.controller;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rith.java.developer.rith_computershope.dto.ColorDTO;
import com.rith.java.developer.rith_computershope.dto.PageDTO;
import com.rith.java.developer.rith_computershope.entity.Color;
import com.rith.java.developer.rith_computershope.mapper.ColorMapper;
import com.rith.java.developer.rith_computershope.service.ColorService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/colors")
@Tag(
		name = "Color Management",
		description = "APIs for managing color"
	)
public class ColorController {
	private final ColorService colorService;
	private final ColorMapper colorMapper;

	@PostMapping
	public ResponseEntity<?> createColor(@RequestBody ColorDTO colorDTO) {
		Color color = colorMapper.toColor(colorDTO);
		color = colorService.create(color);
		return ResponseEntity.ok(colorMapper.toColorDTO(color));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getColorById(@PathVariable Integer id) {
		Color color = colorService.getById(id);
		return ResponseEntity.ok(colorMapper.toColorDTO(color));
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateById(@PathVariable("id") Integer colorId, @RequestBody ColorDTO colorDTO) {
		Color color = colorMapper.toColor(colorDTO);
		Color colorUpdated = colorService.update(colorId, color);
		return ResponseEntity.ok(colorMapper.toColorDTO(colorUpdated));
	}

	@GetMapping
	public ResponseEntity<?> getColors(@RequestParam Map<String, String> params) {
		Page<Color> page = colorService.getColors(params);
		PageDTO pageDTO = new PageDTO(page);
		return ResponseEntity.ok(pageDTO);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteById(@PathVariable("id") Integer colorId) {
		colorService.deleteById(colorId);
		String response = "Color deleted successfully";
		return ResponseEntity.ok(response);
	}
}

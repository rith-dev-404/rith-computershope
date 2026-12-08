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

import com.rith.java.developer.rith_computershope.dto.PageDTO;
import com.rith.java.developer.rith_computershope.entity.Color;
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

	@PostMapping
	public ResponseEntity<?> createColor(@RequestBody Color color) {
		return ResponseEntity.ok(colorService.create(color));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getColorById(@PathVariable Integer id) {
		return ResponseEntity.ok(colorService.getById(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateById(@PathVariable("id") Integer colorId, @RequestBody Color color) {
		return ResponseEntity.ok(colorService.update(colorId, color));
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

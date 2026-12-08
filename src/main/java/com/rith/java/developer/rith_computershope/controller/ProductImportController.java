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
import com.rith.java.developer.rith_computershope.dto.ProductImportDTO;
import com.rith.java.developer.rith_computershope.entity.ProductImportHistory;
import com.rith.java.developer.rith_computershope.mapper.ProductImportMapper;
import com.rith.java.developer.rith_computershope.service.ProductImportService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/product-imports")
@Tag(
		name = "Product Import Management",
		description = "APIs for managing product import history"
	)
public class ProductImportController {
	private final ProductImportService productImportService;
	private final ProductImportMapper productImportMapper;

	@PostMapping
	public ResponseEntity<?> createProductImport(@RequestBody ProductImportDTO productImportDTO) {
		ProductImportHistory productImportHistory = productImportMapper.toProductImportHistory(productImportDTO);
		productImportHistory = productImportService.create(productImportHistory);
		return ResponseEntity.ok(productImportMapper.toProductImportDTO(productImportHistory));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getProductImportById(@PathVariable Integer id) {
		ProductImportHistory productImportHistory = productImportService.getById(id);
		return ResponseEntity.ok(productImportMapper.toProductImportDTO(productImportHistory));
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateById(@PathVariable("id") Integer productImportId,
			@RequestBody ProductImportDTO productImportDTO) {
		ProductImportHistory productImportHistory = productImportMapper.toProductImportHistory(productImportDTO);
		ProductImportHistory productImportUpdated = productImportService.update(productImportId, productImportHistory);
		return ResponseEntity.ok(productImportMapper.toProductImportDTO(productImportUpdated));
	}

	@GetMapping
	public ResponseEntity<?> getProductImports(@RequestParam Map<String, String> params) {
		Page<ProductImportHistory> page = productImportService.getProductImports(params);
		PageDTO pageDTO = new PageDTO(page);
		return ResponseEntity.ok(pageDTO);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteById(@PathVariable("id") Integer productImportId) {
		productImportService.deleteById(productImportId);
		String response = "Product import history deleted successfully";
		return ResponseEntity.ok(response);
	}
}

package com.


rith.java.developer.rith_computershope.controller;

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
import com.rith.java.developer.rith_computershope.dto.ProductDTO;
import com.rith.java.developer.rith_computershope.entity.Product;
import com.rith.java.developer.rith_computershope.mapper.ProductMapper;
import com.rith.java.developer.rith_computershope.service.ProductService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/products")
@Tag(
		name = "Product Management",
		description = "APIs for managing product"
	)
public class ProductController {
	private final ProductService productService;
	private final ProductMapper productMapper;

	@PostMapping
	public ResponseEntity<?> createProduct(@RequestBody ProductDTO productDTO) {
		Product product = productMapper.toProduct(productDTO);
		product = productService.create(product);
		return ResponseEntity.ok(productMapper.toProductDTO(product));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getProductById(@PathVariable Integer id) {
		Product product = productService.getById(id);
		return ResponseEntity.ok(productMapper.toProductDTO(product));
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateById(@PathVariable("id") Integer productId, @RequestBody ProductDTO productDTO) {
		Product product = productMapper.toProduct(productDTO);
		Product productUpdated = productService.update(productId, product);
		return ResponseEntity.ok(productMapper.toProductDTO(productUpdated));
	}

	@GetMapping
	public ResponseEntity<?> getProducts(@RequestParam Map<String, String> params) {
		Page<Product> page = productService.getProducts(params);
		PageDTO pageDTO = new PageDTO(page);
		return ResponseEntity.ok(pageDTO);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteById(@PathVariable("id") Integer productId) {
		productService.deleteById(productId);
		String response = "Product deleted successfully";
		return ResponseEntity.ok(response);
	}
}

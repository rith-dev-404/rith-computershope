package com.rith.java.developer.rith_computershope.controller;

import java.util.concurrent.TimeUnit;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rith.java.developer.rith_computershope.dto.ImageUploadDTO;
import com.rith.java.developer.rith_computershope.entity.ProductImage;
import com.rith.java.developer.rith_computershope.mapper.ProductImageMapper;
import com.rith.java.developer.rith_computershope.service.ProductImageService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/images")
@Tag(
		name = "Image Management",
		description = "Upload and serve product images"
	)
public class ImageController {
	private final ProductImageService productImageService;
	private final ProductImageMapper productImageMapper;

	@PostMapping
	public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {
		ProductImage image = productImageService.upload(file);
		ImageUploadDTO response = productImageMapper.toImageUploadDTO(image);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<byte[]> getImage(@PathVariable Integer id) {
		ProductImage image = productImageService.getById(id);

		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(image.getContentType()))
				.cacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic().immutable())
				.body(image.getData());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteById(@PathVariable Integer id) {
		productImageService.deleteById(id);
		return ResponseEntity.ok("Image deleted successfully");
	}
}

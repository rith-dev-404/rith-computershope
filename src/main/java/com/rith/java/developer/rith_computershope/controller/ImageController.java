package com.rith.java.developer.rith_computershope.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rith.java.developer.rith_computershope.dto.ImageUploadDTO;
import com.rith.java.developer.rith_computershope.entity.ProductImage;
import com.rith.java.developer.rith_computershope.exception.ApiException;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.ProductImageRepository;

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
	private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;

	private final ProductImageRepository productImageRepository;

	@PostMapping
	public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Image file is required");
		}

		String contentType = file.getContentType();
		if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Only image files are allowed");
		}

		if (file.getSize() > MAX_IMAGE_BYTES) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Image must be 5 MB or smaller");
		}

		ProductImage image = new ProductImage();
		image.setFileName(cleanFileName(file.getOriginalFilename()));
		image.setContentType(contentType);
		image.setTimeCreated(LocalDateTime.now());
		try {
			image.setData(file.getBytes());
		} catch (IOException e) {
			throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read the uploaded image");
		}

		image = productImageRepository.save(image);
		ImageUploadDTO response = new ImageUploadDTO(
				image.getId(),
				"/images/" + image.getId(),
				image.getFileName());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<byte[]> getImage(@PathVariable Integer id) {
		ProductImage image = productImageRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("ProductImage", id));

		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(image.getContentType()))
				.cacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic().immutable())
				.body(image.getData());
	}

	private String cleanFileName(String originalFileName) {
		if (originalFileName == null || originalFileName.isBlank()) {
			return "image";
		}
		String fileName = originalFileName.replace("\\", "/");
		int slash = fileName.lastIndexOf('/');
		return slash >= 0 ? fileName.substring(slash + 1) : fileName;
	}
}

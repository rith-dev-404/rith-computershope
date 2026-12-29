package com.rith.java.developer.rith_computershope.service.impl;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rith.java.developer.rith_computershope.entity.ProductImage;
import com.rith.java.developer.rith_computershope.exception.ApiException;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.ProductImageRepository;
import com.rith.java.developer.rith_computershope.service.ProductImageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductImageServiceImpl implements ProductImageService {
	private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;

	private final ProductImageRepository productImageRepository;

	@Override
	public ProductImage upload(MultipartFile file) {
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

		return productImageRepository.save(image);
	}

	@Override
	public ProductImage getById(Integer id) {
		return productImageRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("ProductImage", id));
	}

	@Override
	public void deleteById(Integer id) {
		ProductImage image = getById(id);
		productImageRepository.deleteById(image.getId());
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

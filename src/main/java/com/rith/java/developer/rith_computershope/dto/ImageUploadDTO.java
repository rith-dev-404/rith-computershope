package com.rith.java.developer.rith_computershope.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImageUploadDTO {
	private Integer id;
	private String path;
	private String fileName;
}

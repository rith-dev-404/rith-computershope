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
import com.rith.java.developer.rith_computershope.dto.SaleDetailDTO;
import com.rith.java.developer.rith_computershope.entity.SaleDetail;
import com.rith.java.developer.rith_computershope.mapper.SaleDetailMapper;
import com.rith.java.developer.rith_computershope.service.SaleDetailService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/sale-details")
@Tag(
		name = "Sale Detail Management",
		description = "APIs for managing sale details"
	)
public class SaleDetailController {
	private final SaleDetailService saleDetailService;
	private final SaleDetailMapper saleDetailMapper;

	@PostMapping
	public ResponseEntity<?> createSaleDetail(@RequestBody SaleDetailDTO saleDetailDTO) {
		SaleDetail saleDetail = saleDetailMapper.toSaleDetail(saleDetailDTO);
		saleDetail = saleDetailService.create(saleDetail);
		return ResponseEntity.ok(saleDetailMapper.toSaleDetailDTO(saleDetail));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getSaleDetailById(@PathVariable Integer id) {
		SaleDetail saleDetail = saleDetailService.getById(id);
		return ResponseEntity.ok(saleDetailMapper.toSaleDetailDTO(saleDetail));
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateById(@PathVariable("id") Integer saleDetailId,
			@RequestBody SaleDetailDTO saleDetailDTO) {
		SaleDetail saleDetail = saleDetailMapper.toSaleDetail(saleDetailDTO);
		SaleDetail saleDetailUpdated = saleDetailService.update(saleDetailId, saleDetail);
		return ResponseEntity.ok(saleDetailMapper.toSaleDetailDTO(saleDetailUpdated));
	}

	@GetMapping
	public ResponseEntity<?> getSaleDetails(@RequestParam Map<String, String> params) {
		Page<SaleDetail> page = saleDetailService.getSaleDetails(params);
		PageDTO pageDTO = new PageDTO(page);
		return ResponseEntity.ok(pageDTO);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteById(@PathVariable("id") Integer saleDetailId) {
		saleDetailService.deleteById(saleDetailId);
		String response = "Sale detail deleted successfully";
		return ResponseEntity.ok(response);
	}
}

package com.rith.java.developer.rith_computershope.controller;

import java.util.List;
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
import com.rith.java.developer.rith_computershope.dto.SaleDTO;
import com.rith.java.developer.rith_computershope.dto.SaleDetailDTO;
import com.rith.java.developer.rith_computershope.entity.Sale;
import com.rith.java.developer.rith_computershope.entity.SaleDetail;
import com.rith.java.developer.rith_computershope.mapper.SaleDetailMapper;
import com.rith.java.developer.rith_computershope.mapper.SaleMapper;
import com.rith.java.developer.rith_computershope.service.SaleDetailService;
import com.rith.java.developer.rith_computershope.service.SaleService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/sales")
@Tag(
		name = "Sale Management",
		description = "APIs for managing sales"
	)
public class SaleController {
	private final SaleService saleService;
	private final SaleDetailService saleDetailService;
	private final SaleMapper saleMapper;
	private final SaleDetailMapper saleDetailMapper;

	@PostMapping
	public ResponseEntity<?> createSale(@RequestBody SaleDTO saleDTO) {
		Sale sale = saleMapper.toSale(saleDTO);
		sale = saleService.create(sale);
		return ResponseEntity.ok(saleMapper.toSaleDTO(sale));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getSaleById(@PathVariable Integer id) {
		Sale sale = saleService.getById(id);
		return ResponseEntity.ok(saleMapper.toSaleDTO(sale));
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateById(@PathVariable("id") Integer saleId, @RequestBody SaleDTO saleDTO) {
		Sale sale = saleMapper.toSale(saleDTO);
		Sale saleUpdated = saleService.update(saleId, sale);
		return ResponseEntity.ok(saleMapper.toSaleDTO(saleUpdated));
	}

	@GetMapping
	public ResponseEntity<?> getSales(@RequestParam Map<String, String> params) {
		Page<Sale> page = saleService.getSales(params);
		PageDTO pageDTO = new PageDTO(page);
		return ResponseEntity.ok(pageDTO);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteById(@PathVariable("id") Integer saleId) {
		saleService.deleteById(saleId);
		String response = "Sale deleted successfully";
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{id}/details")
	public ResponseEntity<?> getSaleDetailsBySale(@PathVariable("id") Integer saleId) {
		List<SaleDetail> saleDetails = saleDetailService.getBySaleId(saleId);
		List<SaleDetailDTO> saleDetailDTOs = saleDetails.stream()
				.map(saleDetail -> saleDetailMapper.toSaleDetailDTO(saleDetail))
				.toList();
		return ResponseEntity.ok(saleDetailDTOs);
	}
}

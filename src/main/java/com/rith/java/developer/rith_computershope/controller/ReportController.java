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
import com.rith.java.developer.rith_computershope.dto.ReportDTO;
import com.rith.java.developer.rith_computershope.entity.Report;
import com.rith.java.developer.rith_computershope.mapper.ReportMapper;
import com.rith.java.developer.rith_computershope.service.ReportService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/reports")
@Tag(
		name = "Report Management",
		description = "APIs for managing sales reports"
	)
public class ReportController {
	private final ReportService reportService;
	private final ReportMapper reportMapper;

	@PostMapping
	public ResponseEntity<?> createReport(@RequestBody ReportDTO reportDTO) {
		Report report = reportMapper.toReport(reportDTO);
		report = reportService.create(report);
		return ResponseEntity.ok(reportMapper.toReportDTO(report));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getReportById(@PathVariable Integer id) {
		Report report = reportService.getById(id);
		return ResponseEntity.ok(reportMapper.toReportDTO(report));
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateById(@PathVariable("id") Integer reportId,
			@RequestBody ReportDTO reportDTO) {
		Report report = reportMapper.toReport(reportDTO);
		Report reportUpdated = reportService.update(reportId, report);
		return ResponseEntity.ok(reportMapper.toReportDTO(reportUpdated));
	}

	@GetMapping
	public ResponseEntity<?> getReports(@RequestParam Map<String, String> params) {
		Page<Report> page = reportService.getReports(params);
		PageDTO pageDTO = new PageDTO(page);
		return ResponseEntity.ok(pageDTO);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteById(@PathVariable("id") Integer reportId) {
		reportService.deleteById(reportId);
		String response = "Report deleted successfully";
		return ResponseEntity.ok(response);
	}
}

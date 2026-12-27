package com.rith.java.developer.rith_computershope.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import com.rith.java.developer.rith_computershope.entity.Report;

public interface ReportService {
	Report create(Report report);
	Report getById(Integer id);
	Report update(Integer id, Report reportUpdated);
	Page<Report> getReports(Map<String, String> params);
	List<Report> getBySaleId(Integer saleId);
	void deleteById(Integer id);
}

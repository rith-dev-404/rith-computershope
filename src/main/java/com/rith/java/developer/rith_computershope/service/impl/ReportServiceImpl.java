package com.rith.java.developer.rith_computershope.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.rith.java.developer.rith_computershope.entity.Report;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.ReportRepository;
import com.rith.java.developer.rith_computershope.service.ReportService;
import com.rith.java.developer.rith_computershope.service.util.PageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
	private static final String SALE_ID = "saleId";

	private final ReportRepository reportRepository;

	@Override
	public Report create(Report report) {
		return reportRepository.save(report);
	}

	@Override
	public Report getById(Integer id) {
		return reportRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Report", id));
	}

	@Override
	public Report update(Integer id, Report reportUpdated) {
		Report report = getById(id);
		report.setReportDate(reportUpdated.getReportDate());
		report.setSale(reportUpdated.getSale());
		report.setTotalAmount(reportUpdated.getTotalAmount());
		report.setTotalUnit(reportUpdated.getTotalUnit());
		report.setNote(reportUpdated.getNote());
		return reportRepository.save(report);
	}

	@Override
	public Page<Report> getReports(Map<String, String> params) {
		int pageLimit = PageUtil.DEFAULT_PAGE_LIMIT;
		if (params.containsKey(PageUtil.PAGE_LIMIT)) {
			pageLimit = Integer.parseInt(params.get(PageUtil.PAGE_LIMIT));
		}
		int pageNumber = PageUtil.DEFAULT_PAGE_NUMBER;
		if (params.containsKey(PageUtil.PAGE_NUMBER)) {
			pageNumber = Integer.parseInt(params.get(PageUtil.PAGE_NUMBER));
		}
		Pageable pageable = PageUtil.getPageable(pageNumber, pageLimit);

		if (params.containsKey(SALE_ID)) {
			return reportRepository.findBySaleId(Integer.parseInt(params.get(SALE_ID)), pageable);
		}
		return reportRepository.findAll(pageable);
	}

	@Override
	public List<Report> getBySaleId(Integer saleId) {
		return reportRepository.findBySaleId(saleId);
	}

	@Override
	public void deleteById(Integer id) {
		Report report = getById(id);
		reportRepository.deleteById(report.getId());
	}
}

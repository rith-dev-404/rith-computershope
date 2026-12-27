package com.rith.java.developer.rith_computershope.service.impl;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.rith.java.developer.rith_computershope.entity.ProductImportHistory;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.ProductImportRepository;
import com.rith.java.developer.rith_computershope.service.ProductImportService;
import com.rith.java.developer.rith_computershope.service.util.PageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductImportServiceImpl implements ProductImportService {
	private static final String PRODUCT_ID = "productId";

	private final ProductImportRepository productImportRepository;

	@Override
	public ProductImportHistory create(ProductImportHistory productImportHistory) {
		return productImportRepository.save(productImportHistory);
	}

	@Override
	public ProductImportHistory getById(Integer id) {
		return productImportRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("ProductImportHistory", id));
	}

	@Override
	public ProductImportHistory update(Integer id, ProductImportHistory productImportUpdated) {
		ProductImportHistory productImportHistory = getById(id);
		productImportHistory.setDateImport(productImportUpdated.getDateImport());
		productImportHistory.setImportUnit(productImportUpdated.getImportUnit());
		productImportHistory.setPricePerUnit(productImportUpdated.getPricePerUnit());
		productImportHistory.setProduct(productImportUpdated.getProduct());
		return productImportRepository.save(productImportHistory);
	}

	@Override
	public Page<ProductImportHistory> getProductImports(Map<String, String> params) {
		int pageLimit = PageUtil.DEFAULT_PAGE_LIMIT;
		if (params.containsKey(PageUtil.PAGE_LIMIT)) {
			pageLimit = Integer.parseInt(params.get(PageUtil.PAGE_LIMIT));
		}
		int pageNumber = PageUtil.DEFAULT_PAGE_NUMBER;
		if (params.containsKey(PageUtil.PAGE_NUMBER)) {
			pageNumber = Integer.parseInt(params.get(PageUtil.PAGE_NUMBER));
		}
		Pageable pageable = PageUtil.getPageable(pageNumber, pageLimit);
		if (params.containsKey(PRODUCT_ID)) {
			return productImportRepository.findByProductId(Integer.parseInt(params.get(PRODUCT_ID)), pageable);
		}
		return productImportRepository.findAll(pageable);
	}

	@Override
	public void deleteById(Integer id) {
		ProductImportHistory productImportHistory = getById(id);
		productImportRepository.deleteById(productImportHistory.getId());
	}
}

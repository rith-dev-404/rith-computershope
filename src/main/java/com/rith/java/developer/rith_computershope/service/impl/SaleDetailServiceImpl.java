package com.rith.java.developer.rith_computershope.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.rith.java.developer.rith_computershope.entity.SaleDetail;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.SaleDetailRepository;
import com.rith.java.developer.rith_computershope.service.SaleDetailService;
import com.rith.java.developer.rith_computershope.service.util.PageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SaleDetailServiceImpl implements SaleDetailService {
	private static final String SALE_ID = "saleId";
	private static final String PRODUCT_ID = "productId";

	private final SaleDetailRepository saleDetailRepository;

	@Override
	public SaleDetail create(SaleDetail saleDetail) {
		return saleDetailRepository.save(saleDetail);
	}

	@Override
	public SaleDetail getById(Integer id) {
		return saleDetailRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("SaleDetail", id));
	}

	@Override
	public SaleDetail update(Integer id, SaleDetail saleDetailUpdated) {
		SaleDetail saleDetail = getById(id);
		saleDetail.setSale(saleDetailUpdated.getSale());
		saleDetail.setProduct(saleDetailUpdated.getProduct());
		saleDetail.setAmount(saleDetailUpdated.getAmount());
		saleDetail.setUnit(saleDetailUpdated.getUnit());
		return saleDetailRepository.save(saleDetail);
	}

	@Override
	public Page<SaleDetail> getSaleDetails(Map<String, String> params) {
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
			return saleDetailRepository.findBySaleId(Integer.parseInt(params.get(SALE_ID)), pageable);
		}
		if (params.containsKey(PRODUCT_ID)) {
			return saleDetailRepository.findByProductId(Integer.parseInt(params.get(PRODUCT_ID)), pageable);
		}
		return saleDetailRepository.findAll(pageable);
	}

	@Override
	public List<SaleDetail> getBySaleId(Integer saleId) {
		return saleDetailRepository.findBySaleId(saleId);
	}

	@Override
	public List<SaleDetail> getByProductId(Integer productId) {
		return saleDetailRepository.findByProductId(productId);
	}

	@Override
	public void deleteById(Integer id) {
		SaleDetail saleDetail = getById(id);
		saleDetailRepository.deleteById(saleDetail.getId());
	}
}

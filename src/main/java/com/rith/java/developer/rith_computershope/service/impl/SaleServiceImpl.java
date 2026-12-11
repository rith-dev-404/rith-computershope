package com.rith.java.developer.rith_computershope.service.impl;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.rith.java.developer.rith_computershope.entity.Sale;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.SaleRepository;
import com.rith.java.developer.rith_computershope.service.SaleService;
import com.rith.java.developer.rith_computershope.service.util.PageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SaleServiceImpl implements SaleService {
	private final SaleRepository saleRepository;

	@Override
	public Sale create(Sale sale) {
		return saleRepository.save(sale);
	}

	@Override
	public Sale getById(Integer id) {
		return saleRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Sale", id));
	}

	@Override
	public Sale update(Integer id, Sale saleUpdated) {
		Sale sale = getById(id);
		sale.setSoldDate(saleUpdated.getSoldDate());
		return saleRepository.save(sale);
	}

	@Override
	public Page<Sale> getSales(Map<String, String> params) {
		int pageLimit = PageUtil.DEFAULT_PAGE_LIMIT;
		if (params.containsKey(PageUtil.PAGE_LIMIT)) {
			pageLimit = Integer.parseInt(params.get(PageUtil.PAGE_LIMIT));
		}
		int pageNumber = PageUtil.DEFAULT_PAGE_NUMBER;
		if (params.containsKey(PageUtil.PAGE_NUMBER)) {
			pageNumber = Integer.parseInt(params.get(PageUtil.PAGE_NUMBER));
		}
		Pageable pageable = PageUtil.getPageable(pageNumber, pageLimit);
		return saleRepository.findAll(pageable);
	}

	@Override
	public void deleteById(Integer id) {
		Sale sale = getById(id);
		saleRepository.deleteById(sale.getId());
	}
}

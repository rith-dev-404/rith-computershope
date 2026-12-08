package com.rith.java.developer.rith_computershope.service.impl;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.rith.java.developer.rith_computershope.entity.Product;
import com.rith.java.developer.rith_computershope.exception.ResourceNotFoundException;
import com.rith.java.developer.rith_computershope.repository.ProductRepository;
import com.rith.java.developer.rith_computershope.service.ProductService;
import com.rith.java.developer.rith_computershope.service.util.PageUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
	private final ProductRepository productRepository;

	@Override
	public Product create(Product product) {
		return productRepository.save(product);
	}

	@Override
	public Product getById(Integer id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Product", id));
	}

	@Override
	public Product update(Integer id, Product productUpdated) {
		Product product = getById(id);
		product.setName(productUpdated.getName());
		product.setAvailableUnit(productUpdated.getAvailableUnit());
		product.setImagePath(productUpdated.getImagePath());
		product.setSaleUnitPrice(productUpdated.getSaleUnitPrice());
		product.setColor(productUpdated.getColor());
		product.setModel(productUpdated.getModel());
		return productRepository.save(product);
	}

	@Override
	public Page<Product> getProducts(Map<String, String> params) {
		int pageLimit = PageUtil.DEFAULT_PAGE_LIMIT;
		if (params.containsKey(PageUtil.PAGE_LIMIT)) {
			pageLimit = Integer.parseInt(params.get(PageUtil.PAGE_LIMIT));
		}
		int pageNumber = PageUtil.DEFAULT_PAGE_NUMBER;
		if (params.containsKey(PageUtil.PAGE_NUMBER)) {
			pageNumber = Integer.parseInt(params.get(PageUtil.PAGE_NUMBER));
		}
		Pageable pageable = PageUtil.getPageable(pageNumber, pageLimit);
		return productRepository.findAll(pageable);
	}

	@Override
	public void deleteById(Integer id) {
		Product product = getById(id);
		productRepository.deleteById(product.getId());
	}
}

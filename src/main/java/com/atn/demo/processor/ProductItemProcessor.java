package com.atn.demo.processor;

import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemProcessor;

import com.atn.demo.domain.Product;

public class ProductItemProcessor implements ItemProcessor<Product, Product> {

	@Override
	public @Nullable Product process(Product product) throws Exception {
		if (product.getQuantity() == 0) {
			return null; // do not store if quantity
							// is zero
		}
		if (product.getQuantity() < 10) {
			product.setPrice(product.getPrice() * 1.02);
		} // increase price by 2%
		return product;
	}

}

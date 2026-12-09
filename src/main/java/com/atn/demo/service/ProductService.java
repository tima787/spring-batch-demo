package com.atn.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.atn.demo.domain.Product;
import com.atn.demo.repository.ProductRepository;

@Service
public class ProductService {

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public Product createProduct(Product product) {
		return productRepository.save(product);
	}

	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}

	public Product getProductById(Long id) {
		return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
	}

	public Product updateProduct(Long id, Product productDetails) {

		Product product = getProductById(id);

		product.setName(productDetails.getName());
		product.setCategory(productDetails.getCategory());
		product.setPrice(productDetails.getPrice());
		product.setQuantity(productDetails.getQuantity());

		return productRepository.save(product);
	}

	public void deleteProduct(Long id) {

		Product product = getProductById(id);

		productRepository.delete(product);
	}
}

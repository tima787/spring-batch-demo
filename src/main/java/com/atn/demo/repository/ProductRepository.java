package com.atn.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.atn.demo.domain.Product;

public interface ProductRepository extends JpaRepository<Product, Long>{

}

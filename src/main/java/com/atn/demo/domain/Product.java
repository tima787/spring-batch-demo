package com.atn.demo.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

	 @Id
	 @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id_seq_gen")
	 @SequenceGenerator(name = "id_seq_gen", sequenceName = "id_seq", allocationSize = 1)
	 private Long productId;
	 private String name;
	 private String category;
	 private Long quantity;
     private Double price;
     
     public double getPrice() {
    	 return BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP).doubleValue();
     }
}

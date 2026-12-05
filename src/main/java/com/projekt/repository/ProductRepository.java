package com.projekt.repository;

import com.projekt.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    List<Product> findAllByOrderByNameAsc();
}

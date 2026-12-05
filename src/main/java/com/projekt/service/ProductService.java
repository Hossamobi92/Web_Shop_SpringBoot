package com.projekt.service;

import com.projekt.dto.ProductRequest;
import com.projekt.exception.ResourceNotFoundException;
import com.projekt.model.Product;
import com.projekt.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Product> search(String name) {
        if (name == null || name.isBlank()) {
            return findAll();
        }
        return productRepository.findByNameContainingIgnoreCaseOrderByNameAsc(name.trim());
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produkt mit ID " + id + " nicht gefunden."));
    }

    @Transactional
    public Product create(ProductRequest request) {
        Product product = new Product();
        apply(product, request);
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, ProductRequest request) {
        Product product = findById(id);
        apply(product, request);
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        productRepository.delete(product);
    }

    private void apply(Product product, ProductRequest request) {
        product.setName(request.name().trim());
        String description = request.description();
        product.setDescription(description == null || description.isBlank() ? null : description.trim());
        product.setPrice(request.price());
    }
}

package com.projekt.controller;

import com.projekt.dto.ProductRequest;
import com.projekt.dto.ProductResponse;
import com.projekt.model.Product;
import com.projekt.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Produkt-API. Lesen ist öffentlich, Schreiben nur für Admins (siehe SecurityConfig).
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /api/products – alle Produkte */
    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.findAll().stream().map(ProductResponse::from).toList();
    }

    /** GET /api/products/search?name=maus – Suche nach Namen */
    @GetMapping("/search")
    public List<ProductResponse> search(@RequestParam(name = "name", required = false) String name) {
        return productService.search(name).stream().map(ProductResponse::from).toList();
    }

    /** GET /api/products/{id} – ein Produkt */
    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        return ProductResponse.from(productService.findById(id));
    }

    /** POST /api/products – Produkt anlegen (Admin) */
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        Product product = productService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(product.getId()).toUri();
        return ResponseEntity.created(location).body(ProductResponse.from(product));
    }

    /** PUT /api/products/{id} – Produkt ändern (Admin) */
    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ProductResponse.from(productService.update(id, request));
    }

    /** DELETE /api/products/{id} – Produkt löschen (Admin) */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

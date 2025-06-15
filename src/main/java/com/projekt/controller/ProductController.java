package com.projekt.controller;


import com.projekt.model.Product;
import com.projekt.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")

public class ProductController {

      @Autowired
    private ProductRepository productRepository; // zugriff auf Datenbank

     @PostMapping
    public ResponseEntity<String> createProduct(@Valid @RequestBody Product product){
         if (!isAdmin()){
             return ResponseEntity.status(403).body("zugriff nicht erlaubt");
         }
         productRepository.save(product);  // in Datenbank speichern
         return ResponseEntity.ok("Produkt gespeichert ");
     }

     @GetMapping
    public List<Product> getAllproducts(){
         return productRepository.findAll();
     }

     @DeleteMapping
    public ResponseEntity<String> deleteProduct(@PathVariable Long id){
         if(!isAdmin()){
             return ResponseEntity.status(403).body("du darfst nicht löschen");
         }
         productRepository.deleteById(id);
         return ResponseEntity.ok("Produkt gelöscht");
     }

     private boolean isAdmin(){
         return true;

     }
     @GetMapping("/search")
     public List<Product> searchProducts(@RequestParam String name) {
         return productRepository.findByNameContainingIgnoreCase(name);

     }
}

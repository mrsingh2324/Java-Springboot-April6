package com.demo.product.controller;

import com.demo.product.model.Product;
import com.demo.product.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Product Microservice
 *
 * Teaching Points (Microservices):
 *  - This is ONE microservice responsible ONLY for products
 *  - It has its OWN database (H2 or Cassandra)
 *  - Other services (like Order Service) call this via HTTP, not direct DB access
 *  - Each service can be scaled independently
 *
 * Endpoints:
 *   GET    /api/products          → list all
 *   GET    /api/products/{id}     → get one
 *   POST   /api/products          → create
 *   PUT    /api/products/{id}     → update
 *   DELETE /api/products/{id}     → delete
 *   GET    /api/products/search?name=Laptop → search by name
 *   GET    /api/products/instock  → find in-stock products
 */
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")   // Allow frontend/other services to call this
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // GET all products
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
        // JPA:       SELECT * FROM products
        // Cassandra: SELECT * FROM products  ← same! but full table scan differs in behavior
    }

    // GET single product by ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        // JPA:       SELECT * FROM products WHERE id = ?
        // Cassandra: SELECT * FROM products WHERE id = ?  ← same syntax, but id must be UUID
    }

    // POST create product
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product createProduct(@RequestBody Product product) {
        return productRepository.save(product);
        // JPA:       INSERT INTO products (name, price, stock) VALUES (?, ?, ?)
        // Cassandra: INSERT INTO products (id, name, price, stock) VALUES (uuid(), ?, ?, ?)
    }

    // PUT update product
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product updated) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setName(updated.getName());
                    product.setPrice(updated.getPrice());
                    product.setStock(updated.getStock());
                    return ResponseEntity.ok(productRepository.save(product));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE product
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        // JPA:       DELETE FROM products WHERE id = ?
        // Cassandra: DELETE FROM products WHERE id = ?  ← same!
    }

    // Search by name
    @GetMapping("/search")
    public List<Product> searchByName(@RequestParam String name) {
        return productRepository.findByName(name);
        // JPA:       SELECT * FROM products WHERE name = ?
        // Cassandra: Needs ALLOW FILTERING or secondary index — big difference!
    }

    // Get in-stock products
    @GetMapping("/instock")
    public List<Product> getInStock() {
        return productRepository.findInStock();
    }
}

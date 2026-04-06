package com.demo.product;

import com.demo.product.model.Product;
import com.demo.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Product Microservice — Entrypoint
 *
 * Teaching Points:
 *  - Runs on port 8081 (each microservice has its own port)
 *  - Completely independent — has its own DB, its own logic
 *  - The CommandLineRunner seeds demo data on startup
 */
@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
        System.out.println("\n✅ Product Service running on http://localhost:8081");
        System.out.println("📊 H2 Console: http://localhost:8081/h2-console");
        System.out.println("🔗 API: http://localhost:8081/api/products\n");
    }

    /**
     * Seeds some demo data so students can test immediately
     */
    @Bean
    CommandLineRunner seedData(ProductRepository repo) {
        return args -> {
            repo.save(new Product(null, "Laptop",  999.99, 50));
            repo.save(new Product(null, "Mouse",    29.99, 200));
            repo.save(new Product(null, "Keyboard", 79.99, 150));
            repo.save(new Product(null, "Monitor", 349.99, 30));
            System.out.println("✅ Seeded 4 sample products into H2 DB");
        };
    }
}

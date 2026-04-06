package com.demo.order;

import com.demo.order.model.Order;
import com.demo.order.repository.OrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * Order Microservice — Entrypoint
 *
 * Teaching Points:
 *  - Runs on port 8082 (separate from Product Service on 8081)
 *  - Has its own H2 database (separate from Product Service!)
 *  - Uses RestTemplate to communicate with Product Service
 */
@SpringBootApplication
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
        System.out.println("\n✅ Order Service running on http://localhost:8082");
        System.out.println("📊 H2 Console: http://localhost:8082/h2-console");
        System.out.println("🔗 API: http://localhost:8082/api/orders");
        System.out.println("💡 Start Product Service first on port 8081!\n");
    }

    /**
     * RestTemplate is used to call other microservices via HTTP
     * In production, you'd use WebClient or a service mesh
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    CommandLineRunner seedOrders(OrderRepository repo) {
        return args -> {
            // These reference product IDs from Product Service (1=Laptop, 2=Mouse)
            repo.save(new Order(null, 1L, "Alice",   1, 999.99, "CONFIRMED", null));
            repo.save(new Order(null, 2L, "Bob",     3, 89.97,  "PENDING",   null));
            repo.save(new Order(null, 1L, "Charlie", 2, 1999.98,"SHIPPED",   null));
            System.out.println("✅ Seeded 3 sample orders into H2 DB");
        };
    }
}

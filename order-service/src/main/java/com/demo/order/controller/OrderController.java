package com.demo.order.controller;

import com.demo.order.model.Order;
import com.demo.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Order Service Controller
 *
 * Teaching Points (Microservices):
 *  - This service manages ORDERS only
 *  - It calls Product Service via HTTP to fetch product details
 *  - This is the core of microservices: services talk to each other over network
 *  - Each service owns its data — no shared database!
 *
 * Monolith vs Microservice comparison:
 *
 * MONOLITH: OrderService directly queries ProductRepository
 *   List<Product> products = productRepository.findAll();  ← shared DB access
 *
 * MICROSERVICE: OrderService calls Product Service HTTP endpoint
 *   Product product = restTemplate.getForObject(productUrl, Product.class);  ← HTTP call
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    public OrderController(OrderRepository orderRepository, RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
    }

    @Value("${product-service.url}")
    private String productServiceUrl;

    // GET all orders
    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // GET order by ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST create order
     *
     * KEY MICROSERVICE CONCEPT:
     * Instead of joining tables in SQL, we call Product Service via HTTP!
     *
     * Monolith would do:
     *   SELECT p.price FROM products p WHERE p.id = ?   ← direct DB query
     *
     * Microservice does:
     *   HTTP GET http://product-service:8081/api/products/{id}   ← API call
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> createOrder(@RequestBody Order order) {
        try {
            // Call Product Service to get product details (microservice communication!)
            String productUrl = productServiceUrl + "/api/products/" + order.getProductId();
            Map<?, ?> product = restTemplate.getForObject(productUrl, Map.class);

            if (product == null) {
                return ResponseEntity.badRequest().body("Product not found");
            }

            // Calculate total price using data from Product Service
            Double price = (Double) product.get("price");
            order.setTotalPrice(price * order.getQuantity());

            Order saved = orderRepository.save(order);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Product Service unavailable: " + e.getMessage());
        }
    }

    // GET orders with full product details (shows inter-service data fetching)
    @GetMapping("/with-product-details")
    public List<Map<String, Object>> getOrdersWithDetails() {
        List<Order> orders = orderRepository.findAll();

        return orders.stream().map(order -> {
            Map<String, Object> result = new HashMap<>();
            result.put("order", order);

            try {
                // For each order, call Product Service to enrich with product data
                String productUrl = productServiceUrl + "/api/products/" + order.getProductId();
                Object product = restTemplate.getForObject(productUrl, Object.class);
                result.put("product", product);
            } catch (Exception e) {
                result.put("product", "Product Service unavailable");
            }

            return result;
        }).toList();
    }

    // GET orders by customer
    @GetMapping("/customer/{name}")
    public List<Order> getByCustomer(@PathVariable String name) {
        return orderRepository.findByCustomerName(name);
    }

    // GET orders by status
    @GetMapping("/status/{status}")
    public List<Order> getByStatus(@PathVariable String status) {
        return orderRepository.findByStatus(status);
    }

    // PUT update order status
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestParam String status) {
        return orderRepository.findById(id).map(order -> {
            order.setStatus(status);
            return ResponseEntity.ok(orderRepository.save(order));
        }).orElse(ResponseEntity.notFound().build());
    }
}

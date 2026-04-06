package com.demo.order.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * PHASE 1: Order entity using JPA + H2
 *
 * Teaching Points:
 *  - This is a SEPARATE entity in a SEPARATE database
 *  - Notice: no JOIN to Product table — that's microservice design!
 *  - We only store productId (a reference), not the full product object
 *  - To get product details, we call Product Service via HTTP
 *
 * ----------------------------------------------------------------
 * PHASE 2 COMPARISON: Cassandra
 *
 * @Table("orders")
 * public class Order {
 *   @PrimaryKeyClass
 *   public static class OrderKey implements Serializable {
 *     @PrimaryKeyColumn(ordinal=0, type=PARTITIONED)
 *     private String customerId;       // Partition key — all orders by customer on same node
 *     @PrimaryKeyColumn(ordinal=1, type=CLUSTERED)
 *     private UUID orderId;            // Clustering column — sorted within partition
 *   }
 *   // This design allows: "get all orders for customer X" in O(1)
 *   // Cassandra tables are designed around QUERY PATTERNS, not normalization!
 * }
 * ----------------------------------------------------------------
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;         // Reference to product (not a FK join!)

    private String customerName;

    private Integer quantity;

    private Double totalPrice;

    private String status;          // PENDING, CONFIRMED, SHIPPED

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) this.status = "PENDING";
    }

    public Order() {
    }

    public Order(Long id, Long productId, String customerName, Integer quantity, Double totalPrice, String status, LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.customerName = customerName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

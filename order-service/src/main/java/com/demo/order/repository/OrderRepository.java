package com.demo.order.repository;

import com.demo.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * PHASE 1: Order JPA Repository
 *
 * ----------------------------------------------------------------
 * PHASE 2 COMPARISON: Cassandra Repository
 *
 * public interface OrderRepository
 *         extends CassandraRepository<Order, OrderKey> {
 *
 *   // In Cassandra, queries MUST align with the table's primary key design
 *   // If customerId is the partition key, this works efficiently:
 *   List<Order> findByCustomerName(String customerName);
 *
 *   // But this would require ALLOW FILTERING (full table scan — bad!):
 *   // List<Order> findByStatus(String status);  ← AVOID in Cassandra
 *
 *   // Cassandra design principle: one table per query pattern!
 * }
 * ----------------------------------------------------------------
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerName(String customerName);

    List<Order> findByStatus(String status);

    List<Order> findByProductId(Long productId);
}

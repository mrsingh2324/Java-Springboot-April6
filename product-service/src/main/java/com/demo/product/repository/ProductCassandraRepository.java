package com.demo.product.repository;

import com.demo.product.model.ProductCassandra;
import org.springframework.data.cassandra.repository.AllowFiltering;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;

import java.util.List;
import java.util.UUID;

/**
 * PHASE 2: Cassandra Repository
 *
 * COMPARE WITH ProductRepository (JPA version):
 *
 * JPA:       extends JpaRepository<Product, Long>
 * Cassandra: extends CassandraRepository<ProductCassandra, UUID>
 *                                                            ^^^
 *                                                    UUID not Long!
 *
 * IMPORTANT CASSANDRA RULES:
 *
 * 1. You can ALWAYS query by primary key (fast, O(1)):
 *    findById(UUID id) ← works great
 *
 * 2. Querying by non-primary-key columns requires either:
 *    a) @AllowFiltering  — full table scan, avoid in production!
 *    b) Secondary index  — add @Indexed to the column
 *    c) Redesign table   — make that column part of the primary key
 *
 * 3. No JOIN support in Cassandra — denormalize your data!
 *
 * CQL equivalents:
 *   findById(id)           → SELECT * FROM products WHERE id = ?
 *   findAll()              → SELECT * FROM products
 *   findByName(name)       → SELECT * FROM products WHERE name = ? ALLOW FILTERING
 *   save(product)          → INSERT INTO products (id, name, price, stock) VALUES (?, ?, ?, ?)
 *   deleteById(id)         → DELETE FROM products WHERE id = ?
 */
public interface ProductCassandraRepository
        extends CassandraRepository<ProductCassandra, UUID> {  // Long → UUID

    // ✅ Works fine (primary key query)
    // findById(UUID id) — inherited from CassandraRepository

    // ⚠️ @AllowFiltering = full table scan — OK for dev/teaching, avoid in production
    @AllowFiltering
    List<ProductCassandra> findByName(String name);

    // ⚠️ Same — full scan unless you add @Indexed to the price column
    @AllowFiltering
    List<ProductCassandra> findByPriceLessThanEqual(Double price);

    // Custom CQL query (like JPQL but for Cassandra)
    @Query("SELECT * FROM products WHERE stock > 0 ALLOW FILTERING")
    List<ProductCassandra> findInStock();
}

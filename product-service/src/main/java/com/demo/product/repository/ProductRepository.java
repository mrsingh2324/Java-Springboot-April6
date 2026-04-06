package com.demo.product.repository;

import com.demo.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * PHASE 1: JPA Repository for H2
 *
 * Teaching Points:
 *  - JpaRepository gives you free CRUD: findAll(), findById(), save(), delete()
 *  - You can also write SQL queries with @Query
 *  - Spring Data auto-generates SQL from method names (findByName → SELECT * FROM products WHERE name = ?)
 *
 * ----------------------------------------------------------------
 * PHASE 2 COMPARISON: Cassandra Repository
 *
 * public interface ProductRepository
 *         extends CassandraRepository<Product, UUID> {  // ← UUID not Long
 *
 *   // Standard CRUD works the same!
 *   // findById(), save(), findAll() — same method names!
 *
 *   // BUT: Cassandra can ONLY filter by primary key or indexed columns
 *   // This method works in JPA/H2 but BREAKS in Cassandra:
 *   //   List<Product> findByName(String name);  ← NOT allowed in Cassandra without secondary index!
 *
 *   // In Cassandra you'd need to:
 *   // 1. Add @Indexed on the name column, OR
 *   // 2. Redesign your table with name as part of the primary key
 *
 *   @Query("SELECT * FROM products WHERE name = ?0 ALLOW FILTERING")  // CQL, not SQL!
 *   List<Product> findByName(String name);
 * }
 * ----------------------------------------------------------------
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {  // Long → UUID in Cassandra

    // JPA auto-generates: SELECT * FROM products WHERE name = ?
    List<Product> findByName(String name);

    // JPA auto-generates: SELECT * FROM products WHERE price <= ?
    List<Product> findByPriceLessThanEqual(Double price);

    // Custom JPQL query (like SQL but uses entity names)
    @Query("SELECT p FROM Product p WHERE p.stock > 0")
    List<Product> findInStock();
}

package com.demo.product.model;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * PHASE 2: Product entity using Spring Data Cassandra + AstraDB
 *
 * HOW TO SWITCH FROM PHASE 1 (H2/JPA):
 *  1. Replace Product.java with this file
 *  2. Replace ProductRepository.java with ProductCassandraRepository.java
 *  3. Swap the dependencies in pom.xml (comment H2, uncomment Cassandra)
 *  4. Update application.yml with AstraDB credentials
 *
 * KEY DIFFERENCES vs JPA:
 *  - @Table  instead of  @Entity
 *  - @PrimaryKey  instead of  @Id + @GeneratedValue
 *  - UUID  instead of  Long  (Cassandra uses UUIDs by default)
 *  - No auto-increment (distributed systems can't coordinate auto-increment!)
 *  - @Column from cassandra package, not javax.persistence
 *
 * CQL equivalent (what Cassandra creates):
 *   CREATE TABLE product_keyspace.products (
 *     id UUID PRIMARY KEY,
 *     name TEXT,
 *     price DOUBLE,
 *     stock INT
 *   );
 */
@Table("products")                          // @Entity → @Table (cassandra)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductCassandra {

    @PrimaryKey                              // @Id → @PrimaryKey
    private UUID id;                         // Long → UUID (no auto-increment in distributed DB)

    @Column("name")                          // same concept, cassandra annotation
    private String name;

    @Column("price")
    private Double price;

    @Column("stock")
    private Integer stock;
}

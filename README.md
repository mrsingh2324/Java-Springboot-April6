# Spring Boot Microservices Demo
### Teaching: Monolith → Microservices | H2 → Cassandra (AstraDB)

---

## 🏗️ Architecture Overview

```
┌──────────────────────────────────────────────────────────┐
│  MONOLITH (what we're moving away from)                  │
│  One big app → One shared DB → Hard to scale             │
└──────────────────────────────────────────────────────────┘

┌─────────────────────┐    HTTP     ┌─────────────────────┐
│   Product Service   │ ──────────> │   Order Service     │
│   port: 8081        │             │   port: 8082        │
│                     │             │                     │
│   [Product DB]      │             │   [Order DB]        │
│   H2  → Cassandra   │             │   H2  → Cassandra   │
└─────────────────────┘             └─────────────────────┘
       ↑                                     ↑
   PHASE 1: H2                        PHASE 1: H2
   PHASE 2: AstraDB                   PHASE 2: AstraDB
```

---

## 🚀 Quick Start

### Phase 1: H2 (Traditional, works out of the box)

```bash
# Terminal 1 — Start Product Service
cd product-service
mvn spring-boot:run

# Terminal 2 — Start Order Service
cd order-service
mvn spring-boot:run

# Terminal 3 — Start API Gateway
cd api-gateway
mvn spring-boot:run
```

**Test it:**
```bash
# Create a product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","price":999.99,"stock":50}'

# Get all products
curl http://localhost:8080/api/products

# Create an order (calls Product Service internally!)
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"customerName":"Alice","quantity":2}'

# Get orders with product details (inter-service communication!)
curl http://localhost:8080/api/orders/with-product-details
```

**H2 Console:** http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:productdb`
- Username: `sa` | Password: (empty)

---

### Phase 2: AstraDB / Cassandra

#### Step 1: Get AstraDB credentials
1. Go to [astra.datastax.com](https://astra.datastax.com) → Create free database
2. Download **Secure Connect Bundle** → place in `src/main/resources/`
3. Create an **Application Token** → copy the token

#### Step 2: Create keyspaces in AstraDB
- `product_keyspace` for Product Service
- `order_keyspace` for Order Service

#### Step 3: Update `application.yml`
```yaml
# Comment out H2 section, uncomment Cassandra section:
spring:
  cassandra:
    keyspace-name: product_keyspace
    schema-action: CREATE_IF_NOT_EXISTS
    request:
      timeout: 10s

datastax.astra:
  secure-connect-bundle: classpath:secure-connect-your-db.zip

spring.cassandra:
  username: your-client-id
  password: your-application-token
```

#### Step 4: Swap the code files
```
Product.java          → replace with ProductCassandra.java
ProductRepository.java → replace with ProductCassandraRepository.java
```
Also update `ProductController.java` to use `UUID` instead of `Long` for IDs.

#### Step 5: Swap dependencies in `pom.xml`
```xml
<!-- Comment out: spring-boot-starter-data-jpa and h2 -->
<!-- Uncomment:   spring-boot-starter-data-cassandra -->
```

---

## 📚 Teaching Guide: Key Concepts

### 1. Microservices vs Monolith

| Aspect | Monolith | Microservices |
|--------|----------|---------------|
| Database | Shared, one DB | Each service owns its DB |
| Scaling | Scale everything | Scale each service independently |
| Communication | Direct method calls | HTTP / Message queues |
| Deployment | Deploy all at once | Deploy each service separately |
| Failure | One failure = whole app down | Isolated failures |

**In code:** Look at `OrderController.java` → the `createOrder()` method shows how Order Service calls Product Service via HTTP instead of directly querying the product database.

---

### 2. JPA/H2 vs Spring Data Cassandra

| JPA (H2/SQL) | Spring Data Cassandra |
|---|---|
| `@Entity` | `@Table` |
| `@Id` + `@GeneratedValue` | `@PrimaryKey` + UUID |
| `extends JpaRepository<T, Long>` | `extends CassandraRepository<T, UUID>` |
| `findByName(String name)` — works freely | Needs `@AllowFiltering` (full scan!) |
| `@Query("SELECT p FROM Product p WHERE...")` JPQL | `@Query("SELECT * FROM products WHERE...")` CQL |
| Auto-creates tables from @Entity | `schema-action: CREATE_IF_NOT_EXISTS` |

---

### 3. Why Cassandra Scales Better

- **H2/SQL**: Single machine, vertical scaling (buy bigger server)
- **Cassandra**: Distributed across many nodes, horizontal scaling (add more nodes)
- **AstraDB**: Managed Cassandra — no cluster management needed

### 4. Cassandra Design Rules (teach these!)
1. **No JOINs** — design tables around your queries
2. **Primary key is everything** — can only filter efficiently by PK
3. **Use UUIDs** — no auto-increment (can't coordinate across distributed nodes)
4. **Denormalize** — store data redundantly to avoid joins
5. **One table per query pattern** — e.g., `orders_by_customer`, `orders_by_id`

---

## 📁 Project Structure

```
springboot-demo/
├── product-service/
│   └── src/main/java/com/demo/product/
│       ├── model/
│       │   ├── Product.java              ← Phase 1: JPA Entity
│       │   └── ProductCassandra.java     ← Phase 2: Cassandra Entity
│       ├── repository/
│       │   ├── ProductRepository.java          ← Phase 1: JPA Repo
│       │   └── ProductCassandraRepository.java ← Phase 2: Cassandra Repo
│       ├── controller/
│       │   └── ProductController.java    ← REST API (same for both phases)
│       └── ProductServiceApplication.java
│
├── order-service/
│   └── src/main/java/com/demo/order/
│       ├── model/Order.java
│       ├── repository/OrderRepository.java
│       ├── controller/OrderController.java  ← Shows inter-service HTTP calls!
│       └── OrderServiceApplication.java
```

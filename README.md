# E-Commerce Order Management System

A Java-based E-Commerce Order Management System built using Spring Boot and PostgreSQL. The project follows a modular backend architecture and is being developed incrementally, with the long-term goal of evolving into a production-oriented microservices architecture.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Database persistence |
| Hibernate | ORM |
| PostgreSQL 17 | Relational database |
| Maven | Build and dependency management |
| Docker | Database containerization |
| JUnit 5 | Unit and integration testing |
| Mockito | Mocking dependencies |
| MockMvc | REST API integration testing |
| Git & GitHub | Version control |

## Architecture

The application currently follows a modular monolith architecture.

Each business domain is organized into separate modules with a layered structure.

```text
com.ecommerce
│
├── common
│   └── BaseAuditableEntity
│
├── config
│
├── exception
│   ├── GlobalExceptionHandler
│   ├── ErrorResponse
│   └── ResourceNotFoundException
│
├── product
│   ├── controller
│   ├── dto
│   ├── model
│   ├── repository
│   └── service
│
├── order
│   ├── controller
│   ├── dto
│   ├── model
│   ├── repository
│   └── service
│
├── customer
│   ├── controller
│   ├── dto
│   ├── model
│   ├── repository
│   └── service
│
├── cart
│   ├── controller
│   ├── dto
│   ├── model
│   ├── repository
│   └── service
│
├── inventory
│   ├── controller
│   ├── dto
│   ├── model
│   ├── repository
│   └── service
│
└── EcommerceAppApplication.java
```

## Implemented Modules

### Phase 1 – Project Setup and Product CRUD

- Initialize Spring Boot project.
- Configure project structure and REST controllers.
- Implement Product CRUD APIs.
- Implement service-layer business logic.

### Phase 2 – Database Integration

- Configure PostgreSQL using Docker Compose.
- Integrate Spring Data JPA and Hibernate.
- Create Product entity and ProductRepository.
- Persist and retrieve product data from PostgreSQL.

### Phase 3 – Production-Ready Product Module

- Implement request DTOs and validation.
- Add custom exceptions and global exception handling.
- Introduce structured API error responses.
- Add database constraints.
- Implement transactional service operations.
- Add unit and integration tests.

### Phase 4 – Order Management

- Implement Order and OrderItem entities.
- Establish One-to-Many and Many-to-One JPA relationships.
- Implement order placement with multiple products.
- Calculate item subtotals and order totals using BigDecimal.
- Store product price snapshots in order items.
- Implement OrderRequest and response DTOs.
- Implement order retrieval APIs.
- Add transactional order placement.
- Implement order status management.

**Order Status Transitions**

| Current Status | Allowed Next Status |
|---|---|
| PENDING | CONFIRMED |
| PENDING | CANCELLED |
| CONFIRMED | COMPLETED |

- Reject invalid status transitions.
- Implement global exception handling for business rule violations.
- Add OrderService unit tests using JUnit 5 and Mockito.
- Add OrderController integration tests using MockMvc and PostgreSQL.

### Phase 5 – Customer Management

- Implement Customer entity and CustomerRepository.
- Add CustomerRequest and CustomerResponse DTOs.
- Implement customer registration and retrieval APIs.
- Implement customer update functionality.
- Add request validation for customer name, email, and phone.
- Enforce unique customer email addresses.
- Implement customer lookup and duplicate email validation.
- Establish a One-to-Many relationship between Customer and Order.
- Associate each order with an existing customer using customer ID.
- Update order placement to validate and associate the customer.
- Include customer ID and customer name in order responses.
- Implement customer-specific order history retrieval.
- Add unit and integration tests for customer and order functionality.

### Phase 6 – Cart Management

- Implement Cart and CartItem entities.
- Establish a One-to-One relationship between Customer and Cart.
- Establish a One-to-Many relationship between Cart and CartItem.
- Associate cart items with products.
- Enforce one cart per customer.
- Prevent duplicate product entries within a cart using database constraints.
- Implement cart creation and retrieval APIs.
- Implement adding products to the cart.
- Implement updating cart item quantities.
- Implement removing individual cart items.
- Implement clearing the cart.
- Calculate item subtotals and cart totals using BigDecimal.
- Add request validation and transactional service operations.
- Add unit and integration tests for cart functionality.

### Phase 7 – Inventory Management

- Implement Inventory entity and InventoryRepository.
- Maintain available and reserved quantities for each product.
- Establish a One-to-One relationship between Product and Inventory.
- Implement InventoryReservation and InventoryReservationItem entities.
- Associate inventory reservations with orders.
- Implement inventory creation and retrieval APIs.
- Implement stock addition functionality.
- Automatically reserve stock during order placement.
- Validate stock availability before reservation.
- Prevent stock quantities from becoming negative.
- Confirm reservations when orders are confirmed.
- Release reserved stock when orders are cancelled.
- Prevent duplicate reservations and invalid reservation state transitions.
- Implement transactional inventory operations.
- Use pessimistic database locking to protect concurrent stock updates.
- Integrate InventoryService with OrderService.
- Add unit tests for inventory and reservation lifecycle scenarios.
- Update order integration tests to account for inventory requirements.

## REST API Endpoints

### Product APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |

### Customer APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/customers` | Register a customer |
| GET | `/api/customers` | Get all customers |
| GET | `/api/customers/{id}` | Get customer by ID |
| PUT | `/api/customers/{id}` | Update customer |

### Order APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Place a new order |
| GET | `/api/orders` | Get all orders |
| GET | `/api/orders/{id}` | Get order by ID |
| PATCH | `/api/orders/{id}/status` | Update order status |
| GET | `/api/orders/customer/{customerId}` | Get orders by customer ID |

### Cart APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/cart/{customerId}` | Create cart |
| GET | `/api/cart/{customerId}` | Get customer cart |
| POST | `/api/cart/{customerId}/items` | Add item to cart |
| PUT | `/api/cart/{customerId}/items/{itemId}` | Update cart item |
| DELETE | `/api/cart/{customerId}/items/{itemId}` | Remove cart item |
| DELETE | `/api/cart/{customerId}/items` | Clear cart |

### Inventory APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/inventory/{productId}` | Create inventory |
| GET | `/api/inventory` | Get all inventory |
| GET | `/api/inventory/{productId}` | Get inventory by product |
| PATCH | `/api/inventory/{productId}/add-stock` | Add stock |

## Sample API Requests

### Sample Customer Request

`POST /api/customers`

```json
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "9876543210"
}
```

### Sample Order Request

`POST /api/orders`

```json
{
  "customerId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 2
    },
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

### Sample Order Status Update

`PATCH /api/orders/1/status`

```json
{
  "status": "CONFIRMED"
}
```

### Sample Inventory Creation Request

`POST /api/inventory/1`

```json
{
  "availableQuantity": 100
}
```

### Sample Add Stock Request

`PATCH /api/inventory/1/add-stock`

```json
{
  "quantity": 50
}
```

## Inventory and Order Lifecycle

Inventory stock is divided into available and reserved quantities.

```text
                  Order Placement
                        |
                        v
                 Reserve Inventory
                        |
              +---------+---------+
              |                   |
              v                   v
        Confirm Order        Cancel Order
              |                   |
              v                   v
       Consume Reserved      Release Reserved
            Stock                 Stock
```

**Inventory calculation**

`Total Quantity = Available Quantity + Reserved Quantity`

Example:

| Stage | Available | Reserved |
|---|---:|---:|
| Initial stock | 100 | 0 |
| After order placement (5 units) | 95 | 5 |
| After order confirmation | 95 | 0 |
| Alternative: after cancellation | 100 | 0 |

## Database Design

Current database tables:

- `products`
- `customers`
- `orders`
- `order_items`
- `carts`
- `cart_items`
- `inventories`
- `inventory_reservations`
- `inventory_reservation_items`

**Relationships**

- One Customer can place multiple Orders.
- Each Order belongs to one Customer.
- One Customer can have one Cart.
- One Cart can contain multiple CartItems.
- Each CartItem references one Product.
- One Order can contain multiple OrderItems.
- Each OrderItem references one Product.
- One Product has one Inventory record.
- One Order has one InventoryReservation.
- One InventoryReservation can contain multiple InventoryReservationItems.
- Each InventoryReservationItem references one Product.

Product pricing is captured in OrderItem at the time of order placement.

### Auditing

Entities use a shared `BaseAuditableEntity` to maintain common auditing fields:

- `created_at`
- `updated_at`

Spring Data JPA auditing automatically manages these timestamps.

## Transaction Management and Data Integrity

The application uses Spring's declarative transaction management.

Important practices implemented:

- `@Transactional` for write operations.
- `@Transactional(readOnly = true)` for read operations.
- Database unique constraints for important business rules.
- Entity relationships managed using JPA.
- Pessimistic locking for inventory stock updates.
- Transactional order placement and inventory reservation.
- Centralized exception handling.
- DTOs to avoid exposing entity relationships directly through APIs.

Order placement and inventory reservation participate in the same transaction. If stock reservation fails, order creation is rolled back as well.

## Exception Handling

A centralized `GlobalExceptionHandler` handles application exceptions.

Examples:

- `ResourceNotFoundException` – HTTP 404
- `IllegalStateException` – HTTP 400
- Validation errors – HTTP 400

Error responses use a consistent `ErrorResponse` structure.

## Running the Application

### Prerequisites

- Java 17
- Maven
- Docker Desktop
- Git

### 1. Clone the repository

```bash
git clone https://github.com/mamtatamma1/ecommerce-app.git

cd ecommerce-app
```

### 2. Start PostgreSQL

```bash
docker compose up -d
```

### 3. Run the application

```bash
./mvnw spring-boot:run
```

Application runs at:

`http://localhost:8080`

### 4. Run tests

Run all tests:

```bash
./mvnw clean test
```

Run the full Maven verification lifecycle:

```bash
./mvnw clean verify
```

## Upcoming Development Roadmap

### Phase 8 – Payment Management

- Payment entity and payment APIs.
- Payment status tracking.
- Payment and order lifecycle integration.
- Handle payment success and failure scenarios.
- Prevent duplicate payment processing.

### Future Spring Boot and Backend Enhancements

- Spring Security and JWT authentication.
- Advanced Spring Boot concepts.
- Advanced JPA and Hibernate.
- Advanced REST API development.

### Future Microservices Evolution

- Microservices architecture and service decomposition.
- API Gateway and service discovery.
- Kafka and event-driven communication.
- Redis caching.
- Distributed transactions and Saga pattern.
- Dockerized services and Kubernetes.
- CI/CD pipelines.
- AWS deployment.
- Monitoring and observability.

### System Design and Interview Preparation

- Low-Level Design.
- High-Level Design.
- Java Backend Interview Preparation.
- Spring Boot Interview Preparation.
- Distributed Systems Interview Preparation.
- Project documentation and portfolio.

## Project Objective

Build a practical, industry-oriented Java backend application demonstrating REST API development, database engineering, transactional processing, testing, microservices architecture, distributed systems, and production engineering.

**Repository:** https://github.com/mamtatamma1/ecommerce-app

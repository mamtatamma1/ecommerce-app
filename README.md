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

```text
com.ecommerce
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

## Database Design

Current database tables:

- `products`
- `customers`
- `orders`
- `order_items`

Relationships:

- One Customer can place multiple Orders.
- Each Order belongs to one Customer.
- One Order can contain multiple OrderItems.
- Each OrderItem references one Product.
- Product pricing is captured in OrderItem at the time of order placement.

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

```bash
./mvnw clean verify
```

## Upcoming Development Roadmap

### Phase 6 – Cart Management

- Shopping cart and cart items.
- Add, update, and remove cart items.
- Cart total calculation.
- Associate shopping carts with customers.

### Phase 7 – Inventory Management

- Stock management.
- Inventory reservation.
- Stock validation.

### Phase 8 – Payment Management

- Payment entity and payment APIs.
- Payment status tracking.
- Payment and order lifecycle integration.

### Future Microservices Evolution

- Spring Security and JWT authentication.
- API Gateway and service discovery.
- Kafka and event-driven communication.
- Redis caching.
- Distributed transactions and Saga pattern.
- Dockerized services and Kubernetes.
- CI/CD pipelines.
- AWS deployment.
- Monitoring and observability.

## Project Objective

Build a practical, industry-oriented Java backend application demonstrating REST API development, database engineering, transactional processing, testing, microservices architecture, distributed systems, and production engineering.
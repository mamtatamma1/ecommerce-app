# E-Commerce Microservices Application

A hands-on E-Commerce backend project built using **Java 17 and Spring Boot**, evolving from a foundational Spring Boot application into a scalable, distributed microservices-based architecture.

This project is designed to explore real-world backend development concepts through practical implementation, covering REST API development, database management, microservices architecture, messaging systems, security, testing, DevOps and system design.

## 🎯 Project Objectives

- Build a real-world E-Commerce backend application.
- Strengthen Java and Spring Boot fundamentals.
- Understand REST API design and backend architecture.
- Implement database persistence and transaction management.
- Learn microservices architecture and inter-service communication.
- Explore event-driven architecture using Apache Kafka.
- Implement authentication, authorization and application security.
- Gain practical experience with testing, containerization and cloud deployment.
- Understand High-Level Design (HLD) and Low-Level Design (LLD).

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 17 |
| Backend Framework | Spring Boot |
| Build Tool | Maven |
| API Development | Spring Web, REST APIs |
| Database | PostgreSQL |
| ORM | Hibernate, Spring Data JPA |
| Security | Spring Security, JWT |
| Messaging | Apache Kafka |
| Caching | Redis |
| Testing | JUnit 5, Mockito, Testcontainers |
| Containerization | Docker, Docker Compose |
| CI/CD | GitHub Actions, Jenkins |
| Cloud | AWS |
| Orchestration | Kubernetes |
| Monitoring | Spring Boot Actuator, Prometheus, Grafana |
| Version Control | Git, GitHub |

*The technology stack will be introduced incrementally as the project evolves.*

## 🏗️ Application Architecture

The project will initially follow a layered, modular backend architecture and gradually evolve into independently deployable microservices.

### Planned Microservices

| Service | Responsibility |
|---|---|
| API Gateway | Entry point for client requests and request routing |
| User Service | Customer registration, authentication and user management |
| Product Service | Product catalogue, pricing and product management |
| Order Service | Shopping cart, order placement and order management |
| Inventory Service | Stock management and inventory reservation |
| Payment Service | Payment processing and payment status |
| Notification Service | Email and order notifications |
| Analytics Service | Order and business analytics |

## 📌 Project Development Roadmap

### Phase 1 – Spring Boot Fundamentals and Product CRUD APIs
- [x] Initialize Spring Boot project using Java 17 and Maven.
- [x] Understand basic Controller-Service architecture.
- [x] Implement Product model and request DTO.
- [x] Implement GET all products API.
- [x] Implement GET product by ID API.
- [x] Implement POST create product API.
- [x] Implement PUT update product API.
- [x] Implement DELETE product API.
- [x] Add basic request validation.
- [x] Understand constructor-based dependency injection.

### Phase 2 – Spring Framework and Spring Boot Fundamentals
- [ ] Spring Framework architecture and core concepts.
- [ ] Inversion of Control (IoC) and Dependency Injection (DI).
- [ ] Spring Beans and bean lifecycle.
- [ ] Bean scopes and component scanning.
- [ ] Stereotype annotations and Spring configuration.
- [ ] Spring Boot auto-configuration and starter dependencies.
- [ ] Application properties, profiles and externalized configuration.
- [ ] Logging and Spring Boot Actuator.

### Phase 3 – REST API Development
- [ ] HTTP methods and status codes.
- [ ] Request parameters and request headers.
- [ ] DTO and Entity separation.
- [ ] Bean Validation.
- [ ] Global exception handling.
- [ ] Custom exceptions.
- [ ] Pagination and sorting.

### Phase 4 – Database Integration
- [ ] PostgreSQL setup and database fundamentals.
- [ ] Spring Data JPA and Hibernate.
- [ ] Entity mapping and repository layer.
- [ ] Entity relationships.
- [ ] Transaction management.
- [ ] Replace in-memory storage with PostgreSQL.

### Phase 5 – Testing
- [ ] JUnit 5 fundamentals.
- [ ] Mockito and mocking dependencies.
- [ ] Service layer unit testing.
- [ ] Controller testing using MockMvc.
- [ ] Spring Boot integration testing.
- [ ] Testcontainers.

### Phase 6 – Advanced Spring Boot
- [ ] Spring Security fundamentals.
- [ ] Authentication and authorization.
- [ ] JWT implementation.
- [ ] Password encryption.
- [ ] Caching with Redis.
- [ ] Asynchronous processing.
- [ ] Transaction management in depth.

### Phase 7 – Microservices Architecture
- [ ] Understand monolithic vs microservices architecture.
- [ ] Identify service boundaries.
- [ ] Extract independent microservices.
- [ ] Implement API Gateway.
- [ ] Service-to-service communication.
- [ ] Service discovery and configuration management.
- [ ] Distributed transactions and Saga pattern.
- [ ] Circuit breakers, retries and timeouts.
- [ ] Idempotency and Outbox pattern.

### Phase 8 – Event-Driven Architecture with Kafka
- [ ] Kafka fundamentals and architecture.
- [ ] Producers, consumers, brokers and topics.
- [ ] Partitions and consumer groups.
- [ ] Spring Kafka integration.
- [ ] Event-driven communication.
- [ ] Retry mechanisms and Dead Letter Topics.
- [ ] Transactions and delivery guarantees.

### Phase 9 – DevOps and Deployment
- [ ] Docker fundamentals.
- [ ] Dockerize Spring Boot services.
- [ ] Docker Compose.
- [ ] GitHub Actions and CI/CD pipelines.
- [ ] Jenkins fundamentals.
- [ ] Kubernetes fundamentals and deployment.
- [ ] AWS deployment.

### Phase 10 – Monitoring and System Design
- [ ] Application monitoring using Actuator.
- [ ] Metrics using Prometheus and Grafana.
- [ ] Distributed tracing.
- [ ] Centralized logging.
- [ ] High-Level Design (HLD).
- [ ] Low-Level Design (LLD).
- [ ] Scalability, availability and fault tolerance.
- [ ] Performance optimization.

## 📂 Project Structure

Initial project structure:

```text
ecommerce-microservices-app/
│
├── src/
│   ├── main/
│   │   ├── java/com/ecommerce/
│   │   │   ├── product/
│   │   │   │   ├── controller/
│   │   │   │   ├── service/
│   │   │   │   ├── model/
│   │   │   │   └── dto/
│   │   │   │
│   │   │   └── EcommerceAppApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

The structure will evolve as additional modules and independent microservices are introduced.

## 🚀 Getting Started

### Prerequisites

- Java 17 or later (Java 17 is the project's target version).
- Maven.
- Git.
- IntelliJ IDEA, Eclipse or another Java IDE.
- PostgreSQL (required in the database integration phase).

### Clone the Repository

```bash
git clone https://github.com/<your-username>/ecommerce-microservices-app.git
```

### Navigate to the Project

```bash
cd ecommerce-microservices-app
```

### Verify Java Version

```bash
java -version
```

### Build the Application

```bash
./mvnw clean package
```

### Run the Application

```bash
./mvnw spring-boot:run
```

## 🔗 Initial Product API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | Retrieve all products |
| GET | `/api/products/{id}` | Retrieve product by ID |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |

### Sample POST Request

```json
{
  "name": "Keyboard",
  "price": 1500
}
```

**Note:** The initial Product APIs use in-memory storage. Data is not persisted after application restart. PostgreSQL integration is planned for a subsequent phase.

## 📚 Learning Approach

This project is developed incrementally with a focus on understanding concepts rather than simply completing implementation tasks.

Each phase includes:

- Conceptual explanations.
- Practical implementation.
- Code organization and best practices.
- API testing.
- Unit and integration testing.
- Architecture and design discussions.
- Real-world backend development scenarios.

## 👨‍💻 Author

Developed as a hands-on Java backend engineering and system design learning project.

**Repository:** `ecommerce-microservices-app`

---

⭐ If you find this project useful, feel free to explore, fork and learn from it.

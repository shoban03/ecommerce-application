# E-Commerce Application

A comprehensive, production-ready e-commerce REST API built with Spring Boot 3, following SOLID principles and industry best practices.

## Table of Contents
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Database Schema](#database-schema)
- [Testing](#testing)
- [Project Structure](#project-structure)

---

##  Features

### Core Modules
- **User Management** - Registration, profiles, multiple addresses
- **Product Catalog** - Categories, products, images, advanced search
- **Inventory** - Real-time stock management, reservations
- **Shopping Cart** - Add/update/remove items with validation
- **Order Processing** - Complete order lifecycle with status tracking
- **Payment Gateway** - Multiple payment methods (Credit/Debit/UPI)

### Technical Highlights
- ✅ **SOLID Principles** - Clean, maintainable architecture
- ✅ **Design Patterns** - Factory, Strategy, Repository, Specification
- ✅ **RESTful API** - 84 well-documented endpoints
- ✅ **Database Migrations** - Flyway for version control
- ✅ **Comprehensive Testing** - Unit tests with high coverage
- ✅ **API Documentation** - Interactive Swagger UI
- ✅ **Docker Support** - Complete containerization

---

##  Technology Stack

| Layer | Technology |
|-------|------------|
| **Framework** | Spring Boot 3.2.0 |
| **Language** | Java 17 |
| **Build Tool** | Gradle 8.5 (Groovy DSL) |
| **Database** | PostgreSQL 15 |
| **Migration** | Flyway |
| **Mapping** | MapStruct |
| **Validation** | Jakarta Bean Validation |
| **API Docs** | SpringDoc OpenAPI (Swagger) |
| **Testing** | JUnit 5, Mockito, TestContainers |
| **Containerization** | Docker, Docker Compose |


### Module Structure
```
User → Product → Cart → Order → Payment
                   ↓       ↓
              Inventory ←──┘
```

Each module follows **layered architecture**:
```
Controller → Service → Repository → Entity
              ↓
           Mapper (DTO ↔ Entity)
```

---

## Getting Started

### Prerequisites
- **JDK 17+**
- **Docker & Docker Compose**
- **Gradle 8.5+** (or use wrapper)

### Quick Start (3 Steps)

#### 1. Clone the Repository
```bash
git clone <repository-url>
cd ecommerce-application
```

#### 2. Start Database
```bash
docker-compose up -d postgres
```

#### 3. Run Application
```bash
./gradlew bootRun
```

**Access Application:**
- API Base: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs: `http://localhost:8080/api-docs`

### Alternative: Full Docker Setup
```bash
# Build and start everything
docker-compose up -d --build

# View logs
docker-compose logs -f app

# Stop all services
docker-compose down
```

---

## API Endpoints

### Summary by Module

| Module | Endpoints | Base Path |
|--------|-----------|-----------|
| **User** | 12 | `/api/users` |
| **Category** | 10 | `/api/categories` |
| **Product** | 16 | `/api/products` |
| **Inventory** | 14 | `/api/inventory` |
| **Cart** | 6 | `/api/carts` |
| **Order** | 9 | `/api/orders` |
| **Payment** | 7 | `/api/payments` |
| **Total** | **84** | - |

### Key Endpoints

#### User Management
```http
POST   /api/users                    # Register user
GET    /api/users/{id}              # Get user profile
POST   /api/users/{userId}/addresses # Add address
```

#### Products & Search
```http
GET    /api/products                # List all products
GET    /api/products/search         # Advanced search
GET    /api/products/{id}           # Get product details
GET    /api/categories              # List categories
```

#### Shopping Flow
```http
POST   /api/carts/user/{userId}/items          # Add to cart
POST   /api/orders/user/{userId}               # Create order
POST   /api/payments                           # Process payment
```

#### Inventory
```http
GET    /api/inventory/product/{productId}      # Check stock
POST   /api/inventory/product/{id}/add-stock   # Add stock
POST   /api/inventory/product/{id}/reserve     # Reserve stock
```

** For complete API documentation, visit:** `http://localhost:8080/swagger-ui.html`

---

##  Database Schema

### Tables Overview
```
users ──┬── addresses
        └── carts ──── cart_items ──── products
        └── orders ─┬─ order_items ──── products
                    └─ payments

categories ──── products ──── product_images
                         └──── inventory
```

### Key Relationships
- **User** → Many **Addresses** (one-to-many)
- **User** → One **Cart** (one-to-one)
- **Cart** → Many **CartItems** (one-to-many)
- **User** → Many **Orders** (one-to-many)
- **Order** → Many **OrderItems** (one-to-many)
- **Order** → One **Payment** (one-to-one)
- **Product** → One **Inventory** (one-to-one)
- **Category** → Self-referencing (hierarchical)

### Migrations
Database schema managed by **Flyway**:
```
src/main/resources/db/migration/
├── V1__create_user_tables.sql
├── V2__create_product_tables.sql
├── V3__create_inventory_table.sql
├── V4__create_cart_tables.sql
├── V5__create_order_tables.sql
└── V6__create_payment_table.sql
```

---

## Testing

### Run Tests
```bash
# All tests
./gradlew test

# With coverage report
./gradlew test jacocoTestReport

# View coverage
open build/jacocoHtml/index.html  # Mac
```

##  Project Structure

```
ecommerce-application/
├── src/
│   ├── main/
│   │   ├── java/com/ecommerce/
│   │   │   ├── common/              # Shared utilities
│   │   │   ├── config/              # Configuration
│   │   │   ├── user/                # User module
│   │   │   ├── product/             # Product module
│   │   │   ├── inventory/           # Inventory module
│   │   │   ├── cart/                # Cart module
│   │   │   ├── order/               # Order module
│   │   │   └── payment/             # Payment module
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/        # Flyway scripts
│   └── test/                        # Tests
├── docker/
│   └── Dockerfile
├── build.gradle                     # Gradle build config
├── docker-compose.yml
└── README.md
```

### Module Package Structure
Each module follows consistent structure:
```
module/
├── controller/      # REST endpoints
├── dto/             # Request/Response objects
├── mapper/          # MapStruct mappers
├── model/           # JPA entities
├── repository/      # Data access
└── service/         # Business logic
    └── impl/
```

---

## Build Commands

```bash
# Clean build
./gradlew clean build

# Run application
./gradlew bootRun

# Run tests
./gradlew test

# Build JAR
./gradlew bootJar

# Check dependencies
./gradlew dependencies

# Code coverage
./gradlew jacocoTestReport
```

---

## Docker Commands

```bash
# Start database only
docker-compose up -d postgres

# Start all services
docker-compose up -d

# View logs
docker-compose logs -f app

# Rebuild and restart
docker-compose up -d --build

# Stop services
docker-compose down

# Clean everything (including data)
docker-compose down -v
```

---

## Troubleshooting

### Common Issues

**Issue:** Port 8080 already in use
```bash
# Find and kill process
lsof -i :8080
kill -9 <PID>
```

**Issue:** Database connection failed
```bash
# Check PostgreSQL status
docker-compose ps postgres

# Restart database
docker-compose restart postgres
```

**Issue:** Gradle build fails
```bash
# Clean and rebuild
./gradlew clean build --refresh-dependencies
```

**Issue:** Tests failing
```bash
# Run tests with debug info
./gradlew test --info

# Check test reports
open build/reports/tests/test/index.html
```

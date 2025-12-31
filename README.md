## Product Management API

A Spring Boot REST API for managing products with full CRUD operations, pagination, filtering, and soft delete functionality.

## Features

- **CRUD Operations**: Create, Read, Update, Delete products
- **Soft Delete**: Products are marked as deleted instead of permanent removal
- **Validation**: Input validation with proper error messages
- **Pagination & Sorting**: Support for paginated results with sorting
- **Filtering**: Filter products by category, price range, and quantity range
- **API Documentation**: Swagger/OpenAPI documentation
- **Exception Handling**: Centralized error handling with proper HTTP responses
- **DTOs**: Separation of internal models from API contracts

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.3.4
- **Database**: MySQL
- **ORM**: Hibernate/JPA
- **Documentation**: Swagger/OpenAPI
- **Build Tool**: Maven
- **Logging**: SLF4J with Logback

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- MySQL 8.0+

## Database Setup

1. Install MySQL and create a database:
```sql
CREATE DATABASE productdb;
CREATE USER 'root'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON productdb.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
```

2. Update database credentials in `src/main/resources/application.properties` if needed.

## Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Run the application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8081`

## API Documentation

Once the application is running, access the Swagger UI at:
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **API Docs**: http://localhost:8081/api-docs

## API Endpoints

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create a new product |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products` | Get all products (with pagination/filtering) |
| PUT | `/api/products/{id}` | Update product completely |
| PATCH | `/api/products/{id}` | Update product partially |
| DELETE | `/api/products/{id}` | Soft delete product |

### Query Parameters for GET /api/products

- `page`: Page number (0-based, default: 0)
- `size`: Page size (default: 10)
- `sortBy`: Field to sort by (default: id)
- `sortDir`: Sort direction - asc/desc (default: asc)
- `category`: Filter by category
- `minPrice`: Minimum price filter
- `maxPrice`: Maximum price filter
- `minQuantity`: Minimum quantity filter
- `maxQuantity`: Maximum quantity filter

## Sample Requests

### Create Product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "price": 999.99,
    "quantity": 10,
    "category": "Electronics"
  }'
```

### Get All Products with Pagination
```bash
curl "http://localhost:8080/api/products?page=0&size=5&sortBy=name&sortDir=asc"
```

### Filter by Category
```bash
curl "http://localhost:8080/api/products?category=Electronics"
```

### Filter by Price Range
```bash
curl "http://localhost:8080/api/products?minPrice=100&maxPrice=1000"
```

## Project Structure

```
src/main/java/com/example/demo/
├── controller/          # REST Controllers
├── service/            # Business Logic
├── repository/         # Data Access Layer
├── entity/            # JPA Entities
├── dto/               # Data Transfer Objects
├── exception/         # Custom Exceptions & Global Handler
└── DemoApplication.java # Main Application Class
```

## Architecture

The application follows a layered architecture:

1. **Controller Layer**: Handles HTTP requests and responses
2. **Service Layer**: Contains business logic
3. **Repository Layer**: Data access and persistence
4. **Entity Layer**: JPA entities representing database tables
5. **DTO Layer**: Data transfer objects for API contracts

## Validation

The application includes comprehensive input validation:

- Product name: Required, 2-100 characters, unique
- Price: Required, positive decimal with max 10 integer and 2 decimal places
- Quantity: Required, non-negative integer
- Category: Required, 2-50 characters

## Error Handling

Centralized error handling provides consistent error responses:

- `400 Bad Request`: Validation errors
- `404 Not Found`: Product not found
- `409 Conflict`: Duplicate product name
- `500 Internal Server Error`: Unexpected errors

## Testing

Run tests with:
```bash
mvn test
```

## Building for Production

```bash
mvn clean package
java -jar target/ProducsService-0.0.1-SNAPSHOT.jar
```
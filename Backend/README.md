# Inventory Management System

A console-based Inventory Management System built with Java Spring Boot, demonstrating comprehensive enterprise-level features including Spring Core, Security, Data JPA, functional programming, concurrency, and testing.

## Features

### Core Functionality
- **Product Management**: Add, view, update, delete products
- **User Management**: Admin and Customer roles with authentication
- **Order Processing**: Place orders with inventory tracking
- **Low Stock Reporting**: Automated low stock alerts
- **Receipt Generation**: Automatic file-based order receipts

### Technical Features
- **Spring Boot**: Complete enterprise application framework
- **Spring Data JPA**: Database operations with MySQL/H2
- **Spring Security**: Role-based authentication
- **Functional Programming**: Streams and Lambdas for data processing
- **Concurrency**: Asynchronous order processing with thread pools
- **Exception Handling**: Comprehensive error management
- **File I/O**: Order receipt generation
- **JUnit Testing**: Unit tests for services
- **Maven**: Dependency management and build automation

## Project Structure

```
src/
├── main/
│   ├── java/com/inventory/
│   │   ├── Main.java                          # Spring Boot entry point
│   │   ├── config/AppConfig.java              # Spring + Security configuration
│   │   ├── controller/InventoryController.java # Console menu controller
│   │   ├── model/                             # Entity classes
│   │   │   ├── Product.java
│   │   │   ├── User.java
│   │   │   └── Order.java
│   │   ├── repository/                        # JPA repositories
│   │   │   ├── ProductRepository.java
│   │   │   ├── UserRepository.java
│   │   │   └── OrderRepository.java
│   │   ├── service/                           # Business logic
│   │   │   ├── ProductService.java
│   │   │   ├── UserService.java
│   │   │   └── OrderService.java
│   │   └── util/DBUtil.java                   # JDBC helper utilities
│   └── resources/
│       └── application.properties             # Database and Spring configuration
└── test/
    ├── java/com/inventory/service/            # JUnit tests
    │   ├── ProductServiceTest.java
    │   └── OrderServiceTest.java
    └── resources/
        └── concurrent_order_test.jmx          # JMeter test script
```

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+ (optional - H2 embedded database available for testing)

## Database Setup

### Option 1: MySQL Database
1. Install MySQL and create a database:
```sql
CREATE DATABASE inventory_db;
```

2. Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/inventory_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### Option 2: H2 Database (for testing)
The application will automatically use H2 in-memory database if MySQL connection fails.

## Installation and Running

1. **Clone/Download the project**
```bash
cd Inventory Management System
```

2. **Build the project**
```bash
mvn clean compile
```

3. **Run the application**
```bash
mvn spring-boot:run
```

4. **Alternative: Create JAR and run**
```bash
mvn clean package
java -jar target/inventory-management-system-1.0-SNAPSHOT.jar
```

## Usage

### First Time Setup
1. On first run, a default admin user is created:
   - Username: `admin`
   - Password: `admin123`
   - Email: `admin@inventory.com`

2. You can register new users or login with the admin account.

### Console Menu Options

#### Login Menu
1. **Login** - Authenticate with username/password
2. **Register** - Create new user account
3. **Exit** - Close application

#### Main Menu (After Login)
1. **Add Product** *(Admin Only)* - Create new products
2. **View Products** - Display all products with stock status
3. **Update Product** *(Admin Only)* - Modify existing products
4. **Delete Product** *(Admin Only)* - Remove products
5. **Place Order** - Order products (supports async processing)
6. **View Low Stock Report** *(Admin Only)* - Products below threshold
7. **View Orders** - Personal orders (customers) or all orders (admin)
8. **Logout** - Return to login menu

### Advanced Features

#### Functional Programming Examples
- **Low Stock Filtering**: Uses streams to filter products with quantity < 10
- **Price-based Sorting**: Streams sort products by price descending
- **Average Price Calculation**: Stream reduction operations
- **Order Value Analysis**: Lambda expressions for high-value order identification

#### Concurrency Features
- **Async Order Processing**: Choose synchronous or asynchronous order placement
- **Thread Pool Management**: Configurable thread pool for background tasks
- **Receipt Generation**: Asynchronous file writing for order receipts

#### File Operations
- **Order Receipts**: Automatically generated in project root
- **Receipt Format**: `receipt_order_{ID}_{timestamp}.txt`

## Testing

### Unit Tests
Run JUnit tests:
```bash
mvn test
```

Tests cover:
- ProductService: CRUD operations, validation, functional programming features
- OrderService: Order placement, cancellation, concurrency features

### JMeter Load Testing (Optional)
1. Install Apache JMeter
2. Open `src/test/resources/concurrent_order_test.jmx`
3. Configure test parameters:
   - Thread count: Number of concurrent users
   - Ramp-up time: Time to start all threads
   - Loop count: Number of iterations per thread
4. Run the test to simulate concurrent order placement

## Configuration

### Database Configuration
Edit `src/main/resources/application.properties`:

```properties
# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/inventory_db
spring.datasource.username=root
spring.datasource.password=password

# JPA Settings
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Application Settings
app.name=Inventory Management System
logging.level.com.inventory=DEBUG
```

### Low Stock Threshold
Default threshold is 10 items. Modify in `Product.java`:
```java
public boolean isLowStock() {
    return quantity < 10; // Change threshold here
}
```

## Example Workflows

### Admin Workflow
1. Login as admin
2. Add products to inventory
3. Monitor low stock reports
4. View all customer orders
5. Process order status updates

### Customer Workflow
1. Register/Login as customer
2. View available products
3. Place orders (sync or async)
4. View order history
5. Receive order receipts

### Demonstration Features

#### Exception Handling
- Invalid input validation
- Database connection error handling
- Insufficient stock exceptions
- User authentication failures

#### Collections Usage
- ArrayList for dynamic product lists
- HashMap for temporary storage
- Stream operations on collections

#### Concurrency
- Simulate multiple users placing orders simultaneously
- Thread-safe order processing
- Asynchronous receipt generation

## Technical Architecture

### Spring Boot Features
- **Auto-configuration**: Minimal configuration required
- **Dependency Injection**: @Autowired annotations throughout
- **Component Scanning**: Automatic bean discovery
- **Profile Management**: Different configurations for dev/prod

### Spring Data JPA
- **Repository Pattern**: Clean data access layer
- **Custom Queries**: @Query annotations for complex operations
- **Automatic CRUD**: Built-in database operations
- **Transaction Management**: @Transactional support

### Spring Security
- **Password Encoding**: BCrypt password hashing
- **Role-based Access**: Admin/Customer role separation
- **Authentication**: Username/password validation

### Design Patterns
- **Repository Pattern**: Data access abstraction
- **Service Layer Pattern**: Business logic separation
- **Dependency Injection**: Loose coupling
- **MVC Pattern**: Clear separation of concerns

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check MySQL service is running
   - Verify credentials in application.properties
   - Application will fallback to H2 for demonstration

2. **Port Already in Use**
   - Change port in application.properties:
   ```properties
   server.port=8081
   ```

3. **Maven Dependencies**
   - Run `mvn clean install` to download dependencies
   - Check internet connection for repository access

4. **Java Version Issues**
   - Ensure Java 17+ is installed
   - Set JAVA_HOME environment variable

### Performance Tips
- Use connection pooling for production databases
- Configure JPA batch processing for large datasets
- Implement caching for frequently accessed data
- Monitor thread pool sizes for optimal concurrency

## License

This project is created for educational purposes demonstrating enterprise Java development with Spring Boot.

## Future Enhancements

- REST API endpoints for web integration
- Email notifications for order confirmations
- Inventory analytics and reporting
- Product categories and subcategories
- Multi-location inventory support
- Barcode scanning integration

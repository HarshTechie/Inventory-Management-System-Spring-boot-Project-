# Inventory Management System - Frontend & Backend Integration

This project integrates the Spring Boot backend with the React frontend to provide a complete web-based inventory management system.

## Features Integrated

### Authentication
- ✅ User login/logout
- ✅ User registration with role selection (ADMIN/CUSTOMER)
- ✅ Session management with localStorage
- ✅ Role-based access control

### Product Management
- ✅ View all products
- ✅ Add new products (Admin only)
- ✅ Delete products (Admin only)
- ✅ Real-time stock status
- ✅ Low stock indicators

### Order Management
- ✅ Place orders
- ✅ View order history
- ✅ Cancel pending orders
- ✅ Real-time inventory updates

### Dashboard
- ✅ Real-time statistics
- ✅ Product count
- ✅ Order count
- ✅ Low stock alerts
- ✅ Pending orders count

## How to Run

### Prerequisites
- Java 17+
- Maven
- Node.js 16+
- MySQL database

### Quick Start
1. **Run the integrated system:**
   ```bash
   # Windows
   run-integrated.bat
   
   # Or manually:
   # Terminal 1 - Backend
   cd Backend
   mvn spring-boot:run
   
   # Terminal 2 - Frontend  
   cd Frontend
   npm run dev
   ```

2. **Access the application:**
   - Frontend: http://localhost:5173
   - Backend API: http://localhost:8080/api

### Default Admin Account
- Username: `admin`
- Password: `admin123`

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration
- `GET /api/auth/user/{username}` - Get user by username

### Products
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create product (Admin only)
- `PUT /api/products/{id}` - Update product (Admin only)
- `DELETE /api/products/{id}` - Delete product (Admin only)
- `GET /api/products/available` - Get available products
- `GET /api/products/low-stock` - Get low stock products

### Orders
- `GET /api/orders` - Get all orders
- `GET /api/orders/{id}` - Get order by ID
- `POST /api/orders` - Create order
- `GET /api/orders/user/{userId}` - Get orders by user
- `GET /api/orders/recent` - Get recent orders
- `PUT /api/orders/{id}/status` - Update order status
- `DELETE /api/orders/{id}` - Cancel order

## Database Configuration

The system uses MySQL with the following configuration:
- Database: `inventory_db`
- Host: `localhost:3306`
- Username: `root`
- Password: `@GOOGLYme2004`

The database will be created automatically if it doesn't exist.

## Key Changes Made

### Backend Changes
1. **Converted from console to web application**
   - Added Spring Boot Web starter
   - Changed `spring.main.web-application-type` to `servlet`
   - Added server port configuration

2. **Created REST API Controllers**
   - `ProductRestController` - Product CRUD operations
   - `OrderRestController` - Order management
   - `AuthRestController` - Authentication endpoints

3. **Added CORS Configuration**
   - Enabled cross-origin requests from frontend
   - Configured for `http://localhost:5173`

### Frontend Changes
1. **Created API Service Layer**
   - Centralized API calls in `services/api.js`
   - Error handling and response processing

2. **Added Authentication Context**
   - Global state management for user authentication
   - Protected routes and role-based access

3. **Updated Components**
   - Integrated all components with backend APIs
   - Real-time data fetching and updates
   - Form validation and error handling

4. **Enhanced UI/UX**
   - Loading states and error messages
   - Responsive design with Bootstrap
   - Role-based navigation

## Testing the Integration

1. **Register a new user:**
   - Go to http://localhost:5173/register
   - Create an account with ADMIN role

2. **Add products:**
   - Login as admin
   - Navigate to "Add Product"
   - Create some sample products

3. **Place orders:**
   - Login as customer
   - Go to "Place Order"
   - Select products and place orders

4. **View dashboard:**
   - Check the home page for real-time statistics
   - Verify counts update based on actual data

## Troubleshooting

### Common Issues
1. **Backend won't start:**
   - Check MySQL is running
   - Verify database credentials in `application.properties`

2. **Frontend can't connect to backend:**
   - Ensure backend is running on port 8080
   - Check CORS configuration

3. **Database connection issues:**
   - Verify MySQL is installed and running
   - Check database credentials
   - Ensure `inventory_db` database exists

### Logs
- Backend logs: Check console output
- Frontend logs: Check browser developer tools
- Database logs: Check MySQL logs

## Next Steps

The system is now fully integrated and functional. You can:
1. Add more product categories
2. Implement order status updates
3. Add product search and filtering
4. Implement user profile management
5. Add order history and reporting features

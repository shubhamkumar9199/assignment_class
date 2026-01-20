# 🛒 E-Commerce Backend API

A minimal e-commerce backend built with **Spring Boot** and **MongoDB**.

## ⚡ Quick Start

```bash
# Clone & run
.\mvnw.cmd spring-boot:run
```
App runs at: `http://localhost:8080`

## 🔧 Tech Stack

| Component | Technology |
|-----------|------------|
| Backend | Spring Boot 2.7 |
| Database | MongoDB |
| Payments | Razorpay |
| Java | 1.8+ |

## 📡 API Endpoints

### Products
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/products` | List all products |
| `POST` | `/api/products` | Create product |

### Cart
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/cart/{userId}` | Get user's cart |
| `POST` | `/api/cart/add` | Add item to cart |
| `DELETE` | `/api/cart/{userId}/clear` | Clear cart |

### Orders
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/orders/place` | Create order from cart |
| `GET` | `/api/orders/{orderId}` | Get order status |

### Payments
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/payments/create-order` | Create payment session |
| `POST` | `/api/payments/webhook` | Payment callback |

## 📝 Sample Usage

**1. Create a product:**
```json
POST /api/products
{
  "name": "Laptop",
  "price": 50000,
  "stock": 10
}
```

**2. Add to cart:**
```json
POST /api/cart/add
{
  "userId": "user123",
  "productId": "<product-id>",
  "quantity": 2
}
```

**3. Place order:**
```json
POST /api/orders/place
{
  "userId": "user123"
}
```

**4. Create payment:**
```json
POST /api/payments/create-order
{
  "userId": "<order-id>"
}
```

## 🔄 Order Flow

```
Add to Cart → Place Order → Create Payment → Webhook Updates Status
     ↓              ↓              ↓                   ↓
  CartItem      Order:CREATED   Payment:PENDING   Order:PAID
```

## ⚙️ Configuration

Edit `src/main/resources/application.yaml`:

```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/ecommerce_db

razorpay:
  key:
    id: your_key_id
    secret: your_secret
```

## 📁 Project Structure

```
src/main/java/com/example/e_commerce1/
├── controller/   # API endpoints
├── service/      # Business logic
├── repository/   # Database access
├── model/        # Entities (Product, Order, etc.)
├── dto/          # Request/Response objects
└── config/       # Razorpay config
```

## 🐛 Troubleshooting

| Issue | Solution |
|-------|----------|
| `mvn not found` | Use `.\mvnw.cmd` instead |
| MongoDB connection | Ensure MongoDB runs on port 27017 |
| Port 8080 in use | Change port in `application.yaml` |

---

**Student Project** • Built with Spring Boot + MongoDB

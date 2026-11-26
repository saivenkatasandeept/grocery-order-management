# Online Grocery – Order Management API

A RESTful service built with **Spring Boot 3 (Java 17)**, **Spring Data JPA** and **MySQL** (H2 available for quick runs/tests) to manage **customers**, **grocery items** and **orders**.

## Data model

| Entity | Fields |
|---|---|
| Customer | id, name, email (unique), address, phone |
| GroceryItem | id, name, category, price, quantity |
| Order | id, customer (many-to-one), groceryItems (many-to-many via `order_items`), orderDate, totalPrice |

* A customer can have many orders.
* An order contains one or more grocery items; an item can be in many orders.
* `totalPrice` is computed as the **sum of the prices of the items** in the order. `orderDate` defaults to today if omitted.
* Stock `quantity` on an item is plain data – it is **not** decremented by orders (keeps the system free of complex business logic).

## Run it

### Option A – MySQL (default)
1. Start MySQL (database `grocery_db` is auto-created).
2. Set credentials (defaults: `root` / `root`):
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/grocery_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   export DB_USERNAME=root
   export DB_PASSWORD=yourpassword
   ```
3. `mvn spring-boot:run`

### Option B – In-memory H2 (no DB install needed)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

API base URL: `http://localhost:8080`

## Tests
```bash
mvn test
```
Unit tests (Mockito) for the customer and order services, plus MockMvc integration tests on H2 covering CRUD flow, validation (400), not-found (404) and conflicts (409).

## Endpoints

### Customers – `/api/customers`
| Method | URL | Description | Success |
|---|---|---|---|
| POST | `/api/customers` | Create customer | 201 |
| GET | `/api/customers` | List customers | 200 |
| GET | `/api/customers/{id}` | Get customer | 200 |
| PUT | `/api/customers/{id}` | Update customer | 200 |
| DELETE | `/api/customers/{id}` | Delete customer (409 if they have orders) | 204 |
| GET | `/api/customers/{id}/orders` | Orders of a customer | 200 |

```json
{ "name": "Asha Rao", "email": "asha@example.com", "address": "12 MG Road, Bengaluru", "phone": "9876543210" }
```

### Grocery items – `/api/grocery-items`
| Method | URL | Description | Success |
|---|---|---|---|
| POST | `/api/grocery-items` | Create item | 201 |
| GET | `/api/grocery-items` | List items | 200 |
| GET | `/api/grocery-items/{id}` | Get item | 200 |
| PUT | `/api/grocery-items/{id}` | Update item | 200 |
| DELETE | `/api/grocery-items/{id}` | Delete item (409 if used in an order) | 204 |

```json
{ "name": "Milk 1L", "category": "Dairy", "price": 2.50, "quantity": 100 }
```

### Orders – `/api/orders`
| Method | URL | Description | Success |
|---|---|---|---|
| POST | `/api/orders` | Create order | 201 |
| GET | `/api/orders` | List orders | 200 |
| GET | `/api/orders/{id}` | Get order | 200 |
| PUT | `/api/orders/{id}` | Update order (customer, items, date) | 200 |
| DELETE | `/api/orders/{id}` | Delete order | 204 |

Request:
```json
{ "customerId": 1, "groceryItemIds": [1, 2], "orderDate": "2026-11-27" }
```
Response:
```json
{
  "id": 1,
  "customerId": 1,
  "customerName": "Asha Rao",
  "groceryItems": [
    { "id": 1, "name": "Milk 1L", "category": "Dairy", "price": 2.50, "quantity": 100 },
    { "id": 2, "name": "Bread", "category": "Bakery", "price": 1.75, "quantity": 50 }
  ],
  "orderDate": "2026-11-27",
  "totalPrice": 4.25
}
```

## Error handling
All errors return a consistent JSON body:
```json
{ "timestamp": "...", "status": 404, "error": "Not Found", "message": "Customer not found with id: 99", "path": "/api/customers/99", "details": null }
```

| Status | When |
|---|---|
| 400 | Validation failure (`details` lists each field), malformed JSON, bad path/param type |
| 404 | Customer / item / order (or an id referenced by an order) does not exist |
| 409 | Duplicate customer email; deleting a customer/item that is referenced by orders |
| 500 | Unexpected server error |

## Project structure
```
src/main/java/com/example/grocery
├── controller   # REST controllers
├── service      # business/CRUD logic
├── repository   # Spring Data JPA repositories
├── entity       # JPA entities
├── dto          # request/response/error objects
└── exception    # custom exceptions + @RestControllerAdvice
```

A Postman collection is available in `postman/Grocery-Order-API.postman_collection.json`.

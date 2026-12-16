# Inventory and Stock Management System

**Course / Subject:** `1BCS302 – Object Oriented Programming with Java`  
**Tech Stack:** Java 17, Spring Boot 3, Spring MVC, Spring Data JPA (Hibernate), MySQL, Thymeleaf, HTML5, CSS3, JavaScript, Bootstrap 5, Chart.js, Maven

---

## 1. Project Overview

**StockPulse (Inventory and Stock Management System)** is a complete, responsive, full-stack web application built to manage products, suppliers, real-time Stock IN / Stock OUT operations, low-stock alerts, and printable inventory reports backed by a MySQL relational database.

### Key Features
- **Responsive Dashboard UI:** Works seamlessly across Android phones, iPhones, tablets, laptops, and desktops using Bootstrap 5 grid layouts, responsive tables, and a collapsible mobile navigation drawer.
- **Session-Based Admin Login & Logout:** Protects all dashboard, product, supplier, stock, and report routes using `HttpSession` and `HandlerInterceptor`.
- **Analytics Dashboard:** Live KPI cards (Total Products, Total Stock Quantity, Low-Stock Items, Total Suppliers, Inventory Cost & Retail Value) plus interactive Chart.js visualizations and recent transactions.
- **Product Management (CRUD):** Add, edit, view full details modal, delete (with confirmation), search by product name / ID / code, filter by category, filter low-stock items, and paginate results.
- **Expiry Date Tracking:** Set optional product expiry dates and view in-app dashboard alerts for stocked products expiring within three days or already expired.
- **Admin Notifications:** Persistent low-stock and expiry notifications appear in the navigation bell with an unread count and mark-as-read controls.
- **Stock IN / Stock OUT Management:** Automatically updates product stock levels inside database transactions, records full audit history, previews projected stock before submission, prevents Stock OUT when stock is insufficient, and flags low-stock warnings.
- **Supplier Management (CRUD):** Add, edit, delete (safely blocked if linked products exist), search, paginate, and view supplier details with linked products.
- **Printable Reports:** Full Inventory Valuation Report, Low-Stock Report, and Stock Transaction History Report with dedicated print styling (`Print / Save as PDF`).

---

## 2. Login Configuration & Security Note

The admin username and password are configured outside the repository using `APP_ADMIN_USERNAME` and `APP_ADMIN_PASSWORD`. No working credentials are committed. The session-based login mechanism is intended for academic and local demonstrations; production deployments should use Spring Security, BCrypt/Argon2 password hashing, CSRF protection, HTTPS, and a managed secrets store.

---

## 3. Java OOP Concepts Demonstrated

This project applies Object-Oriented Programming principles naturally to real inventory workflows:

| OOP Concept | Where It Is Implemented | Purpose |
|---|---|---|
| **Encapsulation** | `BaseEntity`, `User`, `Supplier`, `Product`, `StockTransaction`, and DTOs | Fields are `private` with public getters/setters. `Product` protects stock invariants via `increaseStock(int)` and `decreaseStock(int)`. |
| **Inheritance** | `BaseEntity` (`@MappedSuperclass`) inherited by `User`, `Supplier`, `Product`, `StockTransaction`; `BaseStockProcessor` inherited by `StockInProcessor` and `StockOutProcessor`; `InventoryException` base exception class | Eliminates duplicated `id`, `createdAt`, `updatedAt` audit fields, shares stock-processing template logic, and structures domain exceptions. |
| **Abstraction** | Interfaces `InventoryOperations`, `SupplierOperations`, `StockOperations`, `StockTransactionProcessor`, `ReportOperations`, `AuthOperations`; abstract classes `BaseEntity`, `BaseStockProcessor` | Separates business contracts from JPA/Hibernate persistence implementations. |
| **Polymorphism (Overriding)** | `StockInProcessor` and `StockOutProcessor` override `applyStockChange()`, `resolveUnitPrice()`, `getSupportedType()`, and `getDefaultRemarks()` | `StockService` dispatches transactions dynamically through `Map<TransactionType, StockTransactionProcessor>` without brittle conditional chains. |
| **Polymorphism (Overloading)** | `InventoryOperations.searchProducts(String, Pageable)` & `searchProducts(String, String, boolean, Pageable)`; overloaded entity constructors | Provides clean APIs for simple keyword search vs. multi-criteria filtering. |
| **Exception Handling** | `ResourceNotFoundException`, `InsufficientStockException`, `DuplicateResourceException`, `InvalidOperationException`, `GlobalExceptionHandler` | Prevents invalid states (such as negative stock) and returns clean UI error screens or JSON responses. |
| **Collections & Packages** | `List`, `Map`, `EnumMap`, `LinkedHashMap` in `StockService` and `ReportService`; modular packages (`controller`, `service`, `repository`, `entity`, `dto`, `config`, `exception`) | Groups category analytics, registers polymorphic processors, and maintains clean MVC separation. |

---

## 4. Folder Structure

```text
InventoryManagementSystem/
├── pom.xml
├── README.md
├── database/
│   └── schema.sql
├── backend/
│   ├── package.json
│   ├── server.js
│   └── src/
│       ├── main/
│       │   ├── java/com/inventory/
│       │   │   ├── InventoryManagementApplication.java
│       │   │   ├── config/
│       │   │   ├── controller/
│       │   │   ├── dto/
│       │   │   ├── entity/
│       │   │   ├── exception/
│       │   │   ├── repository/
│       │   │   └── service/
│       │   └── resources/
│       │       └── application.example.properties
│       └── test/java/com/inventory/
└── frontend/
    └── src/main/resources/
        ├── static/
        │   ├── css/styles.css
        │   └── js/
        │       ├── app.js
        │       └── dashboard.js
        └── templates/
            ├── fragments/layout.html
            ├── login.html
            ├── dashboard.html
            ├── products.html
            ├── add-product.html
            ├── edit-product.html
            ├── suppliers.html
            ├── stock-management.html
            ├── reports.html
            └── error.html
```

The root Maven build compiles the backend and packages the frontend resources together so the existing Thymeleaf application continues to run as one Spring Boot app.

---

## 5. Prerequisites & Installation

Ensure the following tools are installed on your computer:
1. **Java Development Kit (JDK) 17** (e.g., Eclipse Temurin 17)
2. **Apache Maven 3.8+**
3. **MySQL Server 8.0+**

---

## 6. MySQL Database Setup

1. Start your **MySQL Server**.
2. Optionally run `database/schema.sql` in MySQL Workbench or the MySQL CLI:
   ```sql
   SOURCE database/schema.sql;
   ```
   *(Note: The JDBC URL in `application.properties` includes `createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update`, so Spring Boot will also automatically create the `inventory_management` database and tables on first startup.)*
3. Copy `backend/src/main/resources/application.example.properties` to `backend/src/main/resources/application.properties`. The latter is ignored by Git and should remain local. Configure `DB_USERNAME`, `DB_PASSWORD`, `APP_ADMIN_USERNAME`, and `APP_ADMIN_PASSWORD` in your environment before starting the application.

---

## 7. Running the Application

Open a terminal inside the `InventoryManagementSystem` folder, set the environment variables listed above, and run:

```bash
mvn spring-boot:run
```

Once started, open your browser and visit:
- **URL:** `http://localhost:8080/login`

Expiry alerts are displayed on the dashboard for products that have stock remaining and whose expiry date is today, within the next three days, or in the past. The alert is in-app and appears when the admin opens the dashboard.

To run the unit tests:
```bash
mvn test
```

### Optional Node.js health server

The inventory application continues to run on Spring Boot. For a separate local health check, run:

```bash
npm --prefix backend start
```

The server listens on `127.0.0.1:3001` by default and responds to `GET /health`. Set `PORT` to change the port.

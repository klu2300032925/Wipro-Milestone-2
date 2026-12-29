# Gamyra — Vehicle Rental Management System

A complete, production-structured full-stack **Vehicle Rental Management System** built strictly with:

- **Frontend:** HTML, CSS, JavaScript (served directly by Spring Boot's embedded Tomcat — no Node.js, PHP, React, or separate frontend server required)
- **Backend:** Java 21, Spring Boot 3.2, Spring MVC, Spring Data JPA, Hibernate, Spring Security (BCrypt + server-side `HttpSession` RBAC)
- **Database:** MySQL 8.0 (`vehicle_rental_db`)

---

## Project Structure

```text
vehicle-rental-system/
├── frontend/
│   ├── index.html                 # Modern landing page with live fleet search & stats
│   ├── login.html                 # Unified Customer & Admin login
│   ├── register.html              # Customer registration with license & ID proof
│   ├── vehicles.html              # Searchable, filterable vehicle catalog
│   ├── vehicle-details.html       # Specs, date availability & live charge estimator
│   ├── booking.html               # Booking checkout with coupon & optional payment
│   ├── customer-dashboard.html    # Customer bookings, payments, receipts, profile, password
│   ├── admin-dashboard.html       # Complete Admin console (CRUD, returns, reports, CSV)
│   ├── css/
│   │   ├── styles.css
│   │   └── dashboard.css
│   ├── js/
│   │   ├── api.js                 # Shared API client, session helpers, receipt renderer
│   │   ├── navbar.js              # Session-aware navigation bar
│   │   ├── home.js
│   │   ├── auth.js
│   │   ├── vehicles.js
│   │   ├── vehicle-details.js
│   │   ├── booking.js
│   │   ├── customer-dashboard.js
│   │   └── admin-dashboard.js
│   └── images/                    # Crisp SVG category visuals
├── backend/
│   ├── pom.xml
│   ├── mvnw.cmd
│   ├── uploads/vehicles/          # Secure uploaded vehicle images
│   └── src/
│       ├── main/java/com/vehiclerental/
│       │   ├── VehicleRentalApplication.java
│       │   ├── config/            # WebConfig, DataInitializer
│       │   ├── controller/        # REST controllers (public, customer, admin)
│       │   ├── dto/               # Validated request/response DTOs
│       │   ├── entity/            # 11 JPA entities + enums
│       │   ├── exception/         # GlobalExceptionHandler + custom exceptions
│       │   ├── repository/        # 11 Spring Data JPA repositories
│       │   ├── security/          # SecurityConfig, BCrypt, session RBAC
│       │   └── service/           # Business logic & transactional workflows
│       ├── main/resources/
│       │   └── application.properties
│       └── test/
│           ├── java/com/vehiclerental/VehicleRentalIntegrationTest.java
│           └── resources/application-test.properties
├── database/
│   └── database.sql               # Full MySQL schema (11 tables) + starter catalog
├── .vscode/
│   └── settings.json
└── README.md
```

---

## Database Tables (`vehicle_rental_db`)

1. `admins`
2. `customers`
3. `vehicle_categories`
4. `vehicle_brands`
5. `vehicles`
6. `coupons`
7. `bookings`
8. `rental_charges`
9. `payments`
10. `maintenance`
11. `` `returns` `` (backticked safely for MySQL 8 compatibility)

---

## Service Architecture (All 6 Required Services)

| Required Service | Implementation |
|---|---|
| `AuthService` | Registration (Customer & Admin), BCrypt login, session RBAC, password change |
| `UserService` | Customer & Admin profile lookup/updates (`UserService` facade + `CustomerService`) |
| `VehicleService` | Full CRUD, 9 categories, 45 brands, 113+ vehicles, availability & image uploads |
| `BookingService` | Reservations, overlap prevention, pricing/coupons, extensions, returns, invoices |
| `PaymentService` | Payment processing, auto-confirm on full payment, receipts, deposits & refunds |
| `NotificationService` | Persistent MySQL notifications (welcome, booking, payment, confirm, return, feedback) with live navbar bell |

> Plus **Customer Feedback & Ratings (`FeedbackService`)** linked to bookings & vehicle detail pages!

## Default Credentials & Creating Your Own Admin Account

| Role  | Username / Email | Password |
|-------|------------------|----------|
| Admin (default) | `admin` or `admin@vehiclerental.com` | `Admin@123` |

- **Create your own Admin account:** Open [http://localhost:8080/register.html?role=admin](http://localhost:8080/register.html?role=admin) (or click **Create Admin Account** on the Register page, or use **Admin Accounts → + Create Admin** inside the Admin Dashboard).
- Any username, email, and password you create is **BCrypt-hashed and saved directly into the MySQL `admins` table**.
- To restrict public admin signup later in production, set `app.admin.allow-public-registration=false` in `application.properties`.
- Customers register their own accounts from `/register.html`. All passwords are securely hashed using **BCrypt**.

---

## Complete VS Code Setup Instructions

### 1. Install Java (JDK 21)
1. Download and install **Eclipse Temurin JDK 21** or **Oracle JDK 21**.
2. Verify in VS Code terminal:
   ```powershell
   java -version
   ```
3. Recommended VS Code extensions:
   - **Extension Pack for Java** (Microsoft)
   - **Spring Boot Extension Pack** (VMware)
   - **MySQL** (optional, or use MySQL Workbench)

### 2. Install MySQL Server 8.0
1. Install **MySQL Server 8.0** (and MySQL Workbench if desired).
2. Ensure the `MySQL80` Windows service is running (`services.msc` or `Start-Service MySQL80`).
3. Verify MySQL is accessible:
   ```powershell
   & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
   ```

### 3. Create the Database & Tables
Run `database/database.sql` in **MySQL Workbench** or via CLI:
```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source D:/CAPSTONE PROJECT/vehicle-rental-system/database/database.sql"
```
This creates `vehicle_rental_db`, all 11 tables with foreign keys/constraints, the default admin account, starter categories, brands, sample fleet vehicles, and coupons.

### 4. Configure MySQL Connection
Open [`backend/src/main/resources/application.properties`](backend/src/main/resources/application.properties) and update your MySQL credentials if different from `root` / `root`:
```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/vehicle_rental_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:root}
```
You can also pass them as environment variables without editing the file:
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

### 5. Open the Project in VS Code & Run the Backend
1. Open VS Code -> **File -> Open Folder...** -> select `vehicle-rental-system`.
2. Open the integrated terminal (`Ctrl + \``).
3. Run:
   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
   Wait until you see `Started VehicleRentalApplication`.

### 6. Frontend Connection (Automatic — No Separate Server!)
Spring Boot's embedded Tomcat automatically serves the entire `frontend/` directory directly from disk (`WebConfig.java`) on the **same origin** as the REST API (`/api/**`), so:
- Session cookies (`VRS_SESSION`, `HttpOnly`, `SameSite=Lax`) work seamlessly with zero CORS friction.
- Editing any file in `frontend/` updates instantly on browser refresh.
- No Node.js, Live Server, PHP, or XAMPP is required.

### 7. Open in Browser
Navigate to:
- **Home Page:** http://localhost:8080/
- **Browse Vehicles:** http://localhost:8080/vehicles.html
- **Login (Customer / Admin):** http://localhost:8080/login.html
- **Register (Customer):** http://localhost:8080/register.html
- **Customer Dashboard:** http://localhost:8080/customer-dashboard.html
- **Admin Dashboard:** http://localhost:8080/admin-dashboard.html

---

## Key Business Logic Implemented

- **Overlap Prevention:** Transactional JPQL range checks reject overlapping `PENDING`, `CONFIRMED`, or `ACTIVE` bookings with `409 Conflict`.
- **Automatic Rental Charges:** Supports `DAILY` and `HOURLY` billing, coupon validation (`PERCENTAGE` with optional cap or `FLAT`), and 10% tax.
- **Vehicle Returns:** Automatically calculates late hours & late fees (`1.5x` hourly rate after a 30-min grace period), adds damage fees, recomputes tax/total, and moves `MAJOR_DAMAGE` vehicles to `MAINTENANCE`.
- **Maintenance Sync:** Setting a maintenance record to `IN_PROGRESS` automatically sets the vehicle to `MAINTENANCE`; completing or cancelling restores `AVAILABLE` (unless active bookings exist).
- **Security:** BCrypt password hashing, server-side `HttpSession`, strict role-based route protection (`/api/admin/**` = ADMIN only, `/api/customer/**` = CUSTOMER only with ownership checks), parameterized JPA queries (SQL injection protection), XSS escaping in JS, and validated image uploads (JPG/PNG/WEBP, max 5 MB).
- **Reports & Export:** Live daily (30 days), monthly (12 months), and yearly (5 years) revenue charts (pure HTML5 Canvas) plus downloadable CSV exports for revenue and bookings.

---

## Running Automated Tests

```powershell
cd backend
.\mvnw.cmd test
```
Runs the full end-to-end Spring Boot integration test suite verifying auth, RBAC, CRUD, overlap prevention, coupon calculation, payments, receipts, returns with late/damage fees, maintenance sync, reports, CSV export, and static page serving.

# ParkPilot – Smart Parking Reservation & Management System

ParkPilot is a fully integrated, smart parking management platform designed to allow drivers to search, reserve, pay for, and manage parking slots in real time. The project is built using a clean, layered architecture with a Spring Boot backend, a persistent H2 database, STOMP WebSockets for live status feeds, and a native HTML5/CSS3/Vanilla JS frontend.

---

## Key Features

1. **User Authentication & Session Management**:
   - Secure stateless authentication using JWT.
   - Separate dashboards and permissions for User (Driver), Admin, and Security Checkpoint roles.
   - Remember Me functionality with client-side credential caching.

2. **Interactive Slots Allocation Map**:
   - Color-coded parking grids displaying real-time slot states:
     - **Green** (Available): Click to reserve.
     - **Yellow** (Reserved): Currently locked by another driver.
     - **Red** (Occupied): Vehicle is parked in the bay.
   - Live WebSocket STOMP broadcast updates when slots change status.

3. **Mock Checkout & Payments**:
   - Duration-based fare calculation (Base rate: ₹100.00/hour).
   - Mock card transaction simulation confirming bookings instantly.

4. **Security Checkpoint Integration**:
   - Automated QR Code generation (ZXing utility) containing reservation receipts.
   - Security desk scanning simulation validating check-ins and check-outs, updating lot occupancy.

5. **Automated Reservation Scheduler**:
   - Runs background schedules periodically to automatically release expired pending reservations (default: 15 minutes without payment) and missed check-ins.

---

## Technology Stack

* **Backend Framework**: Spring Boot 3.3.0 (Java 21 / 26 support)
* **Build Tool**: Apache Maven
* **Database**: Persistent File-based H2 Database (`./data/parkpilotdb`)
* **Security & Auth**: Spring Security 6.x, JWT (Json Web Tokens), BCrypt Password Encoder
* **Real-time Updates**: Spring WebSockets, SockJS, STOMP Messaging Broker
* **QR Utilities**: Google ZXing Library
* **API Documentation**: Springdoc OpenAPI / Swagger UI
* **Frontend UI**: Responsive HTML5, Vanilla CSS3, Client-side Vanilla JavaScript

---

## Database Configuration

By default, the application is configured to run on a persistent, local H2 file database. The data is stored in the `./data/parkpilotdb` directory of the project, meaning registrations and bookings are preserved even when the server restarts.

The database is automatically seeded on startup with default parking lots, color-coded slots, user accounts, and credentials.

---

## Default Seeding Credentials

For manual testing, the database seeder pre-populates the following accounts:

| Role | Email Address | Password |
| :--- | :--- | :--- |
| **Administrator** | `admin@parkpilot.com` | `admin123` |
| **Security Checkpoint** | `security@parkpilot.com` | `security123` |
| **Standard User (Driver)** | `user@parkpilot.com` | `user123` |

---

## Setup & Running Instructions

### Prerequisites
* Java 21 or higher installed.
* Maven installed (or use the provided Maven wrapper `mvnw`).

### 1. Build and Run the Backend Server
Run the Maven wrapper task to compile the application and start the Tomcat container on port `8080`:

```powershell
./mvnw spring-boot:run
```

### 2. Access the Application Portal
Once the console prints `Started ParkPilotApplication`, open your browser and navigate to:
* **App URL**: `http://localhost:8080/index.html`

*Note: Since Spring Boot natively hosts static files from the `src/main/resources/static/` directory under port `8080`, running the pages directly on this port avoids any cross-origin resource sharing (CORS) blockers.*

### 3. Open API Docs / Swagger Interface
To inspect or test REST endpoints directly, go to:
* **Swagger UI**: `http://localhost:8080/swagger-ui.html`

---

ParkPilot – Smart Parking Reservation System
Developed By:
Shravani & Jitesh
© 2026 ParkPilot. All Rights Reserved.

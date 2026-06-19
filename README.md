# 🚗 ParkIQ — Smart Parking Allocation System

A full-stack smart parking system with real-time slot allocation, BFS pathfinding, and a premium UI.

---

## Tech Stack

| Layer    | Technology                           |
|----------|--------------------------------------|
| Frontend | HTML5, CSS3, Vanilla JS, Node/Express|
| Backend  | Java 17, Spring Boot 3.2             |
| Database | PostgreSQL                           |
| Auth     | JWT (Bearer tokens)                  |
| DB Layer | JDBC+ (Spring JdbcTemplate)          |

---

## Project Structure

```
smart-parking/
├── backend/                  ← Spring Boot REST API
│   └── src/main/
│       ├── java/com/smartparking/
│       │   ├── config/       ← JWT, Security, CORS
│       │   ├── controller/   ← AuthController, AdminController, PublicController
│       │   ├── dto/          ← Request/Response DTOs
│       │   ├── model/        ← Domain models
│       │   ├── repository/   ← JDBC repositories
│       │   └── service/      ← Business logic + BFS pathfinding
│       └── resources/
│           ├── application.properties
│           ├── schema.sql    ← PostgreSQL schema (auto-runs)
│           └── data.sql      ← Default admin seed
└── frontend/                 ← Node.js + Express server
    ├── server.js             ← Proxies /api → Spring Boot
    └── public/
        ├── index.html        ← User parking portal (premium UI)
        └── admin.html        ← Admin control panel
```

---

## Quick Setup

### 1. PostgreSQL

```sql
-- Create the database (schema auto-creates on boot)
CREATE DATABASE smart_parking;
```

Update `backend/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/smart_parking
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
```

### 2. Start the Backend

```bash
cd backend
./mvnw spring-boot:run
# OR: mvn spring-boot:run
```

Backend runs at: `http://localhost:8080/api`

### 3. Start the Frontend

```bash
cd frontend
npm install
npm start
```

Frontend runs at: `http://localhost:3000`

---

## Default Admin Login

| Field    | Value       |
|----------|-------------|
| Username | `admin`     |
| Password | `Admin@123` |

---

## Admin Workflow

### Step 1 — Create a Parking Area
Go to **Areas** → **New Area**. Set the grid size (e.g. 12 rows × 20 cols) and number of floors.

### Step 2 — Build the Map
Go to **Map Builder** → select your area. Paint the grid:
- 🟩 **Slot tools** — Standard, Compact, VIP, EV, Accessible
- 🚪 **Gate** — mark entry/exit points
- 🛗 **Lift** — multi-floor connectors
- 🧱 **Obstacles** — walls, pillars, stairs, walkways
- Click **Save Map** when done.

### Step 3 — Add Gates & Lifts manually (optional)
Use **Gates & Lifts** page for fine-grained control.

---

## User Workflow

1. Open `http://localhost:3000`
2. Select **Parking Area**
3. Choose **Entry Gate**, **Floor**, **Slot Type**
4. Set **Start Time** and **Duration**
5. Click **Find Nearest Slot →**
6. The map shows the **red path** from your gate to the recommended slot
7. **Confirm & Book** or **Find Another Slot**

---

## REST API Reference

### Auth
| Method | Endpoint           | Description        |
|--------|--------------------|--------------------|
| POST   | `/api/auth/login`  | Admin login → JWT  |

### Public (User)
| Method | Endpoint                       | Description               |
|--------|--------------------------------|---------------------------|
| GET    | `/api/public/areas`            | List all areas            |
| GET    | `/api/public/areas/{id}/map`   | Full map with all objects |
| POST   | `/api/public/find-slot`        | BFS nearest slot search   |
| POST   | `/api/public/confirm-booking`  | Confirm and book slot     |

### Admin (JWT required)
| Method | Endpoint                            | Description        |
|--------|-------------------------------------|--------------------|
| GET    | `/api/admin/areas`                  | List areas         |
| POST   | `/api/admin/areas`                  | Create area        |
| POST   | `/api/admin/areas/{id}/slots/bulk`  | Bulk add slots     |
| POST   | `/api/admin/areas/{id}/gates`       | Add gate           |
| POST   | `/api/admin/areas/{id}/lifts`       | Add lift           |
| POST   | `/api/admin/areas/{id}/obstacles`   | Add obstacle       |
| PATCH  | `/api/admin/slots/{id}/status`      | Update slot status |
| GET    | `/api/admin/areas/{id}/stats`       | Dashboard stats    |
| GET    | `/api/admin/areas/{id}/bookings`    | All bookings       |

---

## Pathfinding Algorithm

The backend uses **BFS (Breadth-First Search)** on the map grid:
- **Start node**: Entry gate position
- **Blocked nodes**: walls, pillars, occupied slots
- **Target**: nearest available slot
- **Path**: shortest walkable route returned as list of `[row, col]` coordinates
- Frontend **animates the red path** cell-by-cell on the map canvas

---

## Slot Types

| Type      | Symbol | Description            |
|-----------|--------|------------------------|
| STANDARD  | S      | Regular car slot       |
| COMPACT   | C      | Small car slot         |
| VIP       | V      | Premium reserved slot  |
| EV        | ⚡     | Electric vehicle       |
| HANDICAP  | ♿     | Accessible parking     |

---

## Environment Variables (Frontend)

Create `frontend/.env`:
```
PORT=3000
API_URL=http://localhost:8080
SESSION_SECRET=your-secret-here
```

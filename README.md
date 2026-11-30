# CampusConnect — College Event Management System

**CampusConnect** is a full-stack college event management web application built with **Java 21 + Spring Boot**, **Spring Security (JWT + BCrypt)**, **Spring Data JPA + SQLite**, **ZXing QR Code Generation**, **AngularJS 1.8**, **Bootstrap 5**, **Chart.js**, and **html5-qrcode**.

---

## Project Folder Structure

```text
CampusConnect/
├── backend/
│   ├── pom.xml
│   ├── data/                                 # Created automatically at runtime for SQLite DB
│   └── src/
│       ├── main/java/com/campusconnect/
│       │   ├── CampusConnectApplication.java
│       │   ├── config/
│       │   │   ├── DataInitializer.java      # Realistic sample data seeding
│       │   │   └── SecurityConfig.java       # JWT, BCrypt, CORS, role access rules
│       │   ├── controller/                   # REST APIs (/api/auth, /api/events, ...)
│       │   ├── dto/                          # Request/Response DTOs with Bean Validation
│       │   ├── entity/                       # JPA Entities & Enums
│       │   ├── exception/                    # ApiException & GlobalExceptionHandler
│       │   ├── repository/                   # Spring Data JPA repositories
│       │   ├── security/                     # JwtTokenProvider, Filter, UserPrincipal
│       │   └── service/                      # Business logic, QR signing/PNG, Email, Analytics
│       ├── main/resources/
│       │   └── application.properties
│       └── test/
│           ├── java/com/campusconnect/CampusConnectIntegrationTest.java
│           └── resources/application-test.properties
├── frontend/
│   ├── index.html                            # SPA Shell (Bootstrap 5, Chart.js, AngularJS, html5-qrcode)
│   ├── css/styles.css                        # Navy/Purple SaaS Theme & Responsive Sidebar
│   ├── js/
│   │   ├── app.js                            # Routes, Role Guards, Auth HTTP Interceptor
│   │   ├── services/api.service.js           # REST API client, AuthService, ToastService
│   │   └── controllers/                      # View controllers
│   └── views/                                # 16 HTML5 templates
├── docs/
│   ├── DATABASE_SCHEMA.md
│   └── API_DOCUMENTATION.md
└── README.md
```

---

## Prerequisites (macOS)

- **Java 21+** (Homebrew OpenJDK 21 or newer)
- **Apache Maven 3.9+** (`brew install maven`)
- **Python 3** (built into macOS) or **Node.js `npx serve`** to serve the static frontend

---

## Installation & Running Locally (macOS)

### 1. Start the Backend (Spring Boot + SQLite)

```bash
cd backend
export JAVA_HOME="/opt/homebrew/opt/openjdk@21"   # optional if default java is 21+
mvn spring-boot:run
```

- The backend starts on **`http://localhost:8080`**.
- SQLite database is automatically created at `backend/data/campusconnect.db`.
- Sample users, 7 categories, 7 events, registrations, attendance, and feedback are seeded automatically on first launch (`campusconnect.seed.enabled=true`).

### 2. Start the Frontend (AngularJS + Bootstrap 5)

Open a second terminal:

```bash
cd frontend
python3 -m http.server 3000
```

- Open **`http://localhost:3000`** in your browser.
- CORS is pre-configured for `http://localhost:3000`, `http://127.0.0.1:3000`, `http://localhost:5500`, and `http://localhost:8000`.

---

## Sample Login Credentials

| Role | Email | Password | Notes |
|---|---|---|---|
| **Admin** | `admin@campusconnect.edu` | `Admin@123` | Full platform analytics, organizer approvals, category & user management |
| **Organizer 1** | `organizer@campusconnect.edu` | `Organizer@123` | ACM Student Chapter — manages HackCampus, Spring Boot Workshop, Seminar |
| **Organizer 2** | `cultural@campusconnect.edu` | `Organizer@123` | Cultural & Sports Council — manages Aurora '26, Futsal, Debate |
| **Pending Organizer** | `pending.org@campusconnect.edu` | `Organizer@123` | `PENDING` status — blocked from login until approved by Admin |
| **Student 1** | `student@campusconnect.edu` | `Student@123` | Aarav Sharma (`CS2024001`) — has upcoming QR passes + 1 pending feedback |
| **Student 2** | `priya@campusconnect.edu` | `Student@123` | Priya Patel (`EC2024014`) |
| **Student 3** | `rohan@campusconnect.edu` | `Student@123` | Rohan Verma (`ME2024029`) |

---

## Optional Email Configuration

Email confirmations are disabled by default (`campusconnect.mail.enabled=false`). To enable SMTP notifications:

```bash
export MAIL_ENABLED=true
export MAIL_FROM=noreply@yourcollege.edu
export SMTP_HOST=smtp.gmail.com
export SMTP_PORT=587
export SMTP_USERNAME=your-smtp-user
export SMTP_PASSWORD=your-app-password
mvn spring-boot:run
```

---

## Testing Instructions

### Automated Integration Tests

```bash
cd backend
mvn test
```

The integration suite (`CampusConnectIntegrationTest`) tests:
1. Public endpoints, categories, and `DRAFT` visibility rules.
2. Role-based security enforcement (`403 Forbidden` for unauthorized role routes and pending organizer login).
3. Full end-to-end event creation, ownership protection, student registration, duplicate registration rejection, ZXing QR PNG download, QR attendance scanning (`INVALID_QR_CODE`, `PRESENT`, `DUPLICATE_ENTRY`), and `COMPLETED` + `PRESENT` feedback rules.

### Manual End-to-End Flow Checklist

1. **Student Flow:** Sign in as `student@campusconnect.edu` → Browse Events → Open an upcoming event → Register → View & download QR Pass PNG.
2. **QR Attendance Flow:** Sign in as `organizer@campusconnect.edu` → Open **QR Attendance Scanner** → Select the event → Scan using webcam, upload the downloaded QR Pass PNG, or paste the registration code → Verify `PRESENT` confirmation → Scan again to verify `DUPLICATE ENTRY` protection.
3. **Feedback Flow:** On Organizer Dashboard, click **Complete** on the event → Log back in as Student → Go to **Event Feedback** → Submit 1–5 star rating & comment.
4. **Admin Flow:** Sign in as `admin@campusconnect.edu` → Review Chart.js Monthly Registrations & Category Distribution → Go to **User Management** → Approve `Siddharth Nair (Robotics Society)`.

---

## Documentation

- [Database Schema](docs/DATABASE_SCHEMA.md)
- [REST API Documentation](docs/API_DOCUMENTATION.md)

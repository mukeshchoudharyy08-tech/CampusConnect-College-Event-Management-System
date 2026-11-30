# Project Report: CampusConnect — College Event Management System

**Date:** November 30, 2026  
**Repository:** `CampusConnect-College-Event-Management-System`  
**Version:** 1.0.0

---

## 1. Executive Summary

**CampusConnect** is a full-stack web platform built to digitize and streamline the complete lifecycle of college campus events—from event creation and category browsing to seat-capped registration, cryptographic QR entry pass generation, gate-side QR attendance verification, post-event feedback, and role-based analytics.

The system uses a decoupled client–server architecture:
- **Backend:** Java 21 + Spring Boot 3.4.3 REST API secured with Spring Security 6, stateless JSON Web Tokens (JWT), and BCrypt password hashing, with ZXing for server-side QR code PNG generation and Spring Data JPA over SQLite (local development/testing) or PostgreSQL (production).
- **Frontend:** AngularJS 1.8.3 Single-Page Application (SPA) styled with Bootstrap 5.3.3, featuring Chart.js 4.4.3 analytics visualizations and `html5-qrcode` 2.3.8 for live webcam and image-upload QR scanning.

---

## 2. Problem Statement & Objectives

### 2.1 Problem Statement
Traditional college event management relies on fragmented tools—Google Forms for registration, spreadsheets for participant tracking, manual roll calls or paper lists at venue entrances, and ad-hoc feedback forms. This creates common operational issues:
- Overbooking or missed registration deadlines due to lack of real-time seat tracking.
- Slow check-in queues and proxy/duplicate attendance entries at event gates.
- No centralized audit trail or verified link between attendance and post-event feedback.
- Limited visibility for club organizers and college administrators into turnout and engagement metrics.

### 2.2 Project Objectives
1. **Centralized Event Discovery:** Provide a searchable, filterable catalog of upcoming and past campus events organized by category.
2. **Role-Based Governance:** Enforce strict access control across three roles (**Student**, **Organizer**, **Administrator**), including mandatory admin approval for new organizer accounts.
3. **Tamper-Resistant Digital Passes:** Issue unique registration codes and HMAC-SHA256–signed QR tokens rendered as downloadable PNG passes.
4. **Fast, Duplicate-Proof Check-In:** Verify QR passes at the venue via webcam, QR image upload, or manual code entry with backend enforcement against invalid, unauthorized, or duplicate scans.
5. **Verified Feedback & Analytics:** Restrict event ratings/reviews to students marked `PRESENT` on `COMPLETED` events, and surface live KPIs and charts on role-specific dashboards.

---

## 3. System Scope & User Roles

| Role | Account Activation | Core Capabilities |
|---|---|---|
| **Student (`STUDENT`)** | Immediate (`ACTIVE` on signup) | Browse/search published events, register/cancel before deadline, view/download QR entry passes, view personal dashboard & activity feed, submit 1–5 star feedback for attended completed events. |
| **Organizer (`ORGANIZER`)** | `PENDING` until approved by `ADMIN` | Create/edit/delete own events, transition event status (`DRAFT`, `PUBLISHED`, `COMPLETED`, `CANCELLED`), search/filter participants, export participant lists to CSV, scan QR passes to mark `PRESENT`, view event turnout & feedback analytics. |
| **Administrator (`ADMIN`)** | Pre-seeded (self-registration blocked) | Approve, reject, suspend, or reactivate user accounts; create/update/delete event categories; oversee all events and registrations; monitor platform-wide KPIs, monthly trends, category distribution, and activity logs. |

---

## 4. Technology Stack

| Layer | Technology | Version / Configuration |
|---|---|---|
| **Language & Runtime** | Java | Java 21 (`21.0.12` verified locally) |
| **Backend Framework** | Spring Boot (`spring-boot-starter-parent`) | `3.4.3` |
| **Security & Auth** | Spring Security, JJWT (`jjwt-api/impl/jackson`), BCrypt | `jjwt` `0.12.6`, stateless JWT (`86,400,000 ms` / 24h expiry) |
| **ORM & Persistence** | Spring Data JPA / Hibernate ORM + HikariCP | Hibernate `6.6.8.Final`, `hibernate-community-dialects` |
| **Local Database** | SQLite JDBC (`org.xerial:sqlite-jdbc`) | `3.47.1.0` (WAL mode, `PRAGMA foreign_keys=ON`, pool size `1`) |
| **Production Database** | PostgreSQL (`org.postgresql:postgresql`) | Activated via `SPRING_PROFILES_ACTIVE=prod` |
| **QR Generation** | Google ZXing (`core`, `javase`) | `3.5.3` + HMAC-SHA256 token signing |
| **Email (Optional)** | Spring Boot Starter Mail (`JavaMailSender`) | SMTP TLS (disabled by default via `MAIL_ENABLED=false`) |
| **Frontend Framework** | AngularJS (`angular`, `angular-route`) | `1.8.3` (hashbang `#!/` SPA routing) |
| **UI & Visualizations** | Bootstrap 5, Bootstrap Icons, Chart.js | Bootstrap `5.3.3`, Icons `1.11.3`, Chart.js `4.4.3` |
| **Client QR Scanner** | `html5-qrcode` | `2.3.8` (webcam & uploaded PNG/JPG decoding) |
| **Build & Testing** | Apache Maven, JUnit 5, Spring Boot Test (`MockMvc`) | Maven `3.10.2`, Surefire `3.5.2` |

---

## 5. System Architecture & Codebase Structure

### 5.1 High-Level Architecture

```mermaid
flowchart LR
    Client["AngularJS 1.8 SPA<br/>(Bootstrap 5, Chart.js, html5-qrcode)"]
    Security["Spring Security Filter Chain<br/>(CORS + JwtAuthenticationFilter)"]
    Controllers["REST Controllers (/api/*)<br/>Auth, Events, Registrations, Attendance,<br/>Feedback, Categories, Dashboard, Admin, Health"]
    Services["Service Layer<br/>Business Rules, ZXing + HMAC QR,<br/>CSV Export, Optional SMTP Mail"]
    Repos["Spring Data JPA Repositories"]
    DB[("SQLite (local/test)<br/>or PostgreSQL (prod)")]

    Client -->|"HTTPS / JSON + Bearer JWT"| Security
    Security --> Controllers
    Controllers --> Services
    Services --> Repos
    Repos --> DB
```

### 5.2 Repository Module Breakdown

- **Backend Core (`backend/src/main/java/com/campusconnect/`) — 56 `.java` files:**
  - `CampusConnectApplication.java`: Spring Boot entry point.
  - `config/` (3 files): `SecurityConfig` (stateless JWT filter, CORS, role routes), `DataInitializer` (seeds 7 users, 7 categories, events, registrations, attendance, feedback, and activity logs when `SEED_ENABLED=true` and DB is empty), `DatabaseEnvironmentPostProcessor`.
  - `controller/` (9 files): `AuthController`, `EventController`, `CategoryController`, `RegistrationController`, `AttendanceController`, `FeedbackController`, `DashboardController`, `AdminController`, `HealthController`.
  - `dto/` (7 files): Bean-validated request/response payloads (`AuthDto`, `EventDto`, `CategoryDto`, `RegistrationDto`, `AttendanceDto`, `FeedbackDto`, `DashboardDto`).
  - `entity/` (12 files): 7 JPA entities (`User`, `EventCategory`, `Event`, `EventRegistration`, `Attendance`, `Feedback`, `ActivityLog`) and 5 enums (`Role`, `AccountStatus`, `EventStatus`, `RegistrationStatus`, `AttendanceStatus`).
  - `exception/` (2 files): `ApiException` and `GlobalExceptionHandler` for consistent JSON error responses.
  - `repository/` (7 files): Spring Data JPA interfaces for all 7 tables.
  - `security/` (4 files): `JwtTokenProvider`, `JwtAuthenticationFilter`, `CustomUserDetailsService`, `UserPrincipal`.
  - `service/` (11 files): `AuthService`, `EventService`, `CategoryService`, `RegistrationService`, `AttendanceService`, `FeedbackService`, `DashboardService`, `AdminService`, `QrCodeService`, `EmailService`, `ActivityLogService`.
- **Backend Tests (`backend/src/test/`) — 1 test suite:**
  - `CampusConnectIntegrationTest.java` + `application-test.properties`.
- **Frontend (`frontend/`) — `index.html`, `css/styles.css`, 16 HTML views in `views/`, 10 JS modules in `js/`:**
  - `js/app.js`: `$routeProvider` configuration, role route guards, and `AuthInterceptor` (attaches `Bearer` token and handles `401` redirects).
  - `js/services/api.service.js`: `ToastService`, `AuthService`, and `ApiService` REST client.
  - `js/controllers/` (8 files): `main.controller.js`, `auth.controller.js`, `events.controller.js`, `student.controller.js`, `organizer.controller.js`, `scanner.controller.js`, `feedback.controller.js`, `admin.controller.js`.
- **Documentation (`docs/`):**
  - Core docs: `API_DOCUMENTATION.md`, `DATABASE_SCHEMA.md`, `DEPLOYMENT_GUIDE.md`.
  - SEPM deliverables (`docs/sepm/`): SRS (`01_SRS_Document.md`), UML Diagrams (`02_UML_Diagrams.md`), Risk Information Sheet (`03_Risk_Information_Sheet.md`), Earned Value Analysis (`04_Earned_Value_Analysis_EVA.md`), COCOMO II Calculation (`05_COCOMO_II_Calculation.md`), and Test Cases (`06_Test_Cases.md`).

---

## 6. Database Design

CampusConnect persists 7 core relational tables (documented in `docs/DATABASE_SCHEMA.md`):

```text
users (1) ──────< (N) events (N) >────── (1) event_categories
  │                    │
  ├──< (N) event_registrations (N) >──┘
  │            │ (1:1)
  │            ▼
  ├──< (N) attendance
  ├──< (N) feedback
  └──< (N) activity_logs
```

| Table | Purpose & Key Integrity Constraints |
|---|---|
| `users` | Stores students, organizers, and admins (`email` `UNIQUE`, BCrypt `password_hash`, `role`, `status`). |
| `event_categories` | Event categories (`name` `UNIQUE`, Bootstrap icon class, badge color). |
| `events` | Event schedule, venue, capacity, `registration_deadline`, `status` (`DRAFT`, `PUBLISHED`, `COMPLETED`, `CANCELLED`), and FKs to `event_categories` and `users`. |
| `event_registrations` | Unique `registration_code` (`CC-E<eventId>-<8-char-UUID>`) and HMAC-signed `qr_token`; `UNIQUE(event_id, student_id)` prevents duplicate registration. |
| `attendance` | Gate check-in records (`PRESENT`, `marked_by`, `scanned_at`); `UNIQUE(registration_id)` and `UNIQUE(event_id, student_id)` prevent duplicate check-ins at the DB level. |
| `feedback` | Post-event ratings (`1`–`5`) and comments; `UNIQUE(event_id, student_id)` prevents duplicate submissions. |
| `activity_logs` | Audit trail for student activity timelines and administrator monitoring. |

---

## 7. Core Workflows & Security Highlights

1. **Stateless JWT & RBAC (`SecurityConfig`):**
   - `SessionCreationPolicy.STATELESS` with custom `401` and `403` JSON handlers.
   - Public endpoints cover `/api/health`, `/api/public/**`, `/api/auth/login`, `/api/auth/register`, and `GET` browsing of categories, published events, and event feedback (`DRAFT` events are filtered out for non-owners/non-admins).
   - Role restrictions protect `/api/admin/**`, `/api/dashboard/**`, and `/api/attendance/**`, plus service-layer ownership checks on organizer event mutations.
2. **Cryptographic QR Pass Pipeline (`QrCodeService`):**
   - Registration codes follow `CC-E<eventId>-<8_HEX_CHARS>`.
   - Signed tokens follow `CC1:<registrationCode>:<hmacSha256Hex>` and are verified in constant time using `MessageDigest.isEqual`.
   - QR PNGs are generated server-side via ZXing (`ErrorCorrectionLevel.M`, margin `2`) and served either inline as Base64 data URIs or as downloadable `image/png` files.
3. **Gate Check-In Outcomes (`/api/attendance/scan`):**
   - Organizers/admins can scan via webcam (`html5-qrcode`), upload a QR PNG, or paste the registration code/payload.
   - Backend responds with structured outcomes: `PRESENT`, `DUPLICATE_ENTRY`, or `INVALID_QR_CODE`.
4. **Feedback Eligibility Guard:**
   - Feedback submission requires the event to be `COMPLETED`, the student to have an `Attendance` record (`PRESENT`), and no prior feedback from that student for the event.

---

## 8. REST API Endpoints Overview

| Domain | Base Path | Key Endpoints |
|---|---|---|
| **Health & Public** | `/api/health`, `/api/public` | `GET /api/health` (plus `/health`, `/healthz`), `GET /api/public/stats` |
| **Authentication** | `/api/auth` | `POST /register`, `POST /login`, `GET /me` |
| **Categories** | `/api/categories` | `GET /`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| **Events** | `/api/events` | `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `PATCH /{id}/status`, `DELETE /{id}`, `GET /{id}/participants`, `GET /{id}/participants/export` (CSV) |
| **Registrations** | `/api/registrations` | `POST /`, `GET /my`, `GET /{id}`, `GET /{id}/qr` (PNG), `DELETE /{id}` |
| **Attendance** | `/api/attendance` | `POST /scan`, `GET /event/{eventId}` |
| **Feedback** | `/api/feedback` | `POST /`, `GET /event/{eventId}`, `GET /my`, `GET /organizer` |
| **Dashboards & Admin** | `/api/dashboard`, `/api/admin` | `GET /dashboard/{student\|organizer\|admin}`, `GET /admin/users`, `PATCH /admin/users/{id}/status`, `GET /admin/activity` |

---

## 9. Testing & Verification

### 9.1 Automated Integration Test Execution
Executed on November 30, 2026 via:
```bash
cd backend
export JAVA_HOME="/opt/homebrew/opt/openjdk@21"
mvn test
```

**Observed Results (`com.campusconnect.CampusConnectIntegrationTest` using `@SpringBootTest` + `MockMvc` + `test` SQLite profile):**
- **Tests Run:** `3`
- **Failures:** `0`
- **Errors:** `0`
- **Skipped:** `0`
- **Outcome:** `BUILD SUCCESS` (elapsed test time: `3.976 s`, total Maven time: `4.963 s`)

**Verified Scenarios:**
1. `publicEndpointsAndSeededDataWork`: Confirms `/api/health`, `/health`, `/healthz`, seeded categories (`>= 7`), and `DRAFT` event filtering on `/api/events`.
2. `roleBasedSecurityEnforced`: Verifies `403 Forbidden` when students call admin/attendance endpoints and enforces pending-organizer login blocks.
3. End-to-end event lifecycle test: Organizer event creation, ownership protection, student registration, duplicate registration rejection, ZXing QR PNG download, QR scanning outcomes (`INVALID_QR_CODE`, `PRESENT`, `DUPLICATE_ENTRY`), and `COMPLETED` + `PRESENT` feedback rules.

In addition, `docs/sepm/06_Test_Cases.md` documents the full manual/functional test matrix across all modules.

---

## 10. Deployment Architecture

CampusConnect supports three deployment topologies:
1. **Local Development:**
   - Backend runs on `http://localhost:8080` (`mvn spring-boot:run` with Java 21) using local SQLite (`backend/data/campusconnect.db`).
   - Frontend runs as static files on `http://localhost:3000` (`python3 -m http.server 3000`); `frontend/js/app.js` routes API calls to `http://localhost:8080/api` on localhost.
2. **Unified Docker Container (`Dockerfile`):**
   - Multi-stage build (`maven:3.9.9-eclipse-temurin-21` → `eclipse-temurin:21-jre-alpine`) copies `frontend/` into Spring Boot `src/main/resources/static` and serves both UI and API from port `8080`.
3. **Split Cloud Deployment (`render.yaml`, `railway.toml`, `frontend/vercel.json`, `docs/DEPLOYMENT_GUIDE.md`):**
   - **Database:** Managed PostgreSQL (e.g., Supabase via `SPRING_PROFILES_ACTIVE=prod`).
   - **Backend:** Docker service on Render/Railway with `JWT_SECRET`, `QR_HMAC_SECRET`, `CORS_ORIGINS`, and `SPRING_DATASOURCE_*`.
   - **Frontend:** Static hosting on Vercel (with `/api/:path*` rewrite in `frontend/vercel.json`) or Firebase Hosting (`window.__CC_API_BASE__` + `CORS_ORIGINS` configuration).

---

## 11. Conclusion & Future Scope

### 11.1 Conclusion
CampusConnect delivers a complete, production-structured solution for campus event administration, replacing manual spreadsheets and paper check-ins with JWT-authenticated role workflows, cryptographically signed QR tickets, duplicate-safe attendance tracking, and live analytics dashboards.

### 11.2 Recommended Future Enhancements
- **Rich Email & Calendar Invites:** Attach `.ics` calendar files and QR pass PDFs/PNGs when `MAIL_ENABLED=true`.
- **Waitlist & Auto-Promotion:** Automatically promote waitlisted students when a confirmed registrant cancels.
- **Certificate Generation:** Auto-issue verifiable PDF participation certificates for `PRESENT` attendees after an event moves to `COMPLETED`.
- **Multi-Session / Multi-Day Events:** Support per-session QR check-ins for multi-day hackathons and college fests.

# Software Requirements Specification (SRS)
## CampusConnect — College Event Management System

**Version:** 1.0  
**Standard:** IEEE Std 830-1998  
**Project Type:** SEPM Mini Project  
**Date:** November 30, 2026  

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) defines the functional, non-functional, interface, security, and database requirements for **CampusConnect**, a full-stack college event management and QR-based attendance tracking platform. It serves as the primary reference for developers, testers, faculty evaluators, and college stakeholders.

### 1.2 Scope
CampusConnect digitizes the entire lifecycle of college events—including event creation, discovery, seat-capped student registration, cryptographic QR ticket generation, gate-side QR attendance verification, post-event feedback collection, and role-based analytics dashboards.

The system supports three distinct user roles:
1. **Student:** Discovers events, registers/cancels, receives unique QR entry passes, views personal attendance history, and submits feedback for completed attended events.
2. **Organizer:** Creates/edits/publishes events, manages participant lists (search/filter/CSV export), scans QR passes to mark attendance, and monitors event analytics & feedback.
3. **Administrator:** Approves/rejects organizer accounts, manages users and event categories, oversees all events, and monitors platform-wide analytics and activity logs.

### 1.3 Definitions, Acronyms, and Abbreviations
- **API:** Application Programming Interface
- **BCrypt:** Adaptive password hashing function
- **CORS:** Cross-Origin Resource Sharing
- **DTO:** Data Transfer Object
- **HMAC-SHA256:** Hash-based Message Authentication Code using SHA-256
- **JPA:** Jakarta Persistence API
- **JWT:** JSON Web Token (stateless authentication)
- **QR Code:** Quick Response 2D Matrix Barcode
- **RBAC:** Role-Based Access Control
- **SPA:** Single-Page Application

### 1.4 References
- IEEE Std 830-1998, *IEEE Recommended Practice for Software Requirements Specifications*
- Spring Boot 3.4.3 & Spring Security 6 Documentation
- AngularJS 1.8.3 & Bootstrap 5.3 Documentation
- SQLite 3.47 Documentation

---

## 2. Overall Description

### 2.1 Product Perspective
CampusConnect follows a decoupled client-server REST architecture:
- **Frontend Tier:** AngularJS 1.8 SPA styled with Bootstrap 5, Chart.js for analytics visualizations, and `html5-qrcode` for webcam/image QR scanning.
- **Backend Tier:** Java 21 Spring Boot REST API secured by Spring Security + JWT, with ZXing for server-side QR PNG generation.
- **Persistence Tier:** Relational SQLite 3 database managed through Spring Data JPA / Hibernate (`SQLiteDialect`).

### 2.2 User Characteristics
- **Students:** College students familiar with standard web forms and mobile/desktop QR passes.
- **Organizers:** Student club leads or faculty coordinators requiring quick participant exports and fast gate check-in.
- **Administrators:** Dean of Student Affairs / IT staff overseeing organizer approvals and campus-wide participation metrics.

### 2.3 Operating Environment
- **Server OS:** macOS / Linux / Windows with Java 21+ Runtime
- **Client Browsers:** Modern Chrome, Safari, Edge, or Firefox with HTML5/JavaScript enabled
- **Database:** Embedded SQLite (`campusconnect.db`) with WAL mode and foreign key enforcement enabled

### 2.4 Design and Implementation Constraints
- Passwords must never be stored in plain text (BCrypt hashing mandatory).
- Attendance validation must occur exclusively on the backend; frontend validation alone is insufficient.
- Duplicate registrations, duplicate attendance entries, and duplicate feedback submissions must be prevented both in service logic and via database unique constraints.

---

## 3. Specific Requirements

### 3.1 Functional Requirements

#### A. Authentication & User Management
- **FR-01:** The system shall allow students and organizers to register via `/api/auth/register` with email uniqueness validation and BCrypt password hashing.
- **FR-02:** Newly registered `STUDENT` accounts shall become `ACTIVE` immediately; `ORGANIZER` accounts shall enter `PENDING` status until approved by an `ADMIN`. Self-registration as `ADMIN` shall be blocked.
- **FR-03:** Users shall authenticate via `/api/auth/login` and receive a signed JWT containing user ID, email, and role. Blocked statuses (`PENDING`, `REJECTED`, `SUSPENDED`) shall return HTTP `403`.
- **FR-04:** Administrators shall be able to search, filter, approve, reject, suspend, and reactivate user accounts.

#### B. Event & Category Management
- **FR-05:** Administrators shall create, update, and delete event categories (Technical, Cultural, Sports, Workshops, Seminars, Competitions, Fest, etc.), preventing deletion of categories referenced by existing events.
- **FR-06:** Organizers and Administrators shall create, edit, update status (`DRAFT`, `PUBLISHED`, `COMPLETED`, `CANCELLED`), and delete events with title, description, banner URL, category, date, start/end time, venue, max capacity, and registration deadline.
- **FR-07:** Organizers shall only modify, delete, or manage participants for events they own; Administrators may manage any event.
- **FR-08:** `DRAFT` events shall be hidden from public and student listings and visible only to their owning Organizer and Administrators.
- **FR-09:** The system shall reject capacity updates lower than the current number of confirmed registrations.

#### C. Registration & QR Ticket Generation
- **FR-10:** Authenticated students shall browse, search, and filter events by category and status.
- **FR-11:** Students shall register for `PUBLISHED` events prior to the registration deadline while available seats remain (`confirmed < maxCapacity`).
- **FR-12:** Duplicate active registrations for the same `(event_id, student_id)` pair shall be rejected with HTTP `409 Conflict`.
- **FR-13:** Upon registration, the backend shall generate a unique `registrationCode` and an HMAC-SHA256 signed `qrToken` (`CC1:<code >:<hmac>`), and render a downloadable PNG QR pass via ZXing.
- **FR-14:** Students shall be able to cancel a confirmed registration only if attendance has not yet been marked `PRESENT`.

#### D. QR-Based Attendance Verification
- **FR-15:** Organizers and Administrators shall scan QR tickets via live camera, uploaded ticket image, or manual code entry using `/api/attendance/scan`.
- **FR-16:** The backend shall verify the HMAC signature, registration status (`CONFIRMED`), event status (not `CANCELLED`), optional target event match, and organizer ownership.
- **FR-17:** On valid first scan, attendance shall be persisted as `PRESENT` and return student details (`PRESENT`).
- **FR-18:** Subsequent scans of the same ticket shall be rejected as `DUPLICATE_ENTRY` with the original check-in timestamp.
- **FR-19:** Tampered, unknown, cancelled, or mismatched-event codes shall return `INVALID_QR_CODE`.
- **FR-20:** Organizers shall view, search, filter (`ALL`, `PRESENT`, `ABSENT`), and export participant lists as CSV.

#### E. Feedback & Ratings
- **FR-21:** Only students marked `PRESENT` for an event whose status is `COMPLETED` shall submit a 1–5 star rating and comment.
- **FR-22:** Duplicate feedback for the same `(event_id, student_id)` shall be blocked with HTTP `409 Conflict`.
- **FR-23:** The system shall compute and display average ratings and 1–5 star rating distributions per event.

#### F. Dashboards & Analytics
- **FR-24:** Student Dashboard shall show total registered, upcoming, attended, pending feedback counts, upcoming QR passes, and recent activity.
- **FR-25:** Organizer Dashboard and Admin Dashboard shall provide KPIs, Chart.js visualizations (event registrations vs attendance, monthly registration trends, category distribution), popular events, and recent platform activity.

---

### 3.2 External Interface Requirements
- **User Interface:** Responsive HTML5 + Bootstrap 5 web application supporting desktop sidebar navigation and mobile drawer navigation.
- **REST API Interface:** JSON over HTTP (`http://localhost:8080/api/*`) with `Authorization: Bearer <token>` header; binary PNG (`image/png`) for QR download and CSV (`text/csv`) for participant export.
- **Optional SMTP Interface:** Configurable email confirmation via `JavaMailSender` (`campusconnect.mail.enabled`).

---

### 3.3 Non-Functional Requirements
- **NFR-01 (Security):** BCrypt password hashing; HMAC-SHA256 JWT (24-hour expiry); HMAC-SHA256 QR token signatures; strict RBAC on endpoints and service methods.
- **NFR-02 (Data Integrity):** SQLite foreign keys enabled (`PRAGMA foreign_keys=ON`) and composite unique constraints on registrations, attendance, and feedback.
- **NFR-03 (Performance):** API responses under 200ms on standard local hardware; SQLite WAL mode with `busy_timeout=5000`.
- **NFR-04 (Usability):** Toast notifications, loading spinners, empty states, form validation messages, and 1-click demo login helpers.
- **NFR-05 (Portability):** Runs cross-platform on macOS/Linux/Windows using Java 21 + Maven + static HTTP server.

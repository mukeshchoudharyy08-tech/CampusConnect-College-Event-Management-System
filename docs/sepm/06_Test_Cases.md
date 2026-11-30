# Software Test Cases Specification
## CampusConnect — College Event Management System

**Testing Levels:** Automated Integration Testing (`SpringBootTest` + `MockMvc`) & End-to-End UI Functional Testing  
**Test Environment:** Java 21, Spring Boot 3.4.3, SQLite 3.47.1, AngularJS 1.8.3, Chrome Browser  

---

## 1. Automated Integration Test Summary
Executed via `mvn test` in [CampusConnectIntegrationTest.java](file:///Users/mukeshchoudhary/Desktop/untitled%20folder%202/backend/src/test/java/com/campusconnect/CampusConnectIntegrationTest.java):
- **Tests Run:** `3` | **Failures:** `0` | **Errors:** `0` | **Skipped:** `0` | **Status:** `BUILD SUCCESS`

---

## 2. Detailed Test Case Suite

### A. Authentication & Authorization

| Test ID | Module | Test Scenario | Preconditions | Test Data / Input | Expected Result | Status |
|---|---|---|---|---|---|---|
| **TC-01** | Auth | Student Registration (Valid) | Email not registered | `fullName="Riya Sen"`, `email="riya@campusconnect.edu"`, `role="STUDENT"`, `password="Pass@123"` | HTTP `201`, BCrypt password stored, JWT returned, status `ACTIVE` | **PASS** |
| **TC-02** | Auth | Duplicate Email Registration | `student@campusconnect.edu` exists | `email="student@campusconnect.edu"` | HTTP `409 Conflict` (`An account with this email already exists`) | **PASS** |
| **TC-03** | Auth | Organizer Registration Pending Approval | New organizer email | `role="ORGANIZER"`, `organizationName="AI Club"` | HTTP `201`, `token=null`, user saved with `status=PENDING` | **PASS** |
| **TC-04** | Auth | Pending Organizer Login Blocked | `pending.org@campusconnect.edu` is `PENDING` | `email="pending.org@campusconnect.edu"`, `password="Organizer@123"` | HTTP `403 Forbidden` (`pending administrator approval`) | **PASS** |
| **TC-05** | Auth | Self-Registration as ADMIN Blocked | Public `/api/auth/register` | `role="ADMIN"` | HTTP `403 Forbidden` (`Admin accounts cannot be self-registered`) | **PASS** |
| **TC-06** | RBAC | Student Accessing Admin Dashboard | Logged in as Student | `GET /api/dashboard/admin` with Student JWT | HTTP `403 Forbidden` | **PASS** |
| **TC-07** | RBAC | Student Calling QR Scan Endpoint | Logged in as Student | `POST /api/attendance/scan` with Student JWT | HTTP `403 Forbidden` | **PASS** |

### B. Event Management & Ownership

| Test ID | Module | Test Scenario | Preconditions | Test Data / Input | Expected Result | Status |
|---|---|---|---|---|---|---|
| **TC-08** | Events | Organizer Creates Published Event | Logged in as Organizer | Title, valid Category ID, future Date, `startTime < endTime`, `maxCapacity=2` | HTTP `201 Created`, event visible in public `/api/events` | **PASS** |
| **TC-09** | Events | Draft Event Hidden from Public | Event saved with `status="DRAFT"` | `GET /api/events` (anonymous or Student) | `DRAFT` event excluded from response; visible only to owner & Admin | **PASS** |
| **TC-10** | Events | Cross-Organizer Delete Blocked | Event owned by Organizer 1 | Organizer 2 calls `DELETE /api/events/{id}` | HTTP `403 Forbidden` (`not authorized to manage this event`) | **PASS** |
| **TC-11** | Events | Invalid Event Time Range | `endTime` before `startTime` | `startTime="15:00"`, `endTime="13:00"` | HTTP `400 Bad Request` (`End time must be after start time`) | **PASS** |
| **TC-12** | Events | Capacity Lowered Below Existing Registrations | Event has 2 confirmed registrations | `PUT /api/events/{id}` with `maxCapacity=1` | HTTP `400 Bad Request` | **PASS** |

### C. Student Registration & QR Ticket Generation

| Test ID | Module | Test Scenario | Preconditions | Test Data / Input | Expected Result | Status |
|---|---|---|---|---|---|---|
| **TC-13** | Reg | Student Registers for Published Event | Event `PUBLISHED`, seats > 0, before deadline | `POST /api/registrations {eventId}` | HTTP `201`, unique `registrationCode`, signed `qrToken`, Base64 PNG | **PASS** |
| **TC-14** | Reg | Duplicate Event Registration Blocked | Student already `CONFIRMED` | Repeat `POST /api/registrations {eventId}` | HTTP `409 Conflict` (`already registered for this event`) | **PASS** |
| **TC-15** | Reg | Download QR Ticket PNG | Valid registration ID | `GET /api/registrations/{id}/qr` | HTTP `200`, `Content-Type: image/png`, valid QR image bytes | **PASS** |
| **TC-16** | Reg | Registration Rejected When Event Full | `confirmedCount == maxCapacity` | New student registers | HTTP `400 Bad Request` (`Event has reached maximum capacity`) | **PASS** |
| **TC-17** | Reg | Cancel Registration Before Attendance | Registration `CONFIRMED`, not scanned | `DELETE /api/registrations/{id}` | HTTP `200`, status set to `CANCELLED`, seat freed | **PASS** |

### D. QR Attendance System (Core Feature)

| Test ID | Module | Test Scenario | Preconditions | Test Data / Input | Expected Result | Status |
|---|---|---|---|---|---|---|
| **TC-18** | QR Scan | Valid First Scan Marks PRESENT | Valid signed `qrToken`, authorized Organizer | `POST /api/attendance/scan {qrPayload, expectedEventId}` | `result="PRESENT"`, student details returned, DB row created | **PASS** |
| **TC-19** | QR Scan | Duplicate QR Scan Rejected | Attendance already `PRESENT` | Re-scan same `qrPayload` | `result="DUPLICATE_ENTRY"`, message includes original scan timestamp | **PASS** |
| **TC-20** | QR Scan | Tampered / Forged QR Payload | Modified signature in payload | `qrPayload="CC1:CC-FAKE:BADSIG"` | `result="INVALID_QR_CODE"`, no DB attendance created | **PASS** |
| **TC-21** | QR Scan | Ticket Belonging to Different Event | Valid QR for Event A, scanning for Event B | `expectedEventId = Event B` | `result="INVALID_QR_CODE"` (`Ticket is for Event A...`) | **PASS** |

### E. Feedback, Participants & Admin Management

| Test ID | Module | Test Scenario | Preconditions | Test Data / Input | Expected Result | Status |
|---|---|---|---|---|---|---|
| **TC-22** | Feedback | Feedback Blocked Before Completion | Student `PRESENT`, event `PUBLISHED` | `POST /api/feedback {eventId, rating: 5}` | HTTP `400 Bad Request` (`only after an event is marked COMPLETED`) | **PASS** |
| **TC-23** | Feedback | Feedback Allowed for PRESENT + COMPLETED & Duplicate Blocked | Event `COMPLETED`, student `PRESENT` | Submit rating `5`, then re-submit rating `4` | 1st call HTTP `201`; 2nd call HTTP `409 Conflict` | **PASS** |
| **TC-24** | Export / Admin | CSV Export & Admin Organizer Approval | Organizer owns event; Admin logged in | `GET /api/events/{id}/participants/export`; `PATCH /api/admin/users/{id}/status {"status":"ACTIVE"}` | `text/csv` attachment downloaded; pending organizer approved & able to login | **PASS** |


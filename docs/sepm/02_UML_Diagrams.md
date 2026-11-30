# UML Diagrams — CampusConnect
## College Event Management System

This document provides the complete UML specification for **CampusConnect**, including Use Case, Class, Sequence, Activity, and Component/Deployment diagrams.

---

## 1. Use Case Diagram

```mermaid
flowchart LR
    Student(["Student"])
    Organizer(["Organizer"])
    Admin(["Administrator"])

    subgraph CampusConnect System
        UC1(["Register & Login"])
        UC2(["Browse & Search Events"])
        UC3(["Register / Cancel Event"])
        UC4(["View & Download QR Ticket"])
        UC5(["Submit Event Feedback"])
        UC6(["Create / Edit / Complete Event"])
        UC7(["Manage & Export Participants"])
        UC8(["Scan QR & Mark Attendance"])
        UC9(["View Event & Feedback Analytics"])
        UC10(["Approve / Reject Organizers"])
        UC11(["Manage Event Categories"])
        UC12(["View Platform Analytics & Logs"])
    end

    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4
    Student --> UC5

    Organizer --> UC1
    Organizer --> UC2
    Organizer --> UC6
    Organizer --> UC7
    Organizer --> UC8
    Organizer --> UC9

    Admin --> UC1
    Admin --> UC6
    Admin --> UC7
    Admin --> UC8
    Admin --> UC10
    Admin --> UC11
    Admin --> UC12
```

---

## 2. Class Diagram (Domain & Persistence Model)

```mermaid
classDiagram
    class User {
        +Long id
        +String fullName
        +String email
        +String passwordHash
        +Role role
        +AccountStatus status
        +String studentId
        +String department
        +String phone
        +String organizationName
        +LocalDateTime createdAt
    }

    class EventCategory {
        +Long id
        +String name
        +String description
        +String icon
        +String color
        +LocalDateTime createdAt
    }

    class Event {
        +Long id
        +String title
        +String description
        +String bannerUrl
        +LocalDate eventDate
        +LocalTime startTime
        +LocalTime endTime
        +String venue
        +Integer maxCapacity
        +LocalDateTime registrationDeadline
        +EventStatus status
        +LocalDateTime createdAt
    }

    class EventRegistration {
        +Long id
        +String registrationCode
        +String qrToken
        +RegistrationStatus status
        +LocalDateTime registeredAt
        +LocalDateTime cancelledAt
    }

    class Attendance {
        +Long id
        +AttendanceStatus status
        +LocalDateTime scannedAt
    }

    class Feedback {
        +Long id
        +Integer rating
        +String comment
        +LocalDateTime createdAt
    }

    class ActivityLog {
        +Long id
        +String action
        +String entityType
        +Long entityId
        +String details
        +LocalDateTime createdAt
    }

    User "1" --> "0..*" Event : organizes
    EventCategory "1" --> "0..*" Event : categorizes
    User "1" --> "0..*" EventRegistration : registers
    Event "1" --> "0..*" EventRegistration : receives
    EventRegistration "1" --> "0..1" Attendance : verifies
    User "1" --> "0..*" Attendance : markedBy
    Event "1" --> "0..*" Feedback : receives
    User "1" --> "0..*" Feedback : submits
    User "1" --> "0..*" ActivityLog : generates
```

---

## 3. Sequence Diagram — Student Registration & QR Ticket Generation

```mermaid
sequenceDiagram
    actor S as Student
    participant UI as AngularJS SPA
    participant API as RegistrationController
    participant SVC as RegistrationService
    participant QR as QrCodeService (ZXing + HMAC)
    participant DB as SQLite Database

    S->>UI: Click "Register & Get QR Pass"
    UI->>API: POST /api/registrations {eventId} + Bearer JWT
    API->>SVC: registerForEvent(eventId, principal)
    SVC->>DB: Load Event & Student
    SVC->>SVC: Validate PUBLISHED, deadline, capacity & no duplicate
    SVC->>QR: generateRegistrationCode(eventId)
    SVC->>QR: generateSignedQrToken(code) [CC1:code:HMAC]
    SVC->>DB: INSERT INTO event_registrations
    SVC->>QR: generateQrBase64DataUri(qrToken)
    QR-->>SVC: Base64 PNG QR image
    SVC-->>API: RegistrationResponse (code, qrToken, qrImageBase64)
    API-->>UI: 201 Created + Ticket Payload
    UI-->>S: Redirect to Digital QR Ticket Pass
```

---

## 4. Sequence Diagram — QR Attendance Verification (Anti-Duplicate)

```mermaid
sequenceDiagram
    actor O as Organizer / Admin
    participant UI as QR Scanner View (html5-qrcode)
    participant API as AttendanceController
    participant SVC as AttendanceService
    participant QR as QrCodeService
    participant DB as SQLite Database

    O->>UI: Scan Camera / Upload PNG / Enter Code
    UI->>API: POST /api/attendance/scan {qrPayload, expectedEventId}
    API->>SVC: scanQrAndMarkAttendance(request, principal)
    SVC->>QR: isValidSignedTokenFormat(qrPayload)
    alt Invalid HMAC or Unknown / Cancelled Ticket
        SVC-->>API: ScanQrResponse (result="INVALID_QR_CODE")
        API-->>UI: 200 OK (Red Alert: INVALID QR CODE)
    else Unauthorized Organizer for Event
        SVC-->>API: Throw ApiException (403 Forbidden)
        API-->>UI: 403 Access Denied
    else Ticket Already Checked In
        SVC->>DB: findByRegistrationId(regId) -> Exists
        SVC-->>API: ScanQrResponse (result="DUPLICATE_ENTRY", scannedAt)
        API-->>UI: 200 OK (Amber Alert: DUPLICATE ENTRY)
    else Valid First Scan
        SVC->>DB: INSERT INTO attendance (status="PRESENT")
        SVC->>DB: INSERT INTO activity_logs
        SVC-->>API: ScanQrResponse (result="PRESENT", student details)
        API-->>UI: 200 OK (Green Alert: Marked PRESENT)
    end
```

---

## 5. Activity Diagram — Complete Event Lifecycle

```mermaid
flowchart TD
    A([Start]) --> B[Organizer Creates Event]
    B --> C{Publish Now?}
    C -- No --> D[Status = DRAFT]
    D --> C
    C -- Yes --> E[Status = PUBLISHED]
    E --> F[Students Discover & Register]
    F --> G{Seats & Deadline Valid?}
    G -- No --> H[Registration Rejected]
    G -- Yes --> I[Generate Signed QR Ticket]
    I --> J[Event Day: Organizer Scans QR]
    J --> K{Valid & Not Scanned?}
    K -- No --> L[Show INVALID or DUPLICATE]
    K -- Yes --> M[Mark Attendance = PRESENT]
    M --> N[Organizer Marks Event COMPLETED]
    N --> O[PRESENT Students Submit 1-5 Star Feedback]
    O --> P[Analytics Updated on Dashboards]
    P --> Q([End])
```

---

## 6. Component & Deployment Diagram

```mermaid
flowchart TB
    subgraph Client Browser ["Client Tier (Browser)"]
        ANG["AngularJS 1.8 SPA\n(Bootstrap 5, Chart.js, html5-qrcode)"]
    end

    subgraph App Server ["Application Server (Spring Boot :8080)"]
        SEC["Spring Security + JWT Filter"]
        CTRL["REST Controllers\n(Auth, Event, Registration, Attendance, Feedback, Dashboard, Admin)"]
        SERV["Business Services + ZXing QR + Email"]
        JPA["Spring Data JPA / Hibernate 6"]
    end

    subgraph Data Tier ["Database Tier"]
        SQLITE[("SQLite 3\ncampusconnect.db\nWAL + Foreign Keys")]
    end

    ANG -- "HTTPS/HTTP REST + JSON + Bearer JWT" --> SEC
    SEC --> CTRL
    CTRL --> SERV
    SERV --> JPA
    JPA -- "JDBC (sqlite-jdbc)" --> SQLITE
```


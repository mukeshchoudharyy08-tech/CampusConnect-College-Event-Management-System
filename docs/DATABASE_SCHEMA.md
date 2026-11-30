# CampusConnect — Database Schema Documentation (SQLite)

Database Engine: **SQLite 3** (`backend/data/campusconnect.db`) with `PRAGMA foreign_keys=ON` and WAL journal mode.

## Entity-Relationship Overview

```text
users (1) ──────< (N) events (N) >────── (1) event_categories
  │                    │
  │                    │
  ├──< (N) event_registrations (N) >──┘
  │            │ (1:1)
  │            ▼
  ├──< (N) attendance
  ├──< (N) feedback
  └──< (N) activity_logs
```

---

## Tables

### 1. `users`
Stores students, organizers, and administrators.
- `id` (`INTEGER`, PK, Auto-increment)
- `full_name` (`VARCHAR(120)`, NOT NULL)
- `email` (`VARCHAR(160)`, NOT NULL, **UNIQUE**)
- `password_hash` (`VARCHAR(255)`, NOT NULL — BCrypt hash)
- `role` (`VARCHAR(20)`, NOT NULL — `STUDENT`, `ORGANIZER`, `ADMIN`)
- `status` (`VARCHAR(20)`, NOT NULL — `ACTIVE`, `PENDING`, `REJECTED`, `SUSPENDED`)
- `student_id` (`VARCHAR(40)`, nullable)
- `department` (`VARCHAR(100)`, nullable)
- `phone` (`VARCHAR(25)`, nullable)
- `organization_name` (`VARCHAR(120)`, nullable)
- `created_at` (`TIMESTAMP`, NOT NULL)
- `updated_at` (`TIMESTAMP`, NOT NULL)

### 2. `event_categories`
Stores campus event categories.
- `id` (`INTEGER`, PK)
- `name` (`VARCHAR(80)`, NOT NULL, **UNIQUE**)
- `description` (`VARCHAR(255)`)
- `icon` (`VARCHAR(50)`)
- `color` (`VARCHAR(30)`)
- `created_at` (`TIMESTAMP`, NOT NULL)

### 3. `events`
Stores event lifecycle metadata.
- `id` (`INTEGER`, PK)
- `title` (`VARCHAR(180)`, NOT NULL)
- `description` (`TEXT`, NOT NULL)
- `banner_url` (`VARCHAR(500)`)
- `category_id` (`INTEGER`, FK -> `event_categories.id`, NOT NULL)
- `organizer_id` (`INTEGER`, FK -> `users.id`, NOT NULL)
- `event_date` (`DATE`, NOT NULL)
- `start_time` (`TIME`, NOT NULL)
- `end_time` (`TIME`, NOT NULL)
- `venue` (`VARCHAR(200)`, NOT NULL)
- `max_capacity` (`INTEGER`, NOT NULL)
- `registration_deadline` (`TIMESTAMP`, NOT NULL)
- `status` (`VARCHAR(20)`, NOT NULL — `DRAFT`, `PUBLISHED`, `COMPLETED`, `CANCELLED`)
- `created_at` (`TIMESTAMP`, NOT NULL)
- `updated_at` (`TIMESTAMP`, NOT NULL)

### 4. `event_registrations`
Links students to events and stores unique QR pass identifiers.
- `id` (`INTEGER`, PK)
- `registration_code` (`VARCHAR(64)`, NOT NULL, **UNIQUE**)
- `qr_token` (`VARCHAR(255)`, NOT NULL, **UNIQUE** — HMAC-SHA256 signed token `CC1:<code >:<hmac>`)
- `event_id` (`INTEGER`, FK -> `events.id`, NOT NULL)
- `student_id` (`INTEGER`, FK -> `users.id`, NOT NULL)
- `status` (`VARCHAR(20)`, NOT NULL — `CONFIRMED`, `CANCELLED`)
- `registered_at` (`TIMESTAMP`, NOT NULL)
- `cancelled_at` (`TIMESTAMP`, nullable)
- **Constraint:** `UNIQUE(event_id, student_id)` prevents duplicate registrations.

### 5. `attendance`
Tracks verified QR entrance check-ins.
- `id` (`INTEGER`, PK)
- `registration_id` (`INTEGER`, FK -> `event_registrations.id`, NOT NULL, **UNIQUE**)
- `event_id` (`INTEGER`, FK -> `events.id`, NOT NULL)
- `student_id` (`INTEGER`, FK -> `users.id`, NOT NULL)
- `marked_by` (`INTEGER`, FK -> `users.id`, NOT NULL)
- `status` (`VARCHAR(20)`, NOT NULL — `PRESENT`)
- `scanned_at` (`TIMESTAMP`, NOT NULL)
- **Constraints:** `UNIQUE(registration_id)` and `UNIQUE(event_id, student_id)` guarantee zero duplicate attendance entries.

### 6. `feedback`
Stores ratings and comments from verified attendees.
- `id` (`INTEGER`, PK)
- `event_id` (`INTEGER`, FK -> `events.id`, NOT NULL)
- `student_id` (`INTEGER`, FK -> `users.id`, NOT NULL)
- `rating` (`INTEGER`, NOT NULL — `1` to `5`)
- `comment` (`TEXT`)
- `created_at` (`TIMESTAMP`, NOT NULL)
- **Constraint:** `UNIQUE(event_id, student_id)` prevents duplicate feedback submissions.

### 7. `activity_logs`
Audit stream for student activity feeds and admin platform monitoring.
- `id` (`INTEGER`, PK)
- `user_id` (`INTEGER`, FK -> `users.id`)
- `action` (`VARCHAR(80)`, NOT NULL)
- `entity_type` (`VARCHAR(50)`)
- `entity_id` (`INTEGER`)
- `details` (`VARCHAR(500)`)
- `created_at` (`TIMESTAMP`, NOT NULL)

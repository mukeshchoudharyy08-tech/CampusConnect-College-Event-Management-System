# CampusConnect — REST API Documentation

Base URL: `http://localhost:8080/api`

Protected endpoints require header:
```http
Authorization: Bearer <jwt_token>
```

---

## 1. Health & Public Stats
- `GET /api/health` — Service health check.
- `GET /api/public/stats` — Returns `{ totalEvents, totalStudents, totalRegistrations, totalAttendance, totalCategories }`.

## 2. Authentication (`/api/auth`)
- `POST /api/auth/register` — Public registration (`STUDENT` activates immediately; `ORGANIZER` enters `PENDING` approval; `ADMIN` rejected).
- `POST /api/auth/login` — Authenticates email + BCrypt password, validates account `ACTIVE` status, returns JWT token & user profile.
- `GET /api/auth/me` *(Authenticated)* — Returns current user profile.

## 3. Categories (`/api/categories`)
- `GET /api/categories` — List all categories with event counts.
- `POST /api/categories` *(ADMIN)* — Create category.
- `PUT /api/categories/{id}` *(ADMIN)* — Update category.
- `DELETE /api/categories/{id}` *(ADMIN)* — Delete unused category.

## 4. Events (`/api/events`)
- `GET /api/events` — Query params: `search`, `categoryId`, `status`, `upcomingOnly`, `organizerId`. (`DRAFT` events are filtered unless caller is owner or `ADMIN`.)
- `GET /api/events/{id}` — Event details including live seats, attendance count, and current user status.
- `POST /api/events` *(ORGANIZER, ADMIN)* — Create event.
- `PUT /api/events/{id}` *(Owner ORGANIZER or ADMIN)* — Update event with capacity guard.
- `PATCH /api/events/{id}/status` *(Owner ORGANIZER or ADMIN)* — Body: `{ "status": "PUBLISHED" | "COMPLETED" | "CANCELLED" | "DRAFT" }`.
- `DELETE /api/events/{id}` *(Owner ORGANIZER or ADMIN)* — Delete event and cascade child records.
- `GET /api/events/{id}/participants` *(Owner ORGANIZER or ADMIN)* — Query params: `search`, `attendance` (`PRESENT` | `ABSENT`).
- `GET /api/events/{id}/participants/export` *(Owner ORGANIZER or ADMIN)* — Downloads CSV file.

## 5. Registrations & QR Tickets (`/api/registrations`)
- `POST /api/registrations` *(STUDENT)* — Body: `{ "eventId": 1 }`. Enforces `PUBLISHED` status, deadline, capacity, and duplicate protection. Returns registration + Base64 QR PNG.
- `GET /api/registrations/my` *(STUDENT)* — Lists student's registrations & tickets.
- `GET /api/registrations/{id}` *(Ticket owner, Event organizer, or ADMIN)* — Ticket details + Base64 QR image.
- `GET /api/registrations/{id}/qr` *(Ticket owner, Event organizer, or ADMIN)* — Downloads `image/png` QR ticket.
- `DELETE /api/registrations/{id}` *(Ticket owner or ADMIN)* — Cancels registration if attendance is not yet marked.

## 6. QR Attendance (`/api/attendance`)
- `POST /api/attendance/scan` *(ORGANIZER, ADMIN)* — Body: `{ "qrPayload": "...", "expectedEventId": 1 }`.
  - Validates HMAC signature / registration code, event authorization, and duplicate check-in.
  - Returns `result`: `"PRESENT"`, `"DUPLICATE_ENTRY"`, or `"INVALID_QR_CODE"`.
- `GET /api/attendance/event/{eventId}` *(Owner ORGANIZER or ADMIN)* — Lists checked-in attendees.

## 7. Feedback (`/api/feedback`)
- `POST /api/feedback` *(STUDENT)* — Body: `{ "eventId": 5, "rating": 5, "comment": "..." }`. Requires event `COMPLETED`, student marked `PRESENT`, and no prior submission.
- `GET /api/feedback/event/{eventId}` — Returns average rating, 1–5 star distribution, and review list.
- `GET /api/feedback/my` *(STUDENT)* — Student's submitted feedback.
- `GET /api/feedback/organizer` *(ORGANIZER, ADMIN)* — Feedback across organizer's events.

## 8. Dashboards & Admin (`/api/dashboard`, `/api/admin`)
- `GET /api/dashboard/student` *(STUDENT)* — Registration KPIs, upcoming QR passes, pending feedback, recent activity.
- `GET /api/dashboard/organizer` *(ORGANIZER, ADMIN)* — Event counts, turnout %, recent registrations, event-wise analytics.
- `GET /api/dashboard/admin` *(ADMIN)* — Platform KPIs, popular events, monthly registrations series, category distribution series, activity logs.
- `GET /api/admin/users` *(ADMIN)* — Query params: `role`, `status`, `search`.
- `PATCH /api/admin/users/{id}/status` *(ADMIN)* — Body: `{ "status": "ACTIVE" | "REJECTED" | "SUSPENDED" }`.
- `GET /api/admin/activity` *(ADMIN)* — Recent platform activity logs.

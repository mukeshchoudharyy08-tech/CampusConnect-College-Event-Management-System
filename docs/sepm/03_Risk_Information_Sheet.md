# Risk Information Sheet (RMMM Plan)
## CampusConnect — College Event Management System

**Document Standard:** SEPM Risk Mitigation, Monitoring, and Management (RMMM)  
**Project Name:** CampusConnect  
**Prepared By:** Project Engineering Team  
**Date:** November 30, 2026  

---

## 1. Risk Register Summary

| Risk ID | Risk Description | Category | Probability | Impact (1–5) | Risk Score (P × I) | Priority | Status |
|---|---|---|---|---|---|---|---|
| **R-01** | Duplicate QR check-ins or forged QR tickets at event entrance | Security | 30% (0.30) | 5 | **1.50** | High | Mitigated |
| **R-02** | SQLite database locking (`SQLITE_BUSY`) during concurrent registrations/scans | Technical | 35% (0.35) | 4 | **1.40** | High | Mitigated |
| **R-03** | Unauthorized role access (students calling organizer/admin endpoints) | Security | 25% (0.25) | 5 | **1.25** | High | Mitigated |
| **R-04** | Event overbooking beyond venue maximum capacity under concurrent requests | Functional | 20% (0.20) | 4 | **0.80** | Medium | Mitigated |
| **R-05** | Webcam permission blocked or poor lighting preventing live QR camera scan | Operational | 40% (0.40) | 3 | **1.20** | High | Mitigated |
| **R-06** | AngularJS HTML5 date/time input binding error (`ngModel:datefmt`) | Technical | 30% (0.30) | 3 | **0.90** | Medium | Resolved |
| **R-07** | Fake/spam feedback submitted by non-attendees before event ends | Functional | 25% (0.25) | 3 | **0.75** | Medium | Mitigated |
| **R-08** | Unverified users registering as organizers and publishing spam events | Security | 30% (0.30) | 4 | **1.20** | High | Mitigated |
| **R-09** | CORS failures between separate frontend (`:3000`) and backend (`:8080`) origins | Integration | 35% (0.35) | 3 | **1.05** | Medium | Mitigated |
| **R-10** | Schedule slippage during integration & end-to-end testing | Schedule | 20% (0.20) | 3 | **0.60** | Low | Monitored |

*Risk Exposure Scale:* Low (`< 0.70`), Medium (`0.70 – 1.15`), High (`>= 1.20`).

---

## 2. Detailed Risk Information Sheets

### Risk ID: R-01 — Forged QR Tickets or Duplicate Gate Entry
- **Category:** Security / Integrity
- **Probability:** 30% | **Impact:** 5 (Critical) | **Risk Exposure:** 1.50
- **Description:** Students might attempt to share screenshots of a QR ticket or tamper with the QR payload string to gain duplicate or unauthorized entry.
- **Mitigation:**
  - Every `qrToken` is signed server-side using HMAC-SHA256 (`CC1:<registrationCode>:<hmac>`).
  - Database enforces `UNIQUE(registration_id)` and `UNIQUE(event_id, student_id)` on the `attendance` table.
  - `AttendanceService` checks prior attendance before persisting `PRESENT`.
- **Monitoring:** Review `INVALID_QR_CODE` and `DUPLICATE_ENTRY` responses in `activity_logs` during event check-ins.
- **Contingency:** Immediately reject duplicate scans with amber `DUPLICATE ENTRY` banner showing the original check-in timestamp; verify physical student ID if disputed.

### Risk ID: R-02 — SQLite Concurrent Write Contention (`SQLITE_BUSY`)
- **Category:** Technical / Database
- **Probability:** 35% | **Impact:** 4 (Serious) | **Risk Exposure:** 1.40
- **Description:** High bursts of simultaneous registrations or entrance QR scans can trigger SQLite write-lock timeouts.
- **Mitigation:**
  - Configured SQLite WAL journal mode (`journal_mode=WAL`) and `busy_timeout=5000` in JDBC URL.
  - Configured HikariCP `maximum-pool-size=1` to serialize write transactions cleanly without lock thrashing.
- **Monitoring:** Monitor Spring Boot logs and Hikari pool metrics under load.
- **Contingency:** Migrate datasource properties to PostgreSQL/MySQL via Spring Data JPA with zero code changes if concurrent campus-wide load exceeds single-node SQLite capacity.

### Risk ID: R-03 — Privilege Escalation / Unauthorized Endpoint Access
- **Category:** Security
- **Probability:** 25% | **Impact:** 5 (Critical) | **Risk Exposure:** 1.25
- **Description:** A student or unauthenticated user attempts to invoke Organizer or Admin APIs directly via HTTP tools, bypassing UI route guards.
- **Mitigation:**
  - Stateless JWT authentication filter paired with Spring Security URL rules and `@PreAuthorize` method security.
  - Explicit ownership checks in `EventService`, `RegistrationService`, and `AttendanceService` ensuring organizers can only manage their own events.
- **Monitoring:** Automated integration tests (`CampusConnectIntegrationTest.roleBasedSecurityEnforced`) verify `403 Forbidden` responses on every release.
- **Contingency:** Rotate JWT signing secret (`JWT_SECRET`) and suspend compromised accounts via Admin User Management.

### Risk ID: R-05 — Camera Hardware Unavailable at Event Gate
- **Category:** Operational / Usability
- **Probability:** 40% | **Impact:** 3 (Moderate) | **Risk Exposure:** 1.20
- **Description:** Organizer laptops or tablets may lack camera access permissions, or dim lighting at outdoor fests may slow webcam QR scanning.
- **Mitigation:**
  - Implemented **three** check-in modes in `QrScannerController`: (1) live webcam scanner (`html5-qrcode`), (2) QR PNG/JPG image upload decoder, and (3) manual Registration Code / QR Token verification.
- **Monitoring:** Test scanner modes prior to each live event.
- **Contingency:** Switch seamlessly to manual registration code entry (`CC-E<id>-<hex>`) or image upload in the same scanner dashboard.

### Risk ID: R-08 — Unapproved Organizer Accounts
- **Category:** Security / Governance
- **Probability:** 30% | **Impact:** 4 (Serious) | **Risk Exposure:** 1.20
- **Description:** External or unauthorized users register with the `ORGANIZER` role to publish unauthorized campus events.
- **Mitigation:**
  - All self-registered `ORGANIZER` accounts are created in `PENDING` status and blocked from logging in (`403 Forbidden`) until reviewed and set to `ACTIVE` by an `ADMIN`.
- **Monitoring:** Admin Dashboard displays a prominent pending-organizer alert badge.
- **Contingency:** Admin rejects or suspends suspect accounts from `/admin/users`.

### Risk ID: R-09 — Cross-Origin Resource Sharing (CORS) Mismatch
- **Category:** Integration
- **Probability:** 35% | **Impact:** 3 (Moderate) | **Risk Exposure:** 1.05
- **Description:** Serving frontend (`:3000` / `:5500`) and backend (`:8080`) on separate ports causes browsers to block API requests or hide `Content-Disposition` headers on CSV/PNG downloads.
- **Mitigation:**
  - Configured `CorsConfigurationSource` in `SecurityConfig` allowing local development origins, `Authorization` header, and `exposedHeaders = ["Content-Disposition"]`.
- **Monitoring:** Verify preflight `OPTIONS` and blob downloads across browsers.
- **Contingency:** Update `CORS_ORIGINS` environment variable without recompiling.


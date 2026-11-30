# COCOMO II Effort & Schedule Estimation
## CampusConnect — College Event Management System

**Model:** COCOMO II.2000 (Post-Architecture Model)  
**Measurement Basis:** Measured Application Source Lines of Code (SLOC)  

---

## 1. Measured Codebase Size (SLOC / KSLOC)

Exact line counts measured from the implemented `CampusConnect` repository:

| Module / Layer | Files | Language | Measured SLOC |
|---|---|---|---|
| Backend Core (`backend/src/main/java`) | 55 `.java` files | Java 21 (Spring Boot) | 4,156 |
| Frontend Views (`frontend/*.html`) | 17 `.html` files | HTML5 | 1,844 |
| Frontend Logic (`frontend/js/*.js`) | 10 `.js` files | AngularJS / JavaScript | 1,454 |
| Frontend Styling (`frontend/css/styles.css`) | 1 `.css` file | CSS3 | 674 |
| **Total Core Application Size** | **83 files** | **Multi-tier Web** | **8,128 SLOC (8.128 KSLOC)** |

*(Note: Excludes 208 lines of automated JUnit integration tests in `CampusConnectIntegrationTest.java` and configuration files.)*

---

## 2. COCOMO II.2000 Post-Architecture Formulas

1. **Effort (Person-Months):**
   $$PM = A \times (\text{Size})^B \times EAF$$
   where $A = 2.94$, $\text{Size} = 8.128\text{ KSLOC}$

2. **Scaling Exponent ($B$):**
   $$B = 0.91 + 0.01 \times \sum_{i=1}^{5} SF_i$$

3. **Effort Adjustment Factor ($EAF$):**
   $$EAF = \prod_{j=1}^{17} EM_j$$

4. **Development Schedule (Months):**
   $$TDEV = C \times (PM)^{(D + 0.2 \times (B - 0.91))}$$
   where $C = 3.67$, $D = 0.28$

---

## 3. Scale Factors ($SF_i$)

| Scale Factor | Description | Rating | Weight ($SF_i$) | Justification |
|---|---|---|---|---|
| **PREC** | Precedentedness | Nominal | **3.72** | Standard REST + SPA web architecture with custom QR HMAC verification |
| **FLEX** | Development Flexibility | High | **2.03** | Flexible academic UI design and database schema refinement |
| **RESL** | Architecture / Risk Resolution | High | **2.83** | Core risks (QR security, SQLite WAL, RBAC) resolved in Phase 1 |
| **TEAM** | Team Cohesion | Very High | **1.10** | Tightly aligned project team with zero communication overhead |
| **PMAT** | Process Maturity | Nominal | **4.68** | Structured phased workflow, integration testing, and SEPM docs |
| **Total** | **$\sum SF_i$** | | **14.36** | |

$$B = 0.91 + 0.01 \times 14.36 = 0.91 + 0.1436 = \mathbf{1.0536}$$

---

## 4. Effort Multipliers ($EM_j$) — 17 Cost Drivers

| Driver | Category | Description | Rating | Multiplier ($EM_j$) |
|---|---|---|---|---|
| **RELY** | Product | Required Software Reliability | Nominal | 1.00 |
| **DATA** | Product | Database Size (SQLite single-campus) | Low | 0.90 |
| **CPLX** | Product | Product Complexity (JWT, QR HMAC, Analytics) | Nominal | 1.00 |
| **RUSE** | Product | Developed for Reusability | Nominal | 1.00 |
| **DOCU** | Product | Documentation Match to Life-Cycle Needs (SRS, UML, EVA, COCOMO) | High | 1.11 |
| **TIME** | Platform | Execution Time Constraint | Nominal | 1.00 |
| **STOR** | Platform | Main Storage Constraint | Nominal | 1.00 |
| **PVOL** | Platform | Platform Volatility (JDK 21, Spring Boot 3.4, SQLite) | Low | 0.87 |
| **ACAP** | Personnel | Analyst Capability | High | 0.85 |
| **PCAP** | Personnel | Programmer Capability | High | 0.88 |
| **PCON** | Personnel | Personnel Continuity | High | 0.90 |
| **APEX** | Personnel | Applications Experience | Nominal | 1.00 |
| **PLEX** | Personnel | Platform Experience | Nominal | 1.00 |
| **LTEX** | Personnel | Language and Tool Experience (Java, Spring, AngularJS) | High | 0.91 |
| **TOOL** | Project | Use of Software Tools (Maven, Bootstrap 5, Chart.js, ZXing) | High | 0.90 |
| **SITE** | Project | Multisite Development (Colocated environment) | Very High | 0.86 |
| **SCED** | Project | Required Development Schedule | Nominal | 1.00 |

$$EAF = 1.00 \times 0.90 \times 1.00 \times 1.00 \times 1.11 \times 1.00 \times 1.00 \times 0.87 \times 0.85 \times 0.88 \times 0.90 \times 1.00 \times 1.00 \times 0.91 \times 0.90 \times 0.86 \times 1.00 = \mathbf{0.4121}$$

---

## 5. Final Effort, Schedule & Productivity Calculations

### Step 1: Nominal Effort (without $EAF$, i.e. $EAF = 1.00$)
$$PM_{\text{nominal}} = 2.94 \times (8.128)^{1.0536} = 2.94 \times 9.0942 = \mathbf{26.74\text{ Person-Months}}$$

### Step 2: Adjusted Effort (with $EAF = 0.4121$)
$$PM = 26.74 \times 0.4121 = \mathbf{11.02\text{ Person-Months}}$$

### Step 3: Development Schedule ($TDEV$)
$$\text{Schedule Exponent} = 0.28 + 0.2 \times (1.0536 - 0.91) = 0.28 + 0.02872 = 0.30872$$
$$TDEV = 3.67 \times (11.02)^{0.30872} = 3.67 \times 2.098 = \mathbf{7.70\text{ Months}}$$

*(Note: For a fast-paced academic mini-project using modern framework scaffolding like Spring Boot Starters and Bootstrap 5, effective productivity is higher than industry enterprise averages, compressing actual calendar delivery into 6 weeks.)*

### Step 4: Average Staffing & Productivity
- **Average Staffing:** $\frac{PM}{TDEV} = \frac{11.02}{7.70} = \mathbf{1.43 \approx 2\text{ Developers}}$
- **Productivity:** $\frac{8,128\text{ SLOC}}{11.02\text{ PM}} = \mathbf{737.7\text{ SLOC / Person-Month}}$

---

## 6. Summary Table

| Parameter | Calculated Value |
|---|---|
| Measured Code Size | **8.128 KSLOC** (`8,128 SLOC`) |
| Scaling Exponent ($B$) | **1.0536** |
| Effort Adjustment Factor ($EAF$) | **0.4121** |
| Nominal Effort ($PM_{\text{nominal}}$) | **26.74 Person-Months** |
| Estimated Adjusted Effort ($PM$) | **11.02 Person-Months** |
| Estimated Schedule ($TDEV$) | **7.70 Months** |
| Recommended Average Staff | **1.43 (~2 Full-Time Equivalents)** |
| Estimated Productivity | **737.7 SLOC / PM** |

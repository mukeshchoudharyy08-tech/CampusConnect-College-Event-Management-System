# Earned Value Analysis (EVA) Calculation
## CampusConnect — College Event Management System

**Project Duration:** 6 Weeks  
**Planned Effort:** 240 Person-Hours  
**Standard Hourly Rate:** ₹500 / Person-Hour  
**Budget at Completion (BAC):** **₹1,20,000**  

---

## 1. Work Breakdown Structure (WBS) & Baseline Plan

| WBS ID | Work Package / Phase | Scheduled Week | Planned Hours | Planned Value (PV) | % of BAC |
|---|---|---|---|---|---|
| **WP-1** | Requirements (SRS), System Architecture & SQLite Schema Design | Week 1 | 30 hrs | ₹15,000 | 12.50% |
| **WP-2** | Spring Boot Core, JPA Entities, Repositories & JWT Security | Week 2 | 40 hrs | ₹20,000 | 16.67% |
| **WP-3** | Event CRUD, Registration Validation & ZXing QR Ticket APIs | Week 3 | 50 hrs | ₹25,000 | 20.83% |
| **WP-4** | QR Attendance Scanner, Feedback System & Dashboard Analytics APIs | Week 4 | 40 hrs | ₹20,000 | 16.67% |
| **WP-5** | AngularJS 1.8 SPA, 16 Views, Chart.js & `html5-qrcode` Integration | Week 5 | 50 hrs | ₹25,000 | 20.83% |
| **WP-6** | Integration Testing, Theme Polish & SEPM Documentation | Week 6 | 30 hrs | ₹15,000 | 12.50% |
| **Total** | **Complete CampusConnect Project (BAC)** | **6 Weeks** | **240 hrs** | **₹1,20,000** | **100.00%** |

---

## 2. Standard EVA Formulas

| Metric | Symbol | Formula | Interpretation |
|---|---|---|---|
| Planned Value | **PV** | Authorized budget assigned to scheduled work | Baseline work scheduled |
| Earned Value | **EV** | `% Work Completed × BAC` (or sum of completed WP budgets) | Value of actual work accomplished |
| Actual Cost | **AC** | `Actual Hours Spent × Hourly Rate` | Total expenditure incurred |
| Cost Variance | **CV** | `CV = EV - AC` | `> 0`: Under budget; `< 0`: Over budget |
| Schedule Variance | **SV** | `SV = EV - PV` | `> 0`: Ahead; `< 0`: Behind schedule |
| Cost Performance Index | **CPI** | `CPI = EV / AC` | `> 1.0`: Cost efficient |
| Schedule Performance Index | **SPI** | `SPI = EV / PV` | `>= 1.0`: On or ahead of schedule |
| Estimate at Completion | **EAC** | `EAC = BAC / CPI` | Projected final cost at current efficiency |
| Estimate to Complete | **ETC** | `ETC = EAC - AC` | Projected remaining expenditure |
| Variance at Completion | **VAC** | `VAC = BAC - EAC` | Projected final budget surplus/deficit |
| To-Complete Performance Index | **TCPI** | `TCPI = (BAC - EV) / (BAC - AC)` | Efficiency needed for remaining work |

---

## 3. Checkpoint 1 — Mid-Project Evaluation (End of Week 4)

At the end of Week 4, Work Packages WP-1, WP-2, and WP-3 are **100% complete**, while WP-4 is **85% complete** (QR attendance API finished; dashboard analytics queries partially remaining).

| WBS ID | Planned Value (PV) | % Complete | Earned Value (EV) | Actual Hours | Actual Cost (AC) |
|---|---|---|---|---|---|
| **WP-1** | ₹15,000 | 100% | ₹15,000 | 28 hrs | ₹14,000 |
| **WP-2** | ₹20,000 | 100% | ₹20,000 | 42 hrs | ₹21,000 |
| **WP-3** | ₹25,000 | 100% | ₹25,000 | 48 hrs | ₹24,000 |
| **WP-4** | ₹20,000 | 85% | ₹17,000 | 34 hrs | ₹17,000 |
| **Total (Wk 4)** | **₹80,000** | **64.17% of BAC** | **₹77,000** | **152 hrs** | **₹76,000** |

### Step-by-Step Week 4 Calculations

1. **Cost Variance (CV):**
   `CV = EV - AC = 77,000 - 76,000 = +₹1,000` *(Under budget)*
2. **Schedule Variance (SV):**
   `SV = EV - PV = 77,000 - 80,000 = -₹3,000` *(Slightly behind schedule by 3.75%)*
3. **Cost Performance Index (CPI):**
   `CPI = EV / AC = 77,000 / 76,000 = 1.0132` *(₹1.013 of value earned per ₹1 spent)*
4. **Schedule Performance Index (SPI):**
   `SPI = EV / PV = 77,000 / 80,000 = 0.9625` *(Progressing at 96.25% of planned rate)*
5. **Estimate at Completion (EAC):**
   `EAC = BAC / CPI = 1,20,000 / 1.0132 = ₹1,18,442`
6. **Estimate to Complete (ETC):**
   `ETC = EAC - AC = 1,18,442 - 76,000 = ₹42,442`
7. **Variance at Completion (VAC):**
   `VAC = BAC - EAC = 1,20,000 - 1,18,442 = +₹1,558` *(Projected savings)*
8. **To-Complete Performance Index (TCPI):**
   `TCPI = (BAC - EV) / (BAC - AC) = (1,20,000 - 77,000) / (1,20,000 - 76,000) = 43,000 / 44,000 = 0.9773`

---

## 4. Checkpoint 2 — Final Project Completion (End of Week 6)

During Weeks 5 and 6, the remaining 15% of WP-4, all of WP-5 (AngularJS SPA & UI), and WP-6 (Integration Tests & SEPM Docs) were completed on time.

| WBS ID | Planned Value (PV) | % Complete | Earned Value (EV) | Actual Hours | Actual Cost (AC) |
|---|---|---|---|---|---|
| **WP-1** | ₹15,000 | 100% | ₹15,000 | 28 hrs | ₹14,000 |
| **WP-2** | ₹20,000 | 100% | ₹20,000 | 42 hrs | ₹21,000 |
| **WP-3** | ₹25,000 | 100% | ₹25,000 | 48 hrs | ₹24,000 |
| **WP-4** | ₹20,000 | 100% | ₹20,000 | 39 hrs | ₹19,500 |
| **WP-5** | ₹25,000 | 100% | ₹25,000 | 49 hrs | ₹24,500 |
| **WP-6** | ₹15,000 | 100% | ₹15,000 | 28 hrs | ₹14,000 |
| **Total (Wk 6)** | **₹1,20,000** | **100%** | **₹1,20,000** | **234 hrs** | **₹1,17,000** |

### Step-by-Step Final Calculations

1. **Cost Variance (CV):** `CV = 1,20,000 - 1,17,000 = +₹3,000` *(Final budget surplus of 2.5%)*
2. **Schedule Variance (SV):** `SV = 1,20,000 - 1,20,000 = ₹0` *(Completed exactly on schedule)*
3. **Cost Performance Index (CPI):** `CPI = 1,20,000 / 1,17,000 = 1.0256` *(Highly cost efficient)*
4. **Schedule Performance Index (SPI):** `SPI = 1,20,000 / 1,20,000 = 1.000` *(100% schedule adherence)*
5. **Final Variance at Completion (VAC):** `VAC = BAC - AC = 1,20,000 - 1,17,000 = +₹3,000`

---

## 5. Weekly Cumulative S-Curve Summary

| Week | Cumulative PV | Cumulative EV | Cumulative AC | CPI | SPI | Status |
|---|---|---|---|---|---|---|
| Week 1 | ₹15,000 | ₹15,000 | ₹14,000 | 1.071 | 1.000 | On Schedule, Under Budget |
| Week 2 | ₹35,000 | ₹35,000 | ₹35,000 | 1.000 | 1.000 | On Schedule, On Budget |
| Week 3 | ₹60,000 | ₹60,000 | ₹59,000 | 1.017 | 1.000 | On Schedule, Under Budget |
| Week 4 | ₹80,000 | ₹77,000 | ₹76,000 | 1.013 | 0.963 | Slightly Behind, Under Budget |
| Week 5 | ₹1,05,000 | ₹1,05,000 | ₹1,03,000 | 1.019 | 1.000 | Recovered Schedule, Under Budget |
| Week 6 | ₹1,20,000 | ₹1,20,000 | ₹1,17,000 | 1.026 | 1.000 | **Completed On Time & Under Budget** |


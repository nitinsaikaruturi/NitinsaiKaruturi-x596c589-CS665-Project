# CarbonTrack: A Database-Driven Personal Carbon Footprint Calculator

**Project Check-in 3: High-Level Integration and Demonstration**

| Detail | Information |
|--------|-------------|
| Course | Introduction to Database Systems, Fall 2026 |
| Student | Nitinsai Karuturi |
| WSU ID | X596C589 |
| Check-in | Check-in 3: High-Level Integration and Demonstration |
| Platform | Native Android application (Java, Android Studio, Room over SQLite) |
| Demo video | https://youtu.be/sASh-1U_FdA?si=gWRMXhbnxgVYorED |

---

## 1. Project Recap and What Was Built

CarbonTrack allows one Android user to log activities in **Transport, Food, and Energy** and estimate emissions as `quantity × kg_co2_per_unit`. Check-in 1 defined the scope and first schema, and Check-in 2 normalized it to 3NF. In Check-in 3, I connected that normalized database to a working mobile app through **Room**, Android's ORM over SQLite. A user can:

- **Add a log entry:** choose an activity, enter a date and quantity, and save it.
- **View history:** every entry with its calculated CO₂ (`quantity × emission factor`).
- **View summaries:** CO₂ per Monday–Sunday week and per category.

The app is single-user and offline, as scoped in Check-in 1. The emission factors are still the illustrative placeholders from Check-in 2, not independently verified data.

### Check-in 3 requirements and where each is covered

| Requirement | Where it is covered |
|---|---|
| ORM/API layer connecting the database to the app | Section 2 (architecture) and Section 4 (Room entities and DAO) |
| Front-end input validation | Section 5 |
| Test cases and demo video on an Android emulator | Section 6 and the demo video link above |
| One abstraction roadblock, debugged at the SQL level | Section 7 |
| ER diagram (deferred from Check-in 2) | Section 3 |

---

## 2. Architecture and the ORM Layer

```mermaid
flowchart LR
    UI["Screens: Add Log / History / Summary"] --> V["Validator (front-end checks)"]
    V --> D["CarbonDao (Room ORM)"]
    D --> DB[("SQLite: Category, ActivityType, ActivityLog")]
```

| Layer | Files | Responsibility |
|---|---|---|
| Screens | `MainActivity`, `HistoryActivity`, `SummaryActivity` | Collect input, show results and error messages |
| Validation | `Validator` | Reject invalid input before it reaches the database |
| ORM | `Category`, `ActivityType`, `ActivityLog` (entities), `CarbonDao`, `CarbonDatabase` | Map tables to Java objects and run the SQL |
| Database | SQLite file `carbontrack.db` | Stores the normalized data |

`CarbonDatabase` creates the three tables and inserts the three categories and five activity types the first time the app runs. `CarbonDao` holds every query the app uses. All SQL is listed in [`sql/queries_used_by_app.sql`](sql/queries_used_by_app.sql), so each query can be run by hand in DB Browser for SQLite.

![Architecture and ORM layer](screenshots/architecture_orm_layer.png)

---

## 3. ER Diagram

This is the ER diagram deferred from Check-in 2. It shows the final 3NF schema.

```mermaid
erDiagram
    Category ||--o{ ActivityType : classifies
    ActivityType ||--o{ ActivityLog : "is logged in"
    Category {
        INTEGER category_id PK
        TEXT category_name UK
        TEXT description
    }
    ActivityType {
        INTEGER type_id PK
        TEXT name UK
        INTEGER category_id FK
        TEXT unit
        REAL kg_co2_per_unit
    }
    ActivityLog {
        INTEGER log_id PK
        INTEGER type_id FK
        TEXT log_date
        REAL quantity
    }
```

- One **Category** has many **ActivityType** rows (for example, Transport has Car commute and Bus ride).
- One **ActivityType** has many **ActivityLog** rows (for example, Car commute is logged on many days).
- Foreign keys use `ON DELETE RESTRICT`, so a category or activity type that is still referenced cannot be deleted.

---

## 4. From the Check-in 2 Schema to Room Entities

| Check-in 2 table | Room entity | Constraints in the Room-generated table |
|---|---|---|
| `Category` | `Category.java` | Primary key `category_id`; unique index on `category_name` |
| `ActivityType` | `ActivityType.java` | Primary key `type_id`; FK `category_id` → `Category` (RESTRICT); unique index on `name`; index on `category_id` |
| `ActivityLog` | `ActivityLog.java` | Primary key `log_id`; FK `type_id` → `ActivityType` (RESTRICT); indexes on `type_id` and `log_date` |

Differences from Check-in 2:

- Room generates the tables from the entity annotations. The `CHECK` constraints from Check-in 2 (`quantity > 0`, `kg_co2_per_unit >= 0`, date format) are therefore **not** in the Room-generated tables. The quantity and date rules are enforced by `Validator` before any insert (see Sections 5 and 7).
- `name` is now unique in `ActivityType`, which closes the gap noted in Section 3.4 of Check-in 2.
- Indexes were added on the foreign key columns and on `log_date`.
- The weekly total uses `date(log_date, '-6 days', 'weekday 1')` to find each date's Monday, so a week that crosses New Year's is not split.

---

## 5. Front-End Input Validation

Checks run in `Validator` when the user taps **Save entry**. If any check fails, an error appears on the field and nothing is written to the database.

| Field | Rule | Message |
|---|---|---|
| Activity | One must be selected | "Choose an activity." |
| Quantity | Not empty | "Quantity is required." |
| Quantity | A plain number (no letters or symbols such as `5f`, `NaN`, `1e3`) | "Enter a number, for example 12.5." |
| Quantity | Greater than 0 | "Quantity must be greater than 0." |
| Quantity | At most 100000 | "Quantity must be at most 100000." |
| Date | Not empty | "Date is required." |
| Date | Format yyyy-MM-dd | "Use the format yyyy-MM-dd." |
| Date | A real calendar date | "That is not a real calendar date." |
| Date | Not in the future | "Date cannot be in the future." |

If the database still rejects an insert, the app catches the `SQLiteException` and shows the message instead of crashing.

---

## 6. Test Cases and Demo

The demo video follows these test cases in order. TC3 to TC9 are also automated in `ValidatorTest` (9 unit tests). TC10 and TC11 use the **Load demo data** button, and TC12 runs `DatabaseConstraintTest` (6 instrumented tests).

| ID | Feature | Steps and input | Expected result | Result |
|---|---|---|---|---|
| TC1 | Seed data | Open the app and tap the Activity dropdown | Five activities: Car commute, Bus ride, Beef meal, Veggie meal, Home electricity | Pass |
| TC2 | Save a valid entry | Car commute, today's date, quantity `20`, tap Save entry, then open History | "Saved" message; History shows Car commute, 20.00 km = 5.00 kg CO2 | Pass |
| TC3 | Empty quantity | Leave quantity empty, tap Save entry | Error "Quantity is required."; no new History row | Pass |
| TC4 | Zero quantity | Quantity `0` | Error "Quantity must be greater than 0." | Pass |
| TC5 | Negative quantity | Quantity `-5` | Error "Quantity must be greater than 0." | Pass |
| TC6 | Non-numeric quantity | Quantity `abc` | Error "Enter a number, for example 12.5." | Pass |
| TC7 | Impossible date | Date `2026-13-45` | Error "That is not a real calendar date." | Pass |
| TC8 | Wrong date format | Date `28-09-2026` | Error "Use the format yyyy-MM-dd." | Pass |
| TC9 | Future date | Date `2027-01-01` | Error "Date cannot be in the future." | Pass |
| TC10 | Weekly total | Tap Load demo data, then open Summary | "Week of 2026-09-28: 18.90 kg CO2" | Pass |
| TC11 | Category totals | On the same Summary screen | Food 7.60, Transport 6.50, Energy 4.80 | Pass |
| TC12 | Database constraints | Run `DatabaseConstraintTest` on the emulator | All 6 tests pass: unknown category, duplicate name, unknown activity type, and deleting an in-use activity type are rejected; totals match Check-in 2 | Pass |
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

### How each app feature uses the ORM layer

| Feature | Screen | DAO method | What Room runs |
|---|---|---|---|
| Fill the activity dropdown | `MainActivity` | `getTypeOptions()` | `SELECT type_id, name, unit FROM ActivityType` |
| Save an entry | `MainActivity` (after `Validator` passes) | `insertLog()` | `INSERT INTO ActivityLog` (type, date, quantity) |
| Show history with CO₂ | `HistoryActivity` | `getHistory()` | Join `ActivityLog` and `ActivityType`, with `quantity × kg_co2_per_unit` |
| Weekly totals | `SummaryActivity` | `getWeeklyTotals()` | Group by the Monday of each week |
| Category totals | `SummaryActivity` | `getCategoryTotals()` | Join all three tables, group by category |
| Load demo data | `MainActivity` | `clearLogs()`, then `insertLog()` five times | `DELETE FROM ActivityLog`, then five inserts |

Room checks these queries when the app is compiled and binds values as parameters instead of building SQL strings by hand.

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

![ER diagram](screenshots/er_diagram.png)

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

The app was run on the Android Studio emulator (Medium Phone, API 37). The demo data is the same five activity types and five logs from Check-in 1 and 2, so the totals match: **18.9 kg CO₂ in total, 7.6 Food, 6.5 Transport, 4.8 Energy**.

### Summary screen after loading the demo data

![Summary screen after loading demo data](screenshots/summary_screen.png)

### Automated test results

![ValidatorTest: 9 tests passed](screenshots/unit_tests_9_passed.png)

![DatabaseConstraintTest: 6 tests passed](screenshots/instrumented_tests_6_passed.png)

---

## 7. Overcoming an Abstraction Roadblock

**Room dropped the CHECK constraints from my Check-in 2 schema.**

**What I saw.** Nothing failed. The app built, the tests passed, and saving entries worked. I only found the gap when I compared the table Room generated with my Check-in 2 `ActivityLog` table, which had `CHECK (quantity > 0)`. Claude suggested making that comparison, and I ran the SQL myself in the Database Inspector.

**What the ORM hid.** Room generates the tables from the `@Entity` classes, and `@Entity` has no way to declare a CHECK constraint. Room created the table without the rule and gave no warning. Nothing in the build output or the test results mentioned it.

**How I got to the SQL.** I bypassed Room and used Android Studio's App Inspection, Database Inspector, to run SQL directly against the app's database on the emulator. First I read the table definition that Room actually created:

```sql
SELECT sql FROM sqlite_master WHERE name = 'ActivityLog';
```

The result shows `quantity REAL NOT NULL` with no CHECK, while the foreign key to `ActivityType` is present.

![ActivityLog definition created by Room](screenshots/roadblock_schema.png)

To confirm, I inserted a negative quantity by hand:

```sql
INSERT INTO ActivityLog (type_id, log_date, quantity) VALUES (1, '2026-12-06', -5);
```

**Observed result:** SQLite accepted it ("The statement was run successfully"). My Check-in 2 schema would have rejected the same row.

![Negative quantity accepted](screenshots/roadblock_insert.png)

![The bad row stored in ActivityLog](screenshots/roadblock_bad_row.png)

I then removed the bad row with `DELETE FROM ActivityLog WHERE quantity < 0;` and checked with `SELECT COUNT(*) FROM ActivityLog;` that the table was back to its 5 demo rows.

**The fix.** The front-end `Validator` now enforces the rules that the database no longer does: quantity greater than 0 and at most 100000, a real date in yyyy-MM-dd format, and not in the future. `ValidatorTest` covers each rule, and test cases TC3 to TC9 show the app rejecting bad input. The foreign keys did survive in Room's schema, and `DatabaseConstraintTest` verifies them.

**What I learned.** An ORM-generated schema should be inspected instead of assumed. My Check-in 2 SQL files are still the source of truth for the constraints, and the app has to make up for what Room cannot express.

---

## 8. AI Usage

I used Claude (Anthropic) throughout this check-in. It generated the first version of the Android project (Room entities, DAO, screens, validation, and both test classes), the diagrams, a draft of this README and its test-case table, and the script for my demo video. It also guided me step by step through setup, debugging, and Git. My Check-in 1 plan said I would not have AI generate my schema. The schema and normalization are from my Check-in 2 work, and this check-in differs because AI wrote the starting app code.

What I did myself: set up Android Studio and the emulator, built and ran the app, added the missing `HistoryActivity` and `SummaryActivity` entries to the manifest after the app closed on Summary, ran both test classes, ran the SQL by hand in the Database Inspector for the roadblock, checked the totals against my Check-in 2 numbers (18.9 kg in total, split 7.6 / 6.5 / 4.8), recorded and uploaded the demo, and reviewed and corrected this README.

---

## 9. Reflection

The hardest part was getting the Android project to build and run on my laptop. Setting up Room, adding the two missing screens to the manifest, and getting the emulator to boot all took longer than the database work. Once the app ran, connecting the screens to the database was straightforward.

Room made the day-to-day work easier. The DAO methods return Java objects, and I did not have to write cursor code. What it hid was the exact schema: it generated the tables for me and quietly left out my CHECK constraints. Next time I would open the generated schema in the Database Inspector as soon as the first table exists, and I would write the front-end validation at the same time as the entities instead of afterwards.

---

## 10. Conclusion

CarbonTrack now runs as a working Android app on top of the 3NF schema from Check-in 2. Room connects the screens to the database, `Validator` stops bad input before it is saved, and the test cases show the same totals as the earlier check-ins (18.9 kg CO₂ in total, split 7.6 / 6.5 / 4.8 across Food, Transport, and Energy). The ER diagram deferred from Check-in 2 is included in Section 3. The main lesson was that the ORM left out the CHECK constraints, so the app has to enforce those rules itself.

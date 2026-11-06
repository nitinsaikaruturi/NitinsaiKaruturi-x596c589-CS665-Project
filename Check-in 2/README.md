# CarbonTrack: A Database-Driven Personal Carbon Footprint Calculator

**Project Check-in 2: Normalization and Architectural Evolution**

| Detail | Information |
|--------|-------------|
| Course | Introduction to Database Systems, Fall 2026 |
| Student | Nitinsai Karuturi |
| WSU ID | X596C589 |
| Check-in | Check-in 2: Normalization and Architectural Evolution |
| Platform | Android mobile application |

---

## 1. Project Recap and Database Fundamentals

CarbonTrack allows one Android user to log activities in ****Transport, Food, and Energy**** and estimate emissions as `quantity × kg_co2_per_unit`. It displays activity history, weekly totals, and category comparisons. It does not include logins, social sharing, GPS collection, or a remote server.

A ****database**** is an organized collection of related information. A ****table**** stores records of one kind. An ****attribute**** is a table column (for example, `quantity`); a ****tuple/record**** is one row (for example, a 20-km commute). A ****schema**** defines the tables, columns, data types, keys, and constraints. A ****primary key (PK)**** uniquely identifies a row; a ****foreign key (FK)**** refers to a key in another table. A ****constraint**** enforces a data rule, such as `quantity > 0`.

### Original Check-in 1 Schema
| Table | Attributes | Primary key | Foreign key |
|---|---|---|---|
| `ActivityType` | `type_id`, `name`, `category`, `unit`, `kg_co2_per_unit` | `type_id` | None |
| `ActivityLog` | `log_id`, `type_id`, `log_date`, `quantity` | `log_id` | `type_id → ActivityType.type_id` |

An activity type can have many logs, but each log refers to one activity type. The factor is stored once per type rather than copied into each log. ****Note:**** Under the stated business rules, this original two-table schema can already be in 3NF. Repeated values like the word `Transport` do ****not**** by themselves prove a normal-form violation. Check-in 2 demonstrates how new requirements can introduce dependencies that call for further normalization.

### Original Sample Data (Unchanged)
| `type_id` | Activity | Category | Unit | Factor (kg CO₂/unit) |
|---:|---|---|---|---:|
| 1 | Car commute | Transport | km | 0.250 |
| 2 | Bus ride | Transport | km | 0.100 |
| 3 | Beef meal | Food | meal | 6.000 |
| 4 | Veggie meal | Food | meal | 0.800 |
| 5 | Home electricity | Energy | kWh | 0.400 |
| `log_id` | `type_id` | Date | Quantity | Derived CO₂ (kg) |
|---:|---:|---|---:|---:|
| 1 | 1 | 2026-09-28 | 20 | 5.0 |
| 2 | 3 | 2026-09-28 | 1 | 6.0 |
| 3 | 5 | 2026-09-29 | 12 | 4.8 |
| 4 | 2 | 2026-09-30 | 15 | 1.5 |
| 5 | 4 | 2026-10-01 | 2 | 1.6 |

****Expected total: 18.9 kg CO₂.**** The factors are illustrative placeholders from Check-in 1, not independently verified emissions data.

---

## 2. Schema Evolution and Design Strategy

The original `ActivityType.category` is sufficient if a category is just a label. For Check-in 2, I decided to store ****category descriptions independently****, even before an activity type exists in a category. For example, `Transport` may have description `Travel-related emissions` and `Food` may have `Food-related emissions`.

If I add `category_description` to every `ActivityType` row, the same description is duplicated across Car commute and Bus ride. Under the rule that each category has exactly one description, the dependency `category → category_description` creates a transitive dependency from `type_id` through `category`. That ****expanded intermediate design**** (not the original Check-in 1 design) is the source of the 3NF problem we will fix.

---

## 3. Step-by-Step Normalization: 1NF, 2NF, and 3NF

****Normalization**** organizes relations according to functional dependencies to prevent redundancy and insertion, update, and deletion anomalies. A ****functional dependency**** `X → Y` means that any two rows agreeing on X must also agree on Y. It expresses a business rule, not just a pattern noticed in five sample rows.

****Example used throughout:**** Every step below uses the same five logged activities from Section 1, plus the category descriptions from Section 2, so each step can be checked against the one before it. My submitted Check-in 1 tables were already atomic and had single-column keys, so they did not need these steps. To show what each normal form prevents, I start from a ****flat, single-sheet design****, the kind of table a logging app naturally begins as, and normalize it in order: UNF → 1NF → 2NF → 3NF → final implemented schema.

### 3.0 Starting point: unnormalized design (UNF)

One row per day, with every activity of that day (and its details) packed into one cell:
| log_date | Activities logged that day (name, quantity, category, category description, unit, factor) |
|---|---|
| 2026-09-28 | Car commute (qty 20, Transport, Travel-related emissions, km, 0.250) + Beef meal (qty 1, Food, Food-related emissions, meal, 6.000) |
| 2026-09-29 | Home electricity (qty 12, Energy, Household energy emissions, kWh, 0.400) |
| 2026-09-30 | Bus ride (qty 15, Transport, Travel-related emissions, km, 0.100) |
| 2026-10-01 | Veggie meal (qty 2, Food, Food-related emissions, meal, 0.800) |

The activities cell holds a ****list****, not one atomic value, so this is not in 1NF.

### 3.1 First Normal Form (1NF): atomic values, no repeating groups

****Rule:**** every cell holds one value, and there are no repeating groups. Fix: one row per activity per day. For this early design I assume an activity is logged at most once per day, so the composite primary key is (`log_date`, `activity_name`).

****`FlatLog`**** (PK: `log_date`, `activity_name`)
| log_date | activity_name | quantity | category | category_description | unit | kg_co2_per_unit |
|---|---|---|---|---|---|---|
| 2026-09-28 | Car commute | 20 | Transport | Travel-related emissions | km | 0.250 |
| 2026-09-28 | Beef meal | 1 | Food | Food-related emissions | meal | 6.000 |
| 2026-09-29 | Home electricity | 12 | Energy | Household energy emissions | kWh | 0.400 |
| 2026-09-30 | Bus ride | 15 | Transport | Travel-related emissions | km | 0.100 |
| 2026-10-01 | Veggie meal | 2 | Food | Food-related emissions | meal | 0.800 |

****Why 1NF holds:**** each cell stores one value, no column contains a list, and each row is identified by its key. The five facts are the same as in 3.0.

`FlatLog` has three functional dependencies (full table in Section 4):

1. (`log_date`, `activity_name`) → `quantity`: depends on the ****whole**** key.

2. `activity_name` → `category`, `unit`, `kg_co2_per_unit`: depends on ****part**** of the key (****partial**** dependency).

3. `category` → `category_description`: a non-key column determines another non-key column (****transitive**** dependency).

Dependencies 2 and 3 cause the anomalies shown in Section 5.

### 3.2 Second Normal Form (2NF): remove partial dependencies

****Definition:**** a relation is in 2NF if it is in 1NF and no non-prime attribute depends on a proper subset of any candidate key. In `FlatLog`, dependency 2 violates this: the category, unit, and factor depend only on `activity_name`, not on the date.

****Fix:**** move the activity facts into their own table, keyed by `activity_name`.

****`ActivityInfo`**** (PK: `activity_name`)
| activity_name | category | category_description | unit | kg_co2_per_unit |
|---|---|---|---|---|
| Car commute | Transport | Travel-related emissions | km | 0.250 |
| Bus ride | Transport | Travel-related emissions | km | 0.100 |
| Beef meal | Food | Food-related emissions | meal | 6.000 |
| Veggie meal | Food | Food-related emissions | meal | 0.800 |
| Home electricity | Energy | Household energy emissions | kWh | 0.400 |

****`LogEntry`**** (PK: `log_date`, `activity_name`; `activity_name` is a FK to `ActivityInfo`)
| log_date | activity_name | quantity |
|---|---|---|
| 2026-09-28 | Car commute | 20 |
| 2026-09-28 | Beef meal | 1 |
| 2026-09-29 | Home electricity | 12 |
| 2026-09-30 | Bus ride | 15 |
| 2026-10-01 | Veggie meal | 2 |

****Checking the data:**** joining `LogEntry` and `ActivityInfo` on `activity_name` returns the same five `FlatLog` rows from 3.1.

****Remaining issue:**** `category_description` is repeated (Transport twice, Food twice). That is dependency 3, which 2NF does not remove.

### 3.3 Third Normal Form (3NF): remove transitive dependencies

****Rule:**** a relation is in 3NF if, for every nontrivial functional dependency `X → A`, either X is a superkey or A is a prime attribute (part of some candidate key). In `ActivityInfo`, `category → category_description` has a left side (`category`) that is not a superkey, and `category_description` is non-prime. So `activity_name → category → category_description` is a transitive dependency.

****Fix:**** move the category facts into their own table.

****`Category`**** (PK: `category`)
| category | category_description |
|---|---|
| Transport | Travel-related emissions |
| Food | Food-related emissions |
| Energy | Household energy emissions |

****`ActivityInfo`**** (PK: `activity_name`; `category` is a FK to `Category`)
| activity_name | category | unit | kg_co2_per_unit |
|---|---|---|---|
| Car commute | Transport | km | 0.250 |
| Bus ride | Transport | km | 0.100 |
| Beef meal | Food | meal | 6.000 |
| Veggie meal | Food | meal | 0.800 |
| Home electricity | Energy | kWh | 0.400 |

****`LogEntry`**** is unchanged from 3.2.

****Why 3NF holds:**** in each of the three tables, every non-key column depends only on that table's key, so no non-key column determines another. Each category description is stored exactly once.

### 3.4 From the 3NF design to the implemented schema

For my actual database, I use integer IDs instead of activity names as keys. Names map as follows:
| 3NF design | Implemented table | Change |
|---|---|---|
| `Category(category, category_description)` | `Category(category_id, category_name, description)` | Integer key `category_id`; `category_name` kept `UNIQUE` |
| `ActivityInfo(activity_name, category, unit, kg_co2_per_unit)` | `ActivityType(type_id, name, category_id, unit, kg_co2_per_unit)` | Integer key `type_id`; category stored as `category_id` FK |
| `LogEntry(log_date, activity_name, quantity)` | `ActivityLog(log_id, type_id, log_date, quantity)` | Key (`log_date`, `activity_name`) replaced by `log_id` |

Two reasons for the surrogate keys: integer keys stay stable if a name is later edited, and `log_id` lets the real app record the same activity twice on one day, which the early "once per day" assumption in 3.1 did not allow. This does not change the dependencies, since every non-key column in each table still depends only on that table's key.

****Note on activity names:**** in the 3NF design `activity_name` is the key, so each name is unique. The implemented `ActivityType` uses `type_id` as its key and does not yet enforce `UNIQUE` on `name`, so the application is responsible for keeping activity names unique for now.

Final `Category`:
| category_id (PK) | category_name (UNIQUE) | description |
|---|---|---|
| 1 | Transport | Travel-related emissions |
| 2 | Food | Food-related emissions |
| 3 | Energy | Household energy emissions |

Final `ActivityType`:
| type_id (PK) | name | category_id (FK) | unit | kg_co2_per_unit |
|---|---|---|---|---|
| 1 | Car commute | 1 | km | 0.250 |
| 2 | Bus ride | 1 | km | 0.100 |
| 3 | Beef meal | 2 | meal | 6.000 |
| 4 | Veggie meal | 2 | meal | 0.800 |
| 5 | Home electricity | 3 | kWh | 0.400 |

Final `ActivityLog`:
| log_id (PK) | type_id (FK) | log_date | quantity |
|---|---|---|---|
| 1 | 1 | 2026-09-28 | 20 |
| 2 | 3 | 2026-09-28 | 1 |
| 3 | 5 | 2026-09-29 | 12 |
| 4 | 2 | 2026-09-30 | 15 |
| 5 | 4 | 2026-10-01 | 2 |

### 3.5 Lossless check: the flat table can be rebuilt

To confirm that normalizing lost no information, the three final tables can be joined back into the `FlatLog` table from 3.1 (this uses the same three-table join as query T1 in `test_queries.sql`, with the columns named to match `FlatLog`):
```sql

SELECT l.log_date,

       t.name        AS activity_name,

       l.quantity,

       c.category_name AS category,

       c.description   AS category_description,

       t.unit,

       t.kg_co2_per_unit

FROM ActivityLog AS l

JOIN ActivityType AS t ON l.type_id = t.type_id

JOIN Category AS c ON t.category_id = c.category_id

ORDER BY l.log_id;
```

Expected result (computed from `sample_data.sql`), identical to the `FlatLog` rows in 3.1:
| log_date | activity_name | quantity | category | category_description | unit | kg_co2_per_unit |
|---|---|---|---|---|---|---|
| 2026-09-28 | Car commute | 20 | Transport | Travel-related emissions | km | 0.250 |
| 2026-09-28 | Beef meal | 1 | Food | Food-related emissions | meal | 6.000 |
| 2026-09-29 | Home electricity | 12 | Energy | Household energy emissions | kWh | 0.400 |
| 2026-09-30 | Bus ride | 15 | Transport | Travel-related emissions | km | 0.100 |
| 2026-10-01 | Veggie meal | 2 | Food | Food-related emissions | meal | 0.800 |

Same five rows, same values, so splitting the tables did not lose or change any fact.

---

## 4. Functional Dependencies
| Relation / stage | Functional dependency | Interpretation |
|---|---|---|
| Original `ActivityType` | `type_id → name, category, unit, kg_co2_per_unit` | One type ID identifies its activity definition |
| Original `ActivityLog` | `log_id → type_id, log_date, quantity` | One log ID identifies its log |
| `FlatLog` (1NF) | (`log_date`, `activity_name`) → `quantity` | Full dependency on the whole composite key |
| `FlatLog` (1NF) | `activity_name → category, unit, kg_co2_per_unit` | ****Partial**** dependency (2NF violation) |
| `FlatLog` / `ActivityInfo` | `category → category_description` | ****Transitive**** dependency (3NF violation) |
| Final `Category` | `category_id → category_name, description` | Category facts belong to category |
| Final `ActivityType` | `type_id → name, category_id, unit, kg_co2_per_unit` | Type facts belong to activity type |
| Final `ActivityLog` | `log_id → type_id, log_date, quantity` | Log facts belong to log |

Additionally, `category_name` is unique in the final Category table, so it is an alternate candidate key and determines `category_id` and `description`.

---

## 5. Database Anomalies and Their Resolution

An ****anomaly**** is an unintended data-management problem caused by how related facts are stored. These examples show problems with the earlier `FlatLog` design in Section 3.1. My original Check-in 1 tables did not have all these problems.
| Type | Concrete CarbonTrack scenario | Why it happens | Resolution in final 3NF schema |
|---|---|---|---|
| ****Insertion anomaly**** | Add a `Waste` category (or a new activity type) before anything has been logged | Category and activity facts can be stored only inside a log row, and `log_date` is part of the key so it cannot be empty | Insert a new row directly into `Category` |
| ****Update anomaly**** | Change the Transport description to `Transportation emissions` but update only the Car commute row and not the Bus ride row | The same category description is copied into several rows, so one edit can leave contradictory data | Update the one Transport row in `Category` |
| ****Deletion anomaly**** | Delete the 2026-09-29 Home electricity row (for example, logged by mistake) | It is the only row for Energy, so the Energy category, its description, and the kWh factor disappear with it | The Energy row remains in `Category` |

****Why this matters:**** They can prevent valid additions, produce inconsistent information, or accidentally remove facts. Splitting independent facts into their own tables helps prevent these problems. Foreign keys also protect links between records.

---

## 6. Final Database Schema and Integrity

The implemented final schema has three tables:

1. `Category(category_id PK, category_name UNIQUE, description)` — category definitions.

2. `ActivityType(type_id PK, name, category_id FK, unit, kg_co2_per_unit)` — activity definitions and emission factors.

3. `ActivityLog(log_id PK, type_id FK, log_date, quantity)` — dated activity entries.

****Relationships described in words (not an ERD):**** One category can contain many activity types; each activity type belongs to one category. One activity type can appear in many logs; each log references one activity type.

****Integrity measures:**** `NOT NULL` prevents missing required values; `UNIQUE` prevents duplicate category names; `CHECK (quantity > 0)` prevents zero/negative quantities; `CHECK (kg_co2_per_unit >= 0)` prevents negative emission factors; foreign keys prevent references to missing parent rows. SQLite foreign keys must be enabled ****on each connection**** with `PRAGMA foreign_keys = ON`. `ON DELETE RESTRICT` prevents deleting a category that still has activity types or an activity type that still has logs. The simple date-format check in `schema.sql` checks shape, not full calendar validity; the Android app should validate actual dates too.

See the accompanying files:

- [`schema.sql`](schema.sql) — create the three normalized tables.

- [`sample_data.sql`](sample_data.sql) — insert the same five original activity types and logs, plus the new categories.

- [`test_queries.sql`](test_queries.sql) — verify joins, total CO₂, category totals, and integrity.

### Running the SQL Files

In DB Browser for SQLite, SQLiteStudio, or the SQLite command-line interface, create/open a fresh database, then execute `schema.sql`, `sample_data.sql`, and `test_queries.sql` ****in that order****. For example, from this folder:
```bash

sqlite3 carbontrack.db < schema.sql

sqlite3 carbontrack.db < sample_data.sql

sqlite3 -header -column carbontrack.db < test_queries.sql
```

Run the schema and sample inserts only once per fresh database unless you first reset the tables.

---

## 7. SQL Testing and Verification

I used ****DB Browser for SQLite**** to create the three normalized tables, insert the sample records, inspect the tables, and execute SQL queries. The screenshots below document the actual results. The same five activity records and five logs from Check-in 1 were retained.

### Database Structure and Stored Records

The Database Structure view shows the three tables: `Category`, `ActivityType`, and `ActivityLog`.

![Three normalized database tables](screenshots/database_structure.png)

The Category table contains three category definitions. ActivityType contains five activities, each with a `category_id` foreign key. ActivityLog contains the original five dated entries.

![Category table containing three categories](screenshots/category.png)

![ActivityType table containing five activities](screenshots/activity_type.png)

![ActivityLog table containing five logs](screenshots/activity_log.png)

### Total Emissions Verification

I executed the following query to calculate emissions from the five original logs:
```sql

SELECT ROUND(SUM(l.quantity * t.kg_co2_per_unit), 2) AS total_co2_kg

FROM ActivityLog AS l

JOIN ActivityType AS t ON l.type_id = t.type_id;
```

****Observed result: 18.9 kg CO₂****, matching Check-in 1. This verifies that splitting category details into their own table did not change the sample emission calculations.

![Total emissions query returning 18.9](screenshots/total_co2.png)

### Category-Wise Emissions Verification

I joined all three tables and grouped the results by category:
```sql

SELECT c.category_name,

       ROUND(SUM(l.quantity * t.kg_co2_per_unit), 2) AS total_co2_kg

FROM ActivityLog AS l

JOIN ActivityType AS t ON l.type_id = t.type_id

JOIN Category AS c ON t.category_id = c.category_id

GROUP BY c.category_id, c.category_name

ORDER BY c.category_id;
```
| Category | Observed CO₂ (kg) |
| :-- | --: |
| Transport | 6.5 |
| Food | 7.6 |
| Energy | 4.8 |
| ****Total**** | ****18.9**** |

![Category totals returned by the three-table join](screenshots/category_totals.png)

### Foreign Key Constraint Test

To test referential integrity, I attempted to insert an activity type referencing nonexistent `category_id = 999` after enabling foreign keys:
```sql

PRAGMA foreign_keys = ON;

INSERT INTO ActivityType

(type_id, name, category_id, unit, kg_co2_per_unit)

VALUES (99, 'Invalid activity', 999, 'km', 0.2);
```

****Observed result:**** `FOREIGN KEY constraint failed`. This is the intended result: the database prevents an activity from referencing a category that does not exist.

![Invalid category reference rejected by SQLite](screenshots/foreign_key_test.png)

### Quantity CHECK Constraint Test

I also attempted to insert a log with a negative quantity:
```sql

INSERT INTO ActivityLog (log_id, type_id, log_date, quantity)

VALUES (99, 1, '2026-10-02', -5);
```

****Observed result:**** `CHECK constraint failed: quantity > 0`. This confirms that the database rejects negative activity quantities.

![Negative quantity rejected by SQLite](screenshots/quantity_constraint_test.png)

### Summary of Verification Results
| Test | Observed result | Interpretation |
| :-- | :-- | :-- |
| Database structure | Three tables visible | Final schema created |
| Category records | Three rows | Categories stored independently |
| ActivityType records | Five rows | Original activity definitions preserved |
| ActivityLog records | Five rows | Original log facts preserved |
| Total emissions | 18.9 kg CO₂ | Original calculated total preserved |
| Category totals | 6.5, 7.6, 4.8 kg CO₂ | Three-table joins and aggregation work |
| Invalid category ID | Foreign-key constraint error | Referential integrity enforced |
| Negative log quantity | CHECK constraint error | Invalid quantity rejected |

The SQL scripts also include a `PRAGMA foreign_key_check` query and a duplicate-category test. Separate screenshots of those two checks are not included, so I do not claim that I personally observed their results.

---

## 8. Problem-Solving Journey and Reflection

****Starting point.**** My Check-in 1 schema separated activity definitions from activity logs. When extending the application to manage category descriptions, I examined which table should own those descriptions. If the description were repeated in every ActivityType record, changing it could require multiple updates and produce inconsistent data.

****Reasoning through normalization.**** I compared the three normal forms rather than assuming that every repeated value was a violation. My Check-in 1 tables already used atomic attributes and single-column keys, so I started instead from a flat single-sheet design, `FlatLog`, kept the same five facts, and normalized it step by step. The composite key (`log_date`, `activity_name`) made the partial dependency `activity_name → category, unit, kg_co2_per_unit` visible for 2NF, and `category → category_description` exposed the transitive dependency for 3NF. After each split I checked that joining the pieces reproduces the same five rows.

****Design decision.**** I introduced a Category table containing the category name and description, and replaced the category text in ActivityType with `category_id`. ActivityLog remained linked to ActivityType. This allows category information to be maintained independently and avoids repeating descriptions across multiple activity types.

****SQL verification and troubleshooting.**** I created the three tables in DB Browser for SQLite, inserted the original sample records, and inspected the stored data. I ran aggregation queries and confirmed that the total remained 18.9 kg CO₂, with category totals of 6.5 kg for Transport, 7.6 kg for Food, and 4.8 kg for Energy. I deliberately tested two invalid inserts. SQLite returned a foreign-key constraint error for a nonexistent category and a CHECK constraint error for a negative quantity. These were expected validation failures rather than unexpected bugs; they demonstrated that the constraints were active.

****What I learned.**** Normalization is not simply adding more tables. It requires identifying functional dependencies and deciding which entity owns each fact. The examples helped distinguish partial dependencies from transitive dependencies, and the SQL tests showed that the normalized design preserved the original data while enforcing integrity. I used ChatGPT to help me understand normalization and review the explanations. I checked the actual SQL results myself in DB Browser for SQLite.

---

## 9. Conclusion

CarbonTrack continues to support the same Android features: activity logging, emission calculations, history, and category/weekly summaries. The implemented three-table 3NF schema introduces independent category management without changing the original five activity records or the expected 18.9 kg CO₂ total. The flat `FlatLog` design is normalized through 1NF, 2NF, and 3NF using the same five records, ending in the implemented three-table schema, and a join rebuilds the flat table to show that no information was lost. I have not included an ER diagram because my professor asked us to do that in the next check-in.

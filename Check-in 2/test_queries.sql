-- Execute after schema.sql and sample_data.sql in the same SQLite database.
PRAGMA foreign_keys = ON;

-- T1: Reconstruct original activity facts with category descriptions.
SELECT l.log_id, l.log_date, t.name, c.category_name, c.description,
       l.quantity, t.unit, t.kg_co2_per_unit,
       ROUND(l.quantity * t.kg_co2_per_unit, 2) AS co2_kg
FROM ActivityLog AS l
JOIN ActivityType AS t ON l.type_id = t.type_id
JOIN Category AS c ON t.category_id = c.category_id
ORDER BY l.log_id;

-- T2: Original total should be 18.9 kg CO2.
SELECT ROUND(SUM(l.quantity * t.kg_co2_per_unit), 2) AS total_co2_kg
FROM ActivityLog AS l JOIN ActivityType AS t ON l.type_id = t.type_id;

-- T3: Totals by category should be Transport 6.5, Food 7.6, Energy 4.8.
SELECT c.category_name,
       ROUND(SUM(l.quantity * t.kg_co2_per_unit), 2) AS total_co2_kg
FROM ActivityLog AS l
JOIN ActivityType AS t ON l.type_id = t.type_id
JOIN Category AS c ON t.category_id = c.category_id
GROUP BY c.category_id, c.category_name
ORDER BY c.category_id;

-- T4: Foreign-key integrity check: should return zero rows.
PRAGMA foreign_key_check;

-- T5: Verify that the five original activity logs remain.
SELECT COUNT(*) AS log_count FROM ActivityLog;

-- Run the following invalid-input checks ONE AT A TIME, separately.
-- Each is EXPECTED TO FAIL. Do not run these as part of the successful test script.
-- INSERT INTO ActivityType (type_id, name, category_id, unit, kg_co2_per_unit)
-- VALUES (6, 'Invalid category example', 99, 'km', 0.2);
-- INSERT INTO ActivityLog (log_id, type_id, log_date, quantity)
-- VALUES (6, 1, '2026-10-02', -3);
-- INSERT INTO Category (category_id, category_name, description)
-- VALUES (4, 'Transport', 'Duplicate category name');

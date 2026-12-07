-- SQL used by CarbonDao.java (Room). Run after Check-in 2's schema.sql and sample_data.sql
-- in DB Browser for SQLite to see exactly what the app's queries return.

-- Activity dropdown (Add Log screen)
SELECT type_id AS typeId, name AS name, unit AS unit
FROM ActivityType ORDER BY type_id;

-- History screen: each log entry with calculated CO2
SELECT l.log_id AS logId, l.log_date AS logDate, t.name AS name,
       l.quantity AS quantity, t.unit AS unit,
       ROUND(l.quantity * t.kg_co2_per_unit, 2) AS co2Kg
FROM ActivityLog l JOIN ActivityType t ON l.type_id = t.type_id
ORDER BY l.log_date DESC, l.log_id DESC;

-- Summary screen: CO2 per category (expected: Food 7.6, Transport 6.5, Energy 4.8)
SELECT c.category_name AS categoryName,
       ROUND(SUM(l.quantity * t.kg_co2_per_unit), 2) AS totalKg
FROM ActivityLog l
JOIN ActivityType t ON l.type_id = t.type_id
JOIN Category c ON t.category_id = c.category_id
GROUP BY c.category_id, c.category_name
ORDER BY totalKg DESC;

-- Summary screen: CO2 per Monday-Sunday week (expected: 2026-09-28 -> 18.9)
SELECT date(l.log_date, '-6 days', 'weekday 1') AS weekStart,
       ROUND(SUM(l.quantity * t.kg_co2_per_unit), 2) AS totalKg
FROM ActivityLog l JOIN ActivityType t ON l.type_id = t.type_id
GROUP BY weekStart ORDER BY weekStart DESC;

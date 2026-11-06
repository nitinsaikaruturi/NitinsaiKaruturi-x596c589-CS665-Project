-- Same five activity types and five log entries as Check-in 1.
-- Emission factors are illustrative placeholders, not authoritative measurements.
INSERT INTO Category (category_id, category_name, description) VALUES
(1, 'Transport', 'Travel-related emissions'),
(2, 'Food', 'Food-related emissions'),
(3, 'Energy', 'Household energy emissions');

INSERT INTO ActivityType (type_id, name, category_id, unit, kg_co2_per_unit) VALUES
(1, 'Car commute', 1, 'km', 0.250),
(2, 'Bus ride', 1, 'km', 0.100),
(3, 'Beef meal', 2, 'meal', 6.000),
(4, 'Veggie meal', 2, 'meal', 0.800),
(5, 'Home electricity', 3, 'kWh', 0.400);

INSERT INTO ActivityLog (log_id, type_id, log_date, quantity) VALUES
(1, 1, '2026-09-28', 20),
(2, 3, '2026-09-28', 1),
(3, 5, '2026-09-29', 12),
(4, 2, '2026-09-30', 15),
(5, 4, '2026-10-01', 2);

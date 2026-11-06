-- CarbonTrack Check-in 2: SQLite 3NF schema
PRAGMA foreign_keys = ON;

CREATE TABLE Category (
    category_id INTEGER PRIMARY KEY,
    category_name TEXT NOT NULL UNIQUE,
    description TEXT NOT NULL
);

CREATE TABLE ActivityType (
    type_id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    category_id INTEGER NOT NULL,
    unit TEXT NOT NULL,
    kg_co2_per_unit REAL NOT NULL CHECK (kg_co2_per_unit >= 0),
    FOREIGN KEY (category_id) REFERENCES Category(category_id) ON DELETE RESTRICT
);

CREATE TABLE ActivityLog (
    log_id INTEGER PRIMARY KEY,
    type_id INTEGER NOT NULL,
    log_date TEXT NOT NULL CHECK (log_date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'),
    quantity REAL NOT NULL CHECK (quantity > 0),
    FOREIGN KEY (type_id) REFERENCES ActivityType(type_id) ON DELETE RESTRICT
);

package com.nitin.carbontrack;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Front-end validation. Each method returns an error message, or null when the input is valid,
 * so invalid data is caught before it reaches the database.
 */
public final class Validator {

    public static final double MAX_QUANTITY = 100000;

    private Validator() {}

    public static String validateQuantity(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Quantity is required.";
        }
        String text = raw.trim();
        if (!text.matches("-?(\\d+(\\.\\d*)?|\\.\\d+)")) {
            return "Enter a number, for example 12.5.";
        }
        double value = Double.parseDouble(text);
        if (value <= 0) {
            return "Quantity must be greater than 0.";
        }
        if (value > MAX_QUANTITY) {
            return "Quantity must be at most 100000.";
        }
        return null;
    }

    public static String validateDate(String raw, LocalDate today) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Date is required.";
        }
        String text = raw.trim();
        if (!text.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return "Use the format yyyy-MM-dd.";
        }
        LocalDate date;
        try {
            date = LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            return "That is not a real calendar date.";
        }
        if (date.isAfter(today)) {
            return "Date cannot be in the future.";
        }
        return null;
    }
}

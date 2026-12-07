package com.nitin.carbontrack;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;

/** Plain JVM unit tests for the front-end validation rules (test cases TC3 to TC9). */
public class ValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 6);

    @Test
    public void validQuantityIsAccepted() {
        assertNull(Validator.validateQuantity("12.5"));
        assertNull(Validator.validateQuantity("20"));
        assertNull(Validator.validateQuantity("  3  "));
        assertNull(Validator.validateQuantity("100000"));
    }

    @Test
    public void emptyQuantityIsRejected() {
        assertEquals("Quantity is required.", Validator.validateQuantity(""));
        assertEquals("Quantity is required.", Validator.validateQuantity("   "));
        assertEquals("Quantity is required.", Validator.validateQuantity(null));
    }

    @Test
    public void zeroAndNegativeQuantityAreRejected() {
        assertEquals("Quantity must be greater than 0.", Validator.validateQuantity("0"));
        assertEquals("Quantity must be greater than 0.", Validator.validateQuantity("0.0"));
        assertEquals("Quantity must be greater than 0.", Validator.validateQuantity("-5"));
    }

    @Test
    public void nonNumericQuantityIsRejected() {
        assertTrue(Validator.validateQuantity("abc").startsWith("Enter a number"));
        assertTrue(Validator.validateQuantity("5f").startsWith("Enter a number"));
        assertTrue(Validator.validateQuantity("NaN").startsWith("Enter a number"));
        assertTrue(Validator.validateQuantity("1e3").startsWith("Enter a number"));
    }

    @Test
    public void hugeQuantityIsRejected() {
        assertEquals("Quantity must be at most 100000.", Validator.validateQuantity("100001"));
    }

    @Test
    public void validDateIsAccepted() {
        assertNull(Validator.validateDate("2026-09-28", TODAY));
        assertNull(Validator.validateDate("2026-12-06", TODAY));
    }

    @Test
    public void emptyOrBadlyFormattedDateIsRejected() {
        assertEquals("Date is required.", Validator.validateDate("", TODAY));
        assertEquals("Use the format yyyy-MM-dd.", Validator.validateDate("28-09-2026", TODAY));
        assertEquals("Use the format yyyy-MM-dd.", Validator.validateDate("2026/09/28", TODAY));
    }

    @Test
    public void impossibleCalendarDateIsRejected() {
        assertEquals("That is not a real calendar date.", Validator.validateDate("2026-13-45", TODAY));
        assertEquals("That is not a real calendar date.", Validator.validateDate("2026-02-30", TODAY));
    }

    @Test
    public void futureDateIsRejected() {
        assertNotNull(Validator.validateDate("2026-12-07", TODAY));
        assertEquals("Date cannot be in the future.", Validator.validateDate("2027-01-01", TODAY));
    }
}

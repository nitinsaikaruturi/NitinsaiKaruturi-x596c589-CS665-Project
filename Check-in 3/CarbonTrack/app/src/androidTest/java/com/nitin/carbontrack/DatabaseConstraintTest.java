package com.nitin.carbontrack;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/** Instrumented tests (run on the emulator) for the database layer: totals and constraints (TC10 to TC12). */
@RunWith(AndroidJUnit4.class)
public class DatabaseConstraintTest {

    private CarbonDatabase db;
    private CarbonDao dao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, CarbonDatabase.class)
                .allowMainThreadQueries().build();
        dao = db.dao();
        dao.insertCategory(Category.of(1, "Transport", "Travel-related emissions"));
        dao.insertCategory(Category.of(2, "Food", "Food-related emissions"));
        dao.insertCategory(Category.of(3, "Energy", "Household energy emissions"));
        dao.insertType(ActivityType.of(1, "Car commute", 1, "km", 0.25));
        dao.insertType(ActivityType.of(2, "Bus ride", 1, "km", 0.1));
        dao.insertType(ActivityType.of(3, "Beef meal", 2, "meal", 6.0));
        dao.insertType(ActivityType.of(4, "Veggie meal", 2, "meal", 0.8));
        dao.insertType(ActivityType.of(5, "Home electricity", 3, "kWh", 0.4));
    }

    @After
    public void tearDown() {
        db.close();
    }

    private void insertSampleLogs() {
        dao.insertLog(ActivityLog.of(1, 1, "2026-09-28", 20));
        dao.insertLog(ActivityLog.of(2, 3, "2026-09-28", 1));
        dao.insertLog(ActivityLog.of(3, 5, "2026-09-29", 12));
        dao.insertLog(ActivityLog.of(4, 2, "2026-09-30", 15));
        dao.insertLog(ActivityLog.of(5, 4, "2026-10-01", 2));
    }

    @Test
    public void weeklyTotalMatchesCheckIn2() {
        insertSampleLogs();
        List<WeeklyTotal> weeks = dao.getWeeklyTotals();
        assertEquals(1, weeks.size());
        assertEquals("2026-09-28", weeks.get(0).weekStart);
        assertEquals(18.9, weeks.get(0).totalKg, 0.001);
    }

    @Test
    public void categoryTotalsMatchCheckIn2() {
        insertSampleLogs();
        List<CategoryTotal> totals = dao.getCategoryTotals();
        assertEquals(3, totals.size());
        assertEquals("Food", totals.get(0).categoryName);
        assertEquals(7.6, totals.get(0).totalKg, 0.001);
        assertEquals("Transport", totals.get(1).categoryName);
        assertEquals(6.5, totals.get(1).totalKg, 0.001);
        assertEquals("Energy", totals.get(2).categoryName);
        assertEquals(4.8, totals.get(2).totalKg, 0.001);
    }

    @Test(expected = SQLiteConstraintException.class)
    public void activityTypeWithUnknownCategoryIsRejected() {
        dao.insertType(ActivityType.of(99, "Invalid activity", 999, "km", 0.2));
    }

    @Test(expected = SQLiteConstraintException.class)
    public void duplicateActivityNameIsRejected() {
        dao.insertType(ActivityType.of(98, "Car commute", 1, "km", 0.3));
    }

    @Test(expected = SQLiteConstraintException.class)
    public void logWithUnknownActivityTypeIsRejected() {
        dao.insertLog(ActivityLog.of(99, 999, "2026-10-02", 5));
    }

    @Test(expected = SQLiteConstraintException.class)
    public void deletingActivityTypeThatIsInUseIsBlocked() {
        insertSampleLogs();
        dao.deleteType(1);
    }
}

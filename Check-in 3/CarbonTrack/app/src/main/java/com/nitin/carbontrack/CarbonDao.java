package com.nitin.carbontrack;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/** All database access for the app. The SQL here is also listed in Check-in 3/sql/queries_used_by_app.sql. */
@Dao
public interface CarbonDao {

    @Insert
    long insertCategory(Category category);

    @Insert
    long insertType(ActivityType type);

    @Insert
    long insertLog(ActivityLog log);

    @Query("SELECT type_id AS typeId, name AS name, unit AS unit "
            + "FROM ActivityType ORDER BY type_id")
    List<TypeOption> getTypeOptions();

    @Query("SELECT l.log_id AS logId, l.log_date AS logDate, t.name AS name, "
            + "l.quantity AS quantity, t.unit AS unit, "
            + "ROUND(l.quantity * t.kg_co2_per_unit, 2) AS co2Kg "
            + "FROM ActivityLog l JOIN ActivityType t ON l.type_id = t.type_id "
            + "ORDER BY l.log_date DESC, l.log_id DESC")
    List<HistoryRow> getHistory();

    @Query("SELECT c.category_name AS categoryName, "
            + "ROUND(SUM(l.quantity * t.kg_co2_per_unit), 2) AS totalKg "
            + "FROM ActivityLog l "
            + "JOIN ActivityType t ON l.type_id = t.type_id "
            + "JOIN Category c ON t.category_id = c.category_id "
            + "GROUP BY c.category_id, c.category_name "
            + "ORDER BY totalKg DESC")
    List<CategoryTotal> getCategoryTotals();

    @Query("SELECT date(l.log_date, '-6 days', 'weekday 1') AS weekStart, "
            + "ROUND(SUM(l.quantity * t.kg_co2_per_unit), 2) AS totalKg "
            + "FROM ActivityLog l JOIN ActivityType t ON l.type_id = t.type_id "
            + "GROUP BY weekStart ORDER BY weekStart DESC")
    List<WeeklyTotal> getWeeklyTotals();

    @Query("SELECT COUNT(*) FROM ActivityLog")
    int countLogs();

    @Query("DELETE FROM ActivityLog")
    void clearLogs();

    @Query("DELETE FROM ActivityType WHERE type_id = :typeId")
    int deleteType(long typeId);
}

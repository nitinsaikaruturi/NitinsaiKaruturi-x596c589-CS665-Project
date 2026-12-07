package com.nitin.carbontrack;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Room entity for ActivityLog. type_id is a foreign key to ActivityType. */
@Entity(tableName = "ActivityLog",
        foreignKeys = @ForeignKey(entity = ActivityType.class,
                parentColumns = "type_id",
                childColumns = "type_id",
                onDelete = ForeignKey.RESTRICT),
        indices = {@Index(value = "type_id"), @Index(value = "log_date")})
public class ActivityLog {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "log_id")
    public long logId;

    @ColumnInfo(name = "type_id")
    public long typeId;

    /** ISO date text, yyyy-MM-dd (same format as the Check-in 2 SQL). */
    @NonNull
    @ColumnInfo(name = "log_date")
    public String logDate = "";

    @ColumnInfo(name = "quantity")
    public double quantity;

    public static ActivityLog of(long id, long typeId, String logDate, double quantity) {
        ActivityLog l = new ActivityLog();
        l.logId = id;
        l.typeId = typeId;
        l.logDate = logDate;
        l.quantity = quantity;
        return l;
    }
}

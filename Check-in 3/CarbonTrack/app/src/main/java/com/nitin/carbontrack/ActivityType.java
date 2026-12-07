package com.nitin.carbontrack;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Room entity for ActivityType. category_id is a foreign key to Category. */
@Entity(tableName = "ActivityType",
        foreignKeys = @ForeignKey(entity = Category.class,
                parentColumns = "category_id",
                childColumns = "category_id",
                onDelete = ForeignKey.RESTRICT),
        indices = {@Index(value = "name", unique = true),
                   @Index(value = "category_id")})
public class ActivityType {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "type_id")
    public long typeId;

    @NonNull
    @ColumnInfo(name = "name")
    public String name = "";

    @ColumnInfo(name = "category_id")
    public long categoryId;

    @NonNull
    @ColumnInfo(name = "unit")
    public String unit = "";

    @ColumnInfo(name = "kg_co2_per_unit")
    public double kgCo2PerUnit;

    public static ActivityType of(long id, String name, long categoryId, String unit, double factor) {
        ActivityType t = new ActivityType();
        t.typeId = id;
        t.name = name;
        t.categoryId = categoryId;
        t.unit = unit;
        t.kgCo2PerUnit = factor;
        return t;
    }
}

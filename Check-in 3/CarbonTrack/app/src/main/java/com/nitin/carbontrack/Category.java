package com.nitin.carbontrack;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Room entity for the Category table (Check-in 2 schema). */
@Entity(tableName = "Category",
        indices = {@Index(value = "category_name", unique = true)})
public class Category {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "category_id")
    public long categoryId;

    @NonNull
    @ColumnInfo(name = "category_name")
    public String categoryName = "";

    @NonNull
    @ColumnInfo(name = "description")
    public String description = "";

    public static Category of(long id, String name, String description) {
        Category c = new Category();
        c.categoryId = id;
        c.categoryName = name;
        c.description = description;
        return c;
    }
}

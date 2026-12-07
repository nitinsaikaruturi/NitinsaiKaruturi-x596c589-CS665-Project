package com.nitin.carbontrack;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

/**
 * Room database. Queries run on the main thread (allowMainThreadQueries) to keep this
 * course demo simple; the tables hold only a handful of rows.
 */
@Database(entities = {Category.class, ActivityType.class, ActivityLog.class},
        version = 1, exportSchema = false)
public abstract class CarbonDatabase extends RoomDatabase {

    public abstract CarbonDao dao();

    private static volatile CarbonDatabase instance;

    public static CarbonDatabase get(Context context) {
        if (instance == null) {
            synchronized (CarbonDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    CarbonDatabase.class, "carbontrack.db")
                            .allowMainThreadQueries()
                            .addCallback(SEED)
                            .build();
                }
            }
        }
        return instance;
    }

    /** Inserts the Check-in 2 categories and activity types the first time the database is created.
     *  Emission factors are illustrative placeholders, as in Check-in 2. */
    private static final RoomDatabase.Callback SEED = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            db.execSQL("INSERT INTO Category (category_id, category_name, description) VALUES "
                    + "(1, 'Transport', 'Travel-related emissions'), "
                    + "(2, 'Food', 'Food-related emissions'), "
                    + "(3, 'Energy', 'Household energy emissions')");
            db.execSQL("INSERT INTO ActivityType (type_id, name, category_id, unit, kg_co2_per_unit) VALUES "
                    + "(1, 'Car commute', 1, 'km', 0.25), "
                    + "(2, 'Bus ride', 1, 'km', 0.1), "
                    + "(3, 'Beef meal', 2, 'meal', 6.0), "
                    + "(4, 'Veggie meal', 2, 'meal', 0.8), "
                    + "(5, 'Home electricity', 3, 'kWh', 0.4)");
        }
    };
}

package com.nitin.carbontrack;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

/** Summary screen: weekly CO2 totals (Monday-Sunday) and totals per category. */
public class SummaryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        CarbonDao dao = CarbonDatabase.get(this).dao();
        List<WeeklyTotal> weeks = dao.getWeeklyTotals();
        List<CategoryTotal> categories = dao.getCategoryTotals();

        StringBuilder text = new StringBuilder("Weekly totals (Monday to Sunday)\n");
        if (weeks.isEmpty()) {
            text.append("  No entries yet.\n");
        }
        for (WeeklyTotal week : weeks) {
            text.append(String.format(Locale.US, "  Week of %s: %.2f kg CO2%n", week.weekStart, week.totalKg));
        }
        text.append("\nBy category\n");
        if (categories.isEmpty()) {
            text.append("  No entries yet.\n");
        }
        for (CategoryTotal category : categories) {
            text.append(String.format(Locale.US, "  %s: %.2f kg CO2%n", category.categoryName, category.totalKg));
        }
        ((TextView) findViewById(R.id.summaryText)).setText(text.toString());
    }
}

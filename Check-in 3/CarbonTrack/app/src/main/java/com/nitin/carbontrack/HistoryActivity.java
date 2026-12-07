package com.nitin.carbontrack;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** History screen: every log entry with its calculated CO2. */
public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        List<HistoryRow> rows = CarbonDatabase.get(this).dao().getHistory();
        List<String> lines = new ArrayList<>();
        for (HistoryRow row : rows) {
            lines.add(String.format(Locale.US, "%s  |  %s%n%.2f %s  =  %.2f kg CO2",
                    row.logDate, row.name, row.quantity, row.unit, row.co2Kg));
        }
        if (lines.isEmpty()) {
            lines.add("No entries yet.");
        }
        ListView list = findViewById(R.id.historyList);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lines));
    }
}

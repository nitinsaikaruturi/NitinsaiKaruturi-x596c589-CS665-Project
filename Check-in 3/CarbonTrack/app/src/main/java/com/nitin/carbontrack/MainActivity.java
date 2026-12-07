package com.nitin.carbontrack;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Add Log screen: pick an activity, enter a date and quantity, validate, then save through Room. */
public class MainActivity extends AppCompatActivity {

    private CarbonDao dao;
    private Spinner typeSpinner;
    private EditText dateInput;
    private EditText quantityInput;
    private List<TypeOption> options = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dao = CarbonDatabase.get(this).dao();
        typeSpinner = findViewById(R.id.typeSpinner);
        dateInput = findViewById(R.id.dateInput);
        quantityInput = findViewById(R.id.quantityInput);

        dateInput.setText(LocalDate.now().toString());
        loadTypes();

        findViewById(R.id.saveButton).setOnClickListener(v -> saveLog());
        findViewById(R.id.historyButton).setOnClickListener(
                v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.summaryButton).setOnClickListener(
                v -> startActivity(new Intent(this, SummaryActivity.class)));
        findViewById(R.id.demoButton).setOnClickListener(v -> loadDemoData());
    }

    private void loadTypes() {
        options = dao.getTypeOptions();
        List<String> labels = new ArrayList<>();
        for (TypeOption option : options) {
            labels.add(option.name + " (" + option.unit + ")");
        }
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(adapter);
    }

    private void saveLog() {
        int position = typeSpinner.getSelectedItemPosition();
        String dateText = dateInput.getText().toString();
        String quantityText = quantityInput.getText().toString();

        String typeError = (position < 0 || position >= options.size()) ? "Choose an activity." : null;
        String dateError = Validator.validateDate(dateText, LocalDate.now());
        String quantityError = Validator.validateQuantity(quantityText);

        dateInput.setError(dateError);
        quantityInput.setError(quantityError);
        if (typeError != null) {
            Toast.makeText(this, typeError, Toast.LENGTH_SHORT).show();
        }
        if (typeError != null || dateError != null || quantityError != null) {
            return; // invalid input never reaches the database
        }

        ActivityLog log = ActivityLog.of(0, options.get(position).typeId,
                dateText.trim(), Double.parseDouble(quantityText.trim()));
        try {
            dao.insertLog(log);
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
            quantityInput.setText("");
        } catch (SQLiteException e) {
            Toast.makeText(this, "Database rejected the entry: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    /** Replaces the history with the five Check-in 2 sample entries (weekly total 18.9 kg). */
    private void loadDemoData() {
        dao.clearLogs();
        dao.insertLog(ActivityLog.of(0, 1, "2026-09-28", 20));
        dao.insertLog(ActivityLog.of(0, 3, "2026-09-28", 1));
        dao.insertLog(ActivityLog.of(0, 5, "2026-09-29", 12));
        dao.insertLog(ActivityLog.of(0, 2, "2026-09-30", 15));
        dao.insertLog(ActivityLog.of(0, 4, "2026-10-01", 2));
        Toast.makeText(this, "Demo data loaded", Toast.LENGTH_SHORT).show();
    }
}

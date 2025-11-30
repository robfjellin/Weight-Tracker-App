package com.example.weighttracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private int userId;
    private String userEmail;

    private TextInputEditText weightEditText;
    private TextInputEditText dateEditText;
    private TextInputEditText notesEditText;
    private RecyclerView weightHistoryRecyclerView;
    private WeightHistoryAdapter weightHistoryAdapter;
    private TextView lastWeightValue;
    private TextView lastWeightDate;
    private LineChart weightTrendChart;

    // Header TextViews for sorting
    private TextView dateHeader;
    private TextView weightHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Get user information from intent
        userId = getIntent().getIntExtra("USER_ID", -1);
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        if (userId == -1) {
            // No valid user ID, go back to login
            Toast.makeText(this, "Session error. Please login again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginRegisterActivity.class));
            finish();
            return;
        }

        // Initialize database helper
        databaseHelper = new DatabaseHelper(this);

        // Initialize UI components
        lastWeightValue = findViewById(R.id.lastWeightValue);
        lastWeightDate = findViewById(R.id.lastWeightDate);
        weightEditText = findViewById(R.id.weightEditText);
        dateEditText = findViewById(R.id.dateEditText);
        notesEditText = findViewById(R.id.notesEditText);
        Button saveWeightButton = findViewById(R.id.saveWeightButton);
        Button notificationsButton = findViewById(R.id.notificationsButton);
        Button refreshButton = findViewById(R.id.refreshButton);
        ImageButton settingsButton = findViewById(R.id.settingsButton);
        weightTrendChart = findViewById(R.id.chartWeightTrend);

        // Initialize TextViews for sorting
        dateHeader = findViewById(R.id.dateHeader);
        weightHeader = findViewById(R.id.weightHeader);

        // Set up weight history RecyclerView
        weightHistoryRecyclerView = findViewById(R.id.weightHistoryRecyclerView);
        weightHistoryAdapter = new WeightHistoryAdapter(this);
        weightHistoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        weightHistoryRecyclerView.setAdapter(weightHistoryAdapter);

        // Set today's date in the date field eventually allow user to modify entry date
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
        dateEditText.setText(sdf.format(new Date()));

        // Load weight history
        loadWeightEntries();
        loadWeightTrendChart();

        // Set up save weight button
        saveWeightButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveWeightEntry();
            }
        });

        // Set up refresh button
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadWeightEntries();
                loadWeightTrendChart();
                Toast.makeText(MainActivity.this, "Data refreshed", Toast.LENGTH_SHORT).show();
            }
        });

        // Setup settings button to navigate to notification settings
        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, NotificationsSettingsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("USER_EMAIL", userEmail);
                startActivity(intent);
            }
        });

        // Setup notifications button to navigate to notification settings
        notificationsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, NotificationsSettingsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("USER_EMAIL", userEmail);
                startActivity(intent);
            }
        });

        // Set up date header click listener for sorting
        dateHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                weightHistoryAdapter.sortByDate();
                updateHeaderIndicators();
            }
        });

        // Set up weight header click listener for sorting
        weightHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                weightHistoryAdapter.sortByWeight();
                updateHeaderIndicators();
            }
        });
    }

    // Load all weight entries
    public void loadWeightEntries() {
        List<WeightEntry> entries = databaseHelper.getUserWeightEntries(userId);
        weightHistoryAdapter.setWeightEntries(entries);

        // Update last weight display
        if (!entries.isEmpty()) {
            WeightEntry latestEntry = entries.get(0); // First entry is the newest (ordered by date DESC)
            lastWeightValue.setText(String.format(Locale.getDefault(), "%.1f lbs", latestEntry.getWeight()));

            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            lastWeightDate.setText(sdf.format(latestEntry.getDate()));
        } else {
            lastWeightValue.setText("No data");
            lastWeightDate.setText("Add your first weight entry");
        }
    }

    // Load and display weight chart
    private void loadWeightTrendChart() {
        List<WeightEntry> weightData = databaseHelper.getUserWeightEntries(userId);

        List<Entry> entries = new ArrayList<>();

        // Descending loop for proper chart formatting
        for (int i = weightData.size() - 1; i >= 0; i--) {
            WeightEntry entry = weightData.get(i);

            int j = weightData.size() - 1 - i;
            entries.add(new Entry(j, entry.getWeight()));
        }

        if (entries.isEmpty()) {
            weightTrendChart.clear();
            weightTrendChart.setNoDataText("No weight data available to display chart.");
            weightTrendChart.invalidate();
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Weight");

        // Customize the line for better visibility
        dataSet.setColor(Color.parseColor("#42A5F5"));
        dataSet.setLineWidth(3f);
        dataSet.setDrawCircles(true);
        dataSet.setCircleColor(Color.parseColor("#1565C0"));
        dataSet.setCircleRadius(4f);
        dataSet.setDrawValues(false);

        LineData lineData = new LineData(dataSet);

        weightTrendChart.setData(lineData);

        // Refresh the chart
        weightTrendChart.invalidate();
    }

    private void saveWeightEntry() {
        String weightStr = weightEditText.getText().toString().trim();
        String dateStr = dateEditText.getText().toString().trim();
        String notes = notesEditText.getText().toString().trim();

        if (weightStr.isEmpty()) {
            Toast.makeText(this, "Please enter weight", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert inputs
        float weight;
        Date date;

        try {
            weight = Float.parseFloat(weightStr);

            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
            date = sdf.parse(dateStr);

            if (date == null) {
                date = new Date(); // If Parser doesn't work use current
            }
        } catch (Exception e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update DB
        long result = databaseHelper.addWeightEntry(userId, weight, date, notes);

        if (result > 0) {
            Toast.makeText(this, "Weight entry saved", Toast.LENGTH_SHORT).show();
            weightEditText.setText("");
            notesEditText.setText("");

            // Refresh the history and chart
            loadWeightEntries();
            loadWeightTrendChart();
        } else {
            Toast.makeText(this, "Failed to save weight entry", Toast.LENGTH_SHORT).show();
        }
    }

    // Update header indicators to show current ascending/descending
    private void updateHeaderIndicators() {
        // Reset headers to default text
        String dateText = "Date";
        String weightText = "Weight";

        // Get current sort field and order
        WeightHistoryAdapter.SortField sortField = weightHistoryAdapter.getCurrentSortField();
        WeightHistoryAdapter.SortOrder sortOrder = weightHistoryAdapter.getCurrentSortOrder();

        // Add indicator based on current sort
        if (sortField == WeightHistoryAdapter.SortField.DATE) {
            if (sortOrder == WeightHistoryAdapter.SortOrder.ASCENDING) {
                dateText = "Date ▲";
            } else {
                dateText = "Date ▼";
            }
        } else if (sortField == WeightHistoryAdapter.SortField.WEIGHT) {
            if (sortOrder == WeightHistoryAdapter.SortOrder.ASCENDING) {
                weightText = "Weight ▲";
            } else {
                weightText = "Weight ▼";
            }
        }

        // Update the header text views
        dateHeader.setText(dateText);
        weightHeader.setText(weightText);
    }
}
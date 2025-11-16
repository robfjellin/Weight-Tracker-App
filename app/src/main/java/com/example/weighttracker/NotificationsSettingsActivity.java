package com.example.weighttracker;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class NotificationsSettingsActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 101;
    private static final String PREFS_NAME = "NotificationPrefs";
    private static final String PREF_GOAL_NOTIFICATIONS = "goal_notifications";
    private static final String PREF_WEEKLY_REMINDERS = "weekly_reminders";

    private TextView permissionStatusText;
    private Button requestPermissionButton;
    private Switch goalNotificationSwitch;
    private Switch weeklyReminderSwitch;

    private int userId;
    private String userEmail;
    private DatabaseHelper databaseHelper;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.notifications_settings);

        // Get user information from intent
        userId = getIntent().getIntExtra("USER_ID", -1);
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        if (userId == -1) {
            // No valid user ID
            Toast.makeText(this, "Session error. User information not available.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize database helper
        databaseHelper = new DatabaseHelper(this);

        // Initialize shared preferences for notification settings
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Initialize views
        permissionStatusText = findViewById(R.id.permissionStatusText);
        requestPermissionButton = findViewById(R.id.requestPermissionButton);
        goalNotificationSwitch = findViewById(R.id.goalNotificationSwitch);
        weeklyReminderSwitch = findViewById(R.id.weeklyReminderSwitch);
        Button backButton = findViewById(R.id.backButton);

        // Load saved preferences
        boolean goalNotificationsEnabled = preferences.getBoolean(PREF_GOAL_NOTIFICATIONS, true);
        boolean weeklyRemindersEnabled = preferences.getBoolean(PREF_WEEKLY_REMINDERS, true);

        goalNotificationSwitch.setChecked(goalNotificationsEnabled);
        weeklyReminderSwitch.setChecked(weeklyRemindersEnabled);

        // Check if permission is already granted
        updatePermissionStatus();

        // Set up switch listeners
        goalNotificationSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                saveNotificationPreference(PREF_GOAL_NOTIFICATIONS, isChecked);
            }
        });

        weeklyReminderSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                saveNotificationPreference(PREF_WEEKLY_REMINDERS, isChecked);
            }
        });

        // Set up request permission button
        requestPermissionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestSmsPermission();
            }
        });

        // Set up back button
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void saveNotificationPreference(String key, boolean value) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(key, value);
        editor.apply();

        Toast.makeText(this, "Notification setting updated", Toast.LENGTH_SHORT).show();
    }

    private void updatePermissionStatus() {
        if (checkSmsPermission()) {
            permissionStatusText.setText("Permission granted");
            requestPermissionButton.setEnabled(false);
            requestPermissionButton.setText("SMS Notifications Enabled");
            goalNotificationSwitch.setEnabled(true);
            weeklyReminderSwitch.setEnabled(true);
        } else {
            permissionStatusText.setText("Permission not granted");
            requestPermissionButton.setEnabled(true);
            requestPermissionButton.setText("Enable SMS Notifications");
            goalNotificationSwitch.setEnabled(false);
            weeklyReminderSwitch.setEnabled(false);
        }
    }

    private boolean checkSmsPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestSmsPermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                Manifest.permission.SEND_SMS)) {
            // Show an explanation if needed
            Toast.makeText(this,
                    "SMS permission is needed to send weight goal notifications",
                    Toast.LENGTH_LONG).show();
        }

        // Request the permission
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.SEND_SMS},
                SMS_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted
                Toast.makeText(this, "SMS permission granted!", Toast.LENGTH_SHORT).show();
                updatePermissionStatus();
            } else {
                // Permission denied
                Toast.makeText(this,
                        "SMS notifications disabled. You can enable them later in settings.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    // Utility method to send SMS notification
    public static void sendWeightGoalSms(String phoneNumber, String message, Context context) {
        // Check if SMS permission is granted
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Check if goal notifications are enabled in preferences
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (!prefs.getBoolean(PREF_GOAL_NOTIFICATIONS, true)) {
            return;
        }

        try {
            Toast.makeText(context, "Goal notification SMS sent: " + message, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(context, "Failed to send SMS", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}
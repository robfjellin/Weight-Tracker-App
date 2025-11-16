package com.example.weighttracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class LoginRegisterActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.login_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginContainer), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize database helper
        databaseHelper = new DatabaseHelper(this);

        // Initialize UI elements
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        Button loginButton = findViewById(R.id.loginButton);
        Button createAccountButton = findViewById(R.id.createAccountButton);

        // Setup login button
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                login();
            }
        });

        // Setup create account button
        createAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createAccount();
            }
        });
    }

    private void login() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        // Validate input
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if user exists in database
        if (databaseHelper.checkUser(email, password)) {
            // Get user ID for the session
            int userId = databaseHelper.getUserId(email);

            // Create intent to move to MainActivity
            Intent intent = new Intent(LoginRegisterActivity.this, MainActivity.class);
            // Pass the user ID to MainActivity
            intent.putExtra("USER_ID", userId);
            intent.putExtra("USER_EMAIL", email);
            startActivity(intent);
            finish(); // Close login activity
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }
    }

    private void createAccount() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        // Validate input
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if password is strong enough will add stronger requirements later
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create user in database
        long userId = databaseHelper.addUser(email, password);

        if (userId > 0) {
            Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show();

            // Create intent to move to MainActivity
            Intent intent = new Intent(LoginRegisterActivity.this, MainActivity.class);
            // Pass the user ID to MainActivity
            intent.putExtra("USER_ID", (int)userId);
            intent.putExtra("USER_EMAIL", email);
            startActivity(intent);
            finish(); // Close login activity
        } else {
            Toast.makeText(this, "Failed to create account. Email may already be in use.", Toast.LENGTH_SHORT).show();
        }
    }
}
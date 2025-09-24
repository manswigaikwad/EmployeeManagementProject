package com.example.employeemanagementproject.activities;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Locale;

import com.bumptech.glide.Glide;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.database.DatabaseHelper;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileActivity extends AppCompatActivity {
    private ImageView profileImageView;
    private TextInputEditText nameEditText;
    private TextInputEditText emailEditText;
    private TextInputEditText phoneEditText;
    private TextInputEditText departmentEditText;
    private TextInputEditText designationEditText;
    private TextView employeeIdTextView;
    private TextView joiningDateTextView;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Profile");
        }

        databaseHelper = new DatabaseHelper(this);

        // Initialize views
        initializeViews();
        
        // Load profile data
        loadProfileData();

        // Handle back button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void initializeViews() {
        profileImageView = findViewById(R.id.profileImageView);
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        departmentEditText = findViewById(R.id.departmentEditText);
        designationEditText = findViewById(R.id.designationEditText);
        employeeIdTextView = findViewById(R.id.employeeIdTextView);
        joiningDateTextView = findViewById(R.id.joiningDateTextView);
    }

    private void loadProfileData() {
        // Get current user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("EMS", MODE_PRIVATE);
        int userId = prefs.getInt("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Cursor cursor = null;
        try {
            // Query the database for user information
            String[] columns = {
                DatabaseHelper.KEY_ID,
                DatabaseHelper.KEY_NAME,
                DatabaseHelper.KEY_EMAIL,
                DatabaseHelper.KEY_PHONE,
                DatabaseHelper.KEY_DEPARTMENT,
                DatabaseHelper.KEY_DESIGNATION,
                DatabaseHelper.KEY_JOIN_DATE
            };

            String selection = DatabaseHelper.KEY_ID + " = ?";
            String[] selectionArgs = {String.valueOf(userId)};

            cursor = databaseHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_EMPLOYEES,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
            );

            if (cursor != null && cursor.moveToFirst()) {
                // Load profile image
                Glide.with(this)
                    .load(R.drawable.ic_profile_placeholder)
                    .circleCrop()
                    .into(profileImageView);

                // Get column indices with error checking
                int nameIndex = cursor.getColumnIndex(DatabaseHelper.KEY_NAME);
                int emailIndex = cursor.getColumnIndex(DatabaseHelper.KEY_EMAIL);
                int phoneIndex = cursor.getColumnIndex(DatabaseHelper.KEY_PHONE);
                int departmentIndex = cursor.getColumnIndex(DatabaseHelper.KEY_DEPARTMENT);
                int designationIndex = cursor.getColumnIndex(DatabaseHelper.KEY_DESIGNATION);
                int idIndex = cursor.getColumnIndex(DatabaseHelper.KEY_ID);
                int joinDateIndex = cursor.getColumnIndex(DatabaseHelper.KEY_JOIN_DATE);

                // Validate column indices
                if (nameIndex == -1 || emailIndex == -1 || phoneIndex == -1 || 
                    departmentIndex == -1 || designationIndex == -1 || 
                    idIndex == -1 || joinDateIndex == -1) {
                    throw new IllegalStateException("One or more required columns not found in database");
                }

                // Set user data with null checks
                String name = cursor.getString(nameIndex);
                String email = cursor.getString(emailIndex);
                String phone = cursor.getString(phoneIndex);
                String department = cursor.getString(departmentIndex);
                String designation = cursor.getString(designationIndex);
                String empId = "EMP" + String.format("%03d", cursor.getInt(idIndex));
                long joiningDateMillis = cursor.getLong(joinDateIndex);

                // Format joining date
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

                // Update UI with null checks
                nameEditText.setText(name != null ? name : "");
                emailEditText.setText(email != null ? email : "");
                phoneEditText.setText(phone != null ? phone : "");
                departmentEditText.setText(department != null ? department : "");
                designationEditText.setText(designation != null ? designation : "");
                employeeIdTextView.setText(empId);
                joiningDateTextView.setText(dateFormat.format(joiningDateMillis));
            } else {
                Toast.makeText(this, "Error: User data not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
} 
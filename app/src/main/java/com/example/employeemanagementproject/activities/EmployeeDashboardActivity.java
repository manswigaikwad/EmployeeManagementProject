package com.example.employeemanagementproject.activities;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.database.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EmployeeDashboardActivity extends AppCompatActivity 
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private DatabaseHelper databaseHelper;
    private MaterialButton btnCheckIn, btnCheckOut, btnFaceAttendance;
    private TextView tvEmployeeName, tvDesignation;
    private int userId;
    private String userName, userEmail, userDesignation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_dashboard);

        try {
            // Initialize database helper
            databaseHelper = new DatabaseHelper(this);

            // Get user ID from shared preferences
            SharedPreferences prefs = getSharedPreferences("EMS", MODE_PRIVATE);
            userId = prefs.getInt("USER_ID", -1);
            
            if (userId == -1) {
                // User not logged in, redirect to login
                Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();
                return;
            }

            // Load user data
            loadUserData();

            // Initialize views
            initViews();

            // Setup toolbar and navigation drawer
            setupNavigation();

            // Setup attendance buttons
            setupAttendanceButtons();

            // Load tasks
            loadTasks();
            
        } catch (Exception e) {
            Log.e("EmployeeDashboard", "Error in onCreate: " + e.getMessage());
            Toast.makeText(this, "Error loading dashboard. Please try again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
        }
    }

    private void loadUserData() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = databaseHelper.getReadableDatabase();
            String[] columns = {
                DatabaseHelper.KEY_NAME,
                DatabaseHelper.KEY_EMAIL,
                DatabaseHelper.KEY_DESIGNATION
            };
            String selection = DatabaseHelper.KEY_ID + " = ?";
            String[] selectionArgs = {String.valueOf(userId)};

            cursor = db.query(
                DatabaseHelper.TABLE_EMPLOYEES,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
            );

            if (cursor != null && cursor.moveToFirst()) {
                userName = cursor.getString(cursor.getColumnIndex(DatabaseHelper.KEY_NAME));
                userEmail = cursor.getString(cursor.getColumnIndex(DatabaseHelper.KEY_EMAIL));
                userDesignation = cursor.getString(cursor.getColumnIndex(DatabaseHelper.KEY_DESIGNATION));
                
                if (userName == null || userEmail == null || userDesignation == null) {
                    throw new Exception("Invalid user data found in database");
                }
            } else {
                throw new Exception("User not found in database");
            }
        } catch (Exception e) {
            Log.e("EmployeeDashboard", "Error loading user data: " + e.getMessage());
            Toast.makeText(this, "Error loading user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            redirectToLogin();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    private void initViews() {
        try {
            drawerLayout = findViewById(R.id.drawerLayout);
            navigationView = findViewById(R.id.navigationView);
            btnCheckIn = findViewById(R.id.btnCheckIn);
            btnCheckOut = findViewById(R.id.btnCheckOut);
            btnFaceAttendance = findViewById(R.id.btnFaceAttendance);
            tvEmployeeName = findViewById(R.id.tvEmployeeName);
            tvDesignation = findViewById(R.id.tvDesignation);

            // Set user data
            if (userName != null && userDesignation != null) {
                tvEmployeeName.setText(userName);
                tvDesignation.setText(userDesignation);

                // Set navigation header data
                View headerView = navigationView.getHeaderView(0);
                if (headerView != null) {
                    TextView tvNavName = headerView.findViewById(R.id.tvNavName);
                    TextView tvNavEmail = headerView.findViewById(R.id.tvNavEmail);
                    if (tvNavName != null && tvNavEmail != null) {
                        tvNavName.setText(userName);
                        tvNavEmail.setText(userEmail);
                    }
                }
            } else {
                Log.e("EmployeeDashboard", "User data is null");
                Toast.makeText(this, "Error: User data is missing", Toast.LENGTH_SHORT).show();
                redirectToLogin();
            }
        } catch (Exception e) {
            Log.e("EmployeeDashboard", "Error initializing views: " + e.getMessage());
            Toast.makeText(this, "Error initializing dashboard", Toast.LENGTH_SHORT).show();
            redirectToLogin();
        }
    }

    private void redirectToLogin() {
        // Clear session data
        getSharedPreferences("EMS", MODE_PRIVATE)
            .edit()
            .clear()
            .apply();

        // Redirect to login
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setupNavigation() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);
    }

    private void setupAttendanceButtons() {
        // Check if already checked in today
        if (isCheckedInToday()) {
            btnCheckIn.setEnabled(false);
            btnCheckOut.setEnabled(true);
            btnFaceAttendance.setEnabled(false);
        }

        btnCheckIn.setOnClickListener(v -> performCheckIn());
        btnCheckOut.setOnClickListener(v -> performCheckOut());
        btnFaceAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(this, AttendanceActivity.class);
            startActivity(intent);
        });
    }

    private boolean isCheckedInToday() {
        try {
            SQLiteDatabase db = databaseHelper.getReadableDatabase();
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            
            String selection = DatabaseHelper.KEY_EMPLOYEE_ID + " = ? AND date(" + DatabaseHelper.KEY_DATE + ") = date(?) AND " + 
                             DatabaseHelper.KEY_CHECK_OUT + " IS NULL";
            String[] selectionArgs = {String.valueOf(userId), today};
            
            Cursor cursor = db.query(
                DatabaseHelper.TABLE_ATTENDANCE,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
            );

            boolean isCheckedIn = cursor != null && cursor.getCount() > 0;
            if (cursor != null) {
                cursor.close();
            }
            return isCheckedIn;
        } catch (Exception e) {
            Log.e("EmployeeDashboard", "Error checking attendance status: " + e.getMessage());
            return false;
        }
    }

    private void performCheckIn() {
        try {
            SQLiteDatabase db = databaseHelper.getWritableDatabase();
            ContentValues values = new ContentValues();

            String currentTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            values.put(DatabaseHelper.KEY_EMPLOYEE_ID, userId);
            values.put(DatabaseHelper.KEY_DATE, today);
            values.put(DatabaseHelper.KEY_CHECK_IN, currentTime);
            values.put(DatabaseHelper.KEY_STATUS, "present");
            values.put(DatabaseHelper.KEY_TIME, System.currentTimeMillis());

            long result = db.insert(DatabaseHelper.TABLE_ATTENDANCE, null, values);
            if (result != -1) {
                Toast.makeText(this, "Checked in successfully", Toast.LENGTH_SHORT).show();
                btnCheckIn.setEnabled(false);
                btnCheckOut.setEnabled(true);
                btnFaceAttendance.setEnabled(false);
            } else {
                Toast.makeText(this, "Check-in failed", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("EmployeeDashboard", "Error during check-in: " + e.getMessage());
            Toast.makeText(this, "Error during check-in", Toast.LENGTH_SHORT).show();
        }
    }

    private void performCheckOut() {
        try {
            SQLiteDatabase db = databaseHelper.getWritableDatabase();
            ContentValues values = new ContentValues();

            String currentTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            values.put(DatabaseHelper.KEY_CHECK_OUT, currentTime);

            String selection = DatabaseHelper.KEY_EMPLOYEE_ID + " = ? AND date(" + DatabaseHelper.KEY_DATE + ") = date(?) AND " + 
                             DatabaseHelper.KEY_CHECK_OUT + " IS NULL";
            String[] selectionArgs = {String.valueOf(userId), today};

            int result = db.update(DatabaseHelper.TABLE_ATTENDANCE, values, selection, selectionArgs);
            if (result > 0) {
                Toast.makeText(this, "Checked out successfully", Toast.LENGTH_SHORT).show();
                btnCheckIn.setEnabled(false);
                btnCheckOut.setEnabled(false);
                btnFaceAttendance.setEnabled(false);
            } else {
                Toast.makeText(this, "Check-out failed", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("EmployeeDashboard", "Error during check-out: " + e.getMessage());
            Toast.makeText(this, "Error during check-out", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadTasks() {
        RecyclerView rvTasks = findViewById(R.id.rvTasks);
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        // TODO: Implement TaskAdapter and load tasks from database
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_attendance) {
            startActivity(new Intent(this, AttendanceHistoryActivity.class));
        } else if (id == R.id.nav_tasks) {
            startActivity(new Intent(this, TasksActivity.class));
        } else if (id == R.id.nav_leave) {
            startActivity(new Intent(this, LeaveApplicationActivity.class));
        } else if (id == R.id.nav_payslip) {
            startActivity(new Intent(this, PayslipActivity.class));
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_logout) {
            // Clear session and redirect to login
            getSharedPreferences("EMS", MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
} 
package com.example.employeemanagementproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import com.example.employeemanagementproject.R;
// Temporarily comment out Firebase import
// import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity implements View.OnClickListener {
    private CardView employeesCard, leaveRequestsCard, payrollCard, reportsCard;
    // Temporarily comment out Firebase Auth
    // private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Temporarily comment out Firebase Auth initialization
        // firebaseAuth = FirebaseAuth.getInstance();

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Admin Dashboard");
        }

        // Initialize views
        initializeViews();
        
        // Set click listeners
        setClickListeners();
    }

    private void initializeViews() {
        employeesCard = findViewById(R.id.employeesCard);
        leaveRequestsCard = findViewById(R.id.leaveRequestsCard);
        payrollCard = findViewById(R.id.payrollCard);
        reportsCard = findViewById(R.id.reportsCard);
    }

    private void setClickListeners() {
        employeesCard.setOnClickListener(this);
        leaveRequestsCard.setOnClickListener(this);
        payrollCard.setOnClickListener(this);
        reportsCard.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        Intent intent = null;
        
        if (view.getId() == R.id.employeesCard) {
            // TODO: Navigate to Employees Management
            // intent = new Intent(this, EmployeeManagementActivity.class);
        } else if (view.getId() == R.id.leaveRequestsCard) {
            // TODO: Navigate to Leave Requests Management
            // intent = new Intent(this, LeaveRequestsActivity.class);
        } else if (view.getId() == R.id.payrollCard) {
            // TODO: Navigate to Payroll Management
            // intent = new Intent(this, PayrollManagementActivity.class);
        } else if (view.getId() == R.id.reportsCard) {
            // TODO: Navigate to Reports
            // intent = new Intent(this, ReportsActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void signOut() {
        // Temporarily modified to work without Firebase
        // firebaseAuth.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
} 
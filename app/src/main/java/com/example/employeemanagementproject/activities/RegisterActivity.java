package com.example.employeemanagementproject.activities;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.database.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.example.employeemanagementproject.databinding.ActivityRegisterBinding;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPhone, tilDepartment, tilDesignation, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPhone, etDesignation, etPassword, etConfirmPassword;
    private AutoCompleteTextView actvDepartment;
    private MaterialButton btnRegister;
    private DatabaseHelper databaseHelper;
    private ActivityRegisterBinding binding;

    private static final String[] DEPARTMENTS = new String[]{
            "HR", "IT", "Finance", "Marketing", "Operations", "Sales"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Setup toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Handle back button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });

        databaseHelper = new DatabaseHelper(this);
        setupViews();
        setupDepartmentDropdown(); // <-- IMPORTANT: call this here
        setupListeners();
    }

    private void setupViews() {
        tilName = binding.tilName;
        tilEmail = binding.tilEmail;
        tilPhone = binding.tilPhone;
        tilDepartment = binding.tilDepartment;
        tilDesignation = binding.tilDesignation;
        tilPassword = binding.tilPassword;
        tilConfirmPassword = binding.tilConfirmPassword;

        etName = binding.etName;
        etEmail = binding.etEmail;
        etPhone = binding.etPhone;
        actvDepartment = binding.actvDepartment;
        etDesignation = binding.etDesignation;
        etPassword = binding.etPassword;
        etConfirmPassword = binding.etConfirmPassword;
        btnRegister = binding.btnRegister;

        binding.tvLogin.setOnClickListener(v -> finish());
    }

    private void setupDepartmentDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                DEPARTMENTS
        );
        actvDepartment.setAdapter(adapter);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> {
            if (validateInputs()) {
                performRegistration();
            }
        });
    }

    private boolean validateInputs() {
        boolean isValid = true;

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String department = actvDepartment.getText().toString().trim();
        String designation = etDesignation.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            tilName.setError("Name is required");
            isValid = false;
        } else {
            tilName.setError(null);
        }

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Email is required");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Invalid email format");
            isValid = false;
        } else {
            tilEmail.setError(null);
        }

        if (TextUtils.isEmpty(phone)) {
            tilPhone.setError("Phone number is required");
            isValid = false;
        } else if (phone.length() < 10) {
            tilPhone.setError("Invalid phone number");
            isValid = false;
        } else {
            tilPhone.setError(null);
        }

        if (TextUtils.isEmpty(department)) {
            tilDepartment.setError("Department is required");
            isValid = false;
        } else {
            tilDepartment.setError(null);
        }

        if (TextUtils.isEmpty(designation)) {
            tilDesignation.setError("Designation is required");
            isValid = false;
        } else {
            tilDesignation.setError(null);
        }

        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            tilPassword.setError(null);
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError("Please confirm password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match");
            isValid = false;
        } else {
            tilConfirmPassword.setError(null);
        }

        return isValid;
    }

    private void performRegistration() {
        SQLiteDatabase db = null;
        try {
            db = databaseHelper.getWritableDatabase();
            db.beginTransaction();

            ContentValues values = new ContentValues();
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String department = actvDepartment.getText().toString().trim();
            String designation = etDesignation.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (!isValidEmail(email)) {
                Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidPhone(phone)) {
                Toast.makeText(this, "Invalid phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            values.put(DatabaseHelper.KEY_NAME, name);
            values.put(DatabaseHelper.KEY_EMAIL, email);
            values.put(DatabaseHelper.KEY_PHONE, phone);
            values.put(DatabaseHelper.KEY_DEPARTMENT, department);
            values.put(DatabaseHelper.KEY_DESIGNATION, designation);
            values.put(DatabaseHelper.KEY_PASSWORD, password);
            values.put(DatabaseHelper.KEY_ROLE, "employee"); // Default role
            values.put(DatabaseHelper.KEY_JOIN_DATE, System.currentTimeMillis());

            if (isEmailExists(db, email)) {
                Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show();
                return;
            }

            long result = db.insertOrThrow(DatabaseHelper.TABLE_EMPLOYEES, null, values);
            if (result != -1) {
                db.setTransactionSuccessful();
                Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finishAffinity();
            } else {
                Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Registration error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            if (db != null) {
                if (db.inTransaction()) {
                    db.endTransaction();
                }
            }
        }
    }

    private boolean isEmailExists(SQLiteDatabase db, String email) {
        Cursor cursor = null;
        try {
            String[] columns = {DatabaseHelper.KEY_ID};
            String selection = DatabaseHelper.KEY_EMAIL + " = ?";
            String[] selectionArgs = {email};

            cursor = db.query(DatabaseHelper.TABLE_EMPLOYEES, columns, selection, selectionArgs, null, null, null);
            return cursor != null && cursor.getCount() > 0;
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidPhone(String phone) {
        return phone.length() >= 10 && phone.matches("\\d+");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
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
}

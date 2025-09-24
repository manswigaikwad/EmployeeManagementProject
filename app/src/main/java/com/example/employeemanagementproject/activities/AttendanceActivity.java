package com.example.employeemanagementproject.activities;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.core.Camera;
import androidx.camera.core.UseCaseGroup;
import androidx.camera.core.ImageCapture;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.database.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.common.util.concurrent.ListenableFuture;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import android.content.ContentValues;
import android.util.Size;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

public class AttendanceActivity extends AppCompatActivity {
    private static final int PERMISSION_REQUEST_CAMERA = 1001;
    
    private PreviewView previewView;
    private MaterialCardView employeeInfoCard;
    private TextView employeeNameText, employeeIdText, departmentText, statusText;
    private MaterialButton markAttendanceButton;
    private DatabaseHelper databaseHelper;
    private ProcessCameraProvider cameraProvider;
    private ImageCapture imageCapture;
    private Camera camera;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Face Attendance");
        }

        initializeViews();
        
        // Check and request camera permission
        if (checkCameraPermission()) {
            startCamera();
        } else {
            requestCameraPermission();
        }
    }

    private void initializeViews() {
        previewView = findViewById(R.id.previewView);
        employeeInfoCard = findViewById(R.id.employeeInfoCard);
        employeeNameText = findViewById(R.id.employeeNameText);
        employeeIdText = findViewById(R.id.employeeIdText);
        departmentText = findViewById(R.id.departmentText);
        statusText = findViewById(R.id.statusText);
        markAttendanceButton = findViewById(R.id.markAttendanceButton);
        
        databaseHelper = new DatabaseHelper(this);
        
        employeeInfoCard.setVisibility(View.GONE);
        
        // Set PreviewView scaleType for better preview
        previewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        
        markAttendanceButton.setOnClickListener(v -> markAttendance());
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            new String[]{Manifest.permission.CAMERA},
            PERMISSION_REQUEST_CAMERA
        );
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = 
            ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraPreview();
            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Error starting camera: " + e.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindCameraPreview() {
        try {
            // Unbind all previous use cases
            if (cameraProvider != null) {
                cameraProvider.unbindAll();
            }

            // Configure Preview with high resolution
            Preview preview = new Preview.Builder()
                .setTargetResolution(new Size(1280, 720))
                .build();

            // Configure Camera Selector for front camera
            CameraSelector cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                .build();

            // Set up preview view
            preview.setSurfaceProvider(previewView.getSurfaceProvider());

            // Bind use cases to lifecycle
            camera = cameraProvider.bindToLifecycle(
                (LifecycleOwner) this,
                cameraSelector,
                preview
            );

            // Show the mark attendance button
            markAttendanceButton.setVisibility(View.VISIBLE);
            
        } catch (Exception e) {
            Toast.makeText(this, "Error binding camera preview: " + e.getMessage(),
                Toast.LENGTH_SHORT).show();
        }
    }

    private void markAttendance() {
        SharedPreferences prefs = getSharedPreferences("EMS", MODE_PRIVATE);
        int userId = prefs.getInt("USER_ID", -1);

        if (userId != -1) {
            try {
                // Ensure attendance table exists and is valid
                databaseHelper.ensureAttendanceTable();
                
                // Get current date and time
                long currentTime = System.currentTimeMillis();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                String currentDate = dateFormat.format(new Date(currentTime));
                
                // First check if attendance already marked for today
                String checkQuery = "SELECT " + DatabaseHelper.KEY_ID + 
                    " FROM " + DatabaseHelper.TABLE_ATTENDANCE +
                    " WHERE " + DatabaseHelper.KEY_EMPLOYEE_ID + " = ? " +
                    " AND date(" + DatabaseHelper.KEY_DATE + ") = date(?)";
                
                Cursor checkCursor = databaseHelper.getReadableDatabase().rawQuery(
                    checkQuery,
                    new String[]{String.valueOf(userId), currentDate}
                );

                if (checkCursor != null && checkCursor.moveToFirst()) {
                    Toast.makeText(this, "Attendance already marked for today!", Toast.LENGTH_LONG).show();
                    checkCursor.close();
                    return;
                }
                if (checkCursor != null) {
                    checkCursor.close();
                }
                
                // Get employee details
                String empQuery = "SELECT " + DatabaseHelper.KEY_NAME + ", " + 
                    DatabaseHelper.KEY_DEPARTMENT +
                    " FROM " + DatabaseHelper.TABLE_EMPLOYEES +
                    " WHERE " + DatabaseHelper.KEY_ID + " = ?";
                
                Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(
                    empQuery,
                    new String[]{String.valueOf(userId)}
                );

                if (cursor != null && cursor.moveToFirst()) {
                    String name = cursor.getString(0);
                    String department = cursor.getString(1);
                    String empId = "EMP" + String.format("%03d", userId);

                    // Format current time for display
                    SimpleDateFormat displayFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    String displayDateTime = displayFormat.format(new Date(currentTime));

                    // Begin transaction
                    SQLiteDatabase db = databaseHelper.getWritableDatabase();
                    db.beginTransaction();
                    try {
                        // Insert attendance record
                        ContentValues values = new ContentValues();
                        values.put(DatabaseHelper.KEY_EMPLOYEE_ID, userId);
                        values.put(DatabaseHelper.KEY_DATE, displayDateTime);
                        values.put(DatabaseHelper.KEY_STATUS, "PRESENT");
                        values.put(DatabaseHelper.KEY_TIME, currentTime);

                        long result = db.insert(DatabaseHelper.TABLE_ATTENDANCE, null, values);

                        if (result != -1) {
                            db.setTransactionSuccessful();
                            
                            // Update UI
                            employeeNameText.setText("Name: " + name);
                            employeeIdText.setText("ID: " + empId);
                            departmentText.setText("Department: " + department);
                            statusText.setText("✓ PRESENT\nMarked on: " + displayDateTime);
                            
                            employeeInfoCard.setVisibility(View.VISIBLE);
                            markAttendanceButton.setEnabled(false);
                            markAttendanceButton.setText("Attendance Marked");

                            Toast.makeText(this, "Employee is present! Attendance marked successfully!", 
                                Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "Failed to mark attendance. Please try again.", 
                                Toast.LENGTH_SHORT).show();
                        }
                    } finally {
                        db.endTransaction();
                    }
                    cursor.close();
                } else {
                    Toast.makeText(this, "Employee details not found", Toast.LENGTH_SHORT).show();
                    if (cursor != null) cursor.close();
                }
            } catch (Exception e) {
                Log.e("AttendanceActivity", "Error marking attendance: " + e.getMessage());
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        } else {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
    }
}
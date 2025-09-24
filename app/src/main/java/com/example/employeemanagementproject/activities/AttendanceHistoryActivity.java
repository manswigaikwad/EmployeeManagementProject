package com.example.employeemanagementproject.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementproject.R;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceHistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TextView monthYearText;
    private MaterialCardView datePickerCard;
    private TextView presentDaysCount;
    private TextView absentDaysCount;
    private TextView lateDaysCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_history);

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Attendance History");
        }

        // Initialize views
        initializeViews();
        
        // Set up date picker
        setupDatePicker();
        
        // Load initial attendance data
        loadAttendanceData();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.attendanceRecyclerView);
        monthYearText = findViewById(R.id.monthYearText);
        datePickerCard = findViewById(R.id.datePickerCard);
        presentDaysCount = findViewById(R.id.presentDaysCount);
        absentDaysCount = findViewById(R.id.absentDaysCount);
        lateDaysCount = findViewById(R.id.lateDaysCount);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Set current month and year
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        monthYearText.setText(sdf.format(new Date()));
    }

    private void setupDatePicker() {
        datePickerCard.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(selection);
                SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
                monthYearText.setText(sdf.format(calendar.getTime()));
                loadAttendanceData();
            });

            datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
        });
    }

    private void loadAttendanceData() {
        // TODO: Load actual attendance data from database
        // For now, setting placeholder data
        presentDaysCount.setText("22");
        absentDaysCount.setText("3");
        lateDaysCount.setText("5");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
} 
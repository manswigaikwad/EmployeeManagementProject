package com.example.employeemanagementproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.activity.OnBackPressedCallback;
import com.example.employeemanagementproject.databinding.ActivityPayslipBinding;
import com.example.employeemanagementproject.models.Employee;
import com.example.employeemanagementproject.models.Payslip;
import com.example.employeemanagementproject.utils.EmailSender;
import com.example.employeemanagementproject.viewmodels.PayslipViewModel;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PayslipActivity extends AppCompatActivity {
    private ActivityPayslipBinding binding;
    private PayslipViewModel viewModel;
    private Employee currentEmployee;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
    private SimpleDateFormat fullDateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPayslipBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Payslip Details");
        }

        // Handle back button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });

        viewModel = new ViewModelProvider(this).get(PayslipViewModel.class);
        currentEmployee = viewModel.getCurrentEmployee();

        setupViews();
        setupListeners();
    }

    private void setupViews() {
        if (currentEmployee == null) {
            Toast.makeText(this, "Error: Employee data not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.employeeName.setText(currentEmployee.getName());
        binding.employeeId.setText(String.format("ID: %s", currentEmployee.getEmployeeId()));

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        Date startDate = calendar.getTime();
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        Date endDate = calendar.getTime();

        binding.payPeriod.setText(String.format("Pay Period: %s - %s",
                fullDateFormat.format(startDate),
                fullDateFormat.format(endDate)));

        try {
            double basicSalary = currentEmployee.getBasicSalary();
            double allowances = currentEmployee.getAllowances();
            double deductions = currentEmployee.getDeductions();

            binding.basicSalary.setText(String.format("Basic Salary: $%.2f", basicSalary));
            binding.allowances.setText(String.format("Allowances: $%.2f", allowances));
            binding.deductions.setText(String.format("Deductions: $%.2f", deductions));

            double netSalary = basicSalary + allowances - deductions;
            binding.netSalary.setText(String.format("Net Salary: $%.2f", netSalary));
        } catch (Exception e) {
            Toast.makeText(this, "Error calculating salary details", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupListeners() {
        binding.sendEmailButton.setOnClickListener(v -> {
            if (currentEmployee == null || currentEmployee.getEmail() == null) {
                Toast.makeText(this, "Error: Employee email not found", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                Date startDate = calendar.getTime();
                calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
                Date endDate = calendar.getTime();

                Payslip payslip = new Payslip(
                        currentEmployee.getEmployeeId(),
                        startDate,
                        endDate,
                        currentEmployee.getBasicSalary(),
                        currentEmployee.getAllowances(),
                        currentEmployee.getDeductions()
                );

                payslip.setNetSalary(payslip.calculateNetSalary());

                viewModel.savePayslip(payslip).observe(this, success -> {
                    if (success) {
                        sendPayslipEmail(payslip);
                    } else {
                        Toast.makeText(this, "Failed to save payslip", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                Toast.makeText(this, "Error generating payslip: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendPayslipEmail(Payslip payslip) {
        try {
            String emailBody = generatePayslipEmailBody(payslip);
            String subject = String.format("Payslip for %s - %s",
                    fullDateFormat.format(payslip.getPayPeriodStart()),
                    fullDateFormat.format(payslip.getPayPeriodEnd()));

            // ✅ Corrected context usage here
            EmailSender.sendEmail(
                    getApplicationContext(), // or use "PayslipActivity.this"
                    currentEmployee.getEmail(),
                    subject,
                    emailBody,
                    success -> {
                        if (success) {
                            Toast.makeText(this, "Payslip sent successfully", Toast.LENGTH_SHORT).show();
                            markAttendanceAndNotify();
                        } else {
                            Toast.makeText(this, "Failed to send payslip", Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        } catch (Exception e) {
            Toast.makeText(this, "Error sending email: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String generatePayslipEmailBody(Payslip payslip) {
        return String.format(
                "Dear %s,\n\n" +
                        "Here is your payslip for the period %s - %s:\n\n" +
                        "Employee ID: %s\n" +
                        "Basic Salary: $%.2f\n" +
                        "Allowances: $%.2f\n" +
                        "Deductions: $%.2f\n" +
                        "Net Salary: $%.2f\n\n" +
                        "Best regards,\n" +
                        "HR Department",
                currentEmployee.getName(),
                fullDateFormat.format(payslip.getPayPeriodStart()),
                fullDateFormat.format(payslip.getPayPeriodEnd()),
                currentEmployee.getEmployeeId(),
                payslip.getBasicSalary(),
                payslip.getAllowances(),
                payslip.getDeductions(),
                payslip.getNetSalary()
        );
    }

    private void markAttendanceAndNotify() {
        viewModel.markEmployeePresent(currentEmployee.getEmployeeId()).observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Attendance marked: Present", Toast.LENGTH_SHORT).show();
            }
        });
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

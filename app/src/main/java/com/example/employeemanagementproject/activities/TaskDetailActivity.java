package com.example.employeemanagementproject.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.databinding.ActivityTaskDetailBinding;
import com.example.employeemanagementproject.models.Task;
import com.example.employeemanagementproject.utils.NotificationHelper;
import com.example.employeemanagementproject.viewmodels.TaskViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class TaskDetailActivity extends AppCompatActivity {
    private ActivityTaskDetailBinding binding;
    private TaskViewModel taskViewModel;
    private NotificationHelper notificationHelper;
    private Task currentTask;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Setup toolbar
        Toolbar toolbar = binding.toolbar;
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Task Details");
        }

        // Initialize ViewModel and NotificationHelper
        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        notificationHelper = new NotificationHelper(this);

        // Handle back button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });

        long taskId = getIntent().getLongExtra("taskId", -1L);
        if (taskId != -1L) {
            loadTaskDetails(taskId);
        } else {
            Toast.makeText(this, "Error: Task not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        setupStatusSpinner();
        setupForwardButton();
    }

    private void loadTaskDetails(long taskId) {
        taskViewModel.getTaskById(taskId).observe(this, task -> {
            if (task != null) {
                currentTask = task;
                updateUI(task);
            }
        });
    }

    private void updateUI(Task task) {
        binding.taskTitle.setText(task.getTitle());
        binding.taskDescription.setText(task.getDescription());
        binding.taskDueDate.setText(dateFormat.format(task.getDueDate()));
        binding.taskPriority.setText(getPriorityText(task.getPriority()));
        binding.taskAssignee.setText("Assigned to: Employee " + task.getEmployeeId());
        
        if (task.getPreviousEmployeeId() > 0) {
            binding.taskHistory.setVisibility(View.VISIBLE);
            binding.taskHistory.setText("Previously assigned to: Employee " + task.getPreviousEmployeeId());
        } else {
            binding.taskHistory.setVisibility(View.GONE);
        }
    }

    private String getPriorityText(String priority) {
        switch (priority) {
            case Task.PRIORITY_HIGH: return "High Priority";
            case Task.PRIORITY_MEDIUM: return "Medium Priority";
            case Task.PRIORITY_LOW: return "Low Priority";
            default: return "Unknown Priority";
        }
    }

    private void setupStatusSpinner() {
        String[] statusArray = {
            Task.STATUS_PENDING,
            Task.STATUS_IN_PROGRESS,
            Task.STATUS_COMPLETED,
            Task.STATUS_REASSIGNED
        };
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, statusArray);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.statusSpinner.setAdapter(adapter);

        // Set the current status
        if (currentTask != null) {
            for (int i = 0; i < statusArray.length; i++) {
                if (statusArray[i].equals(currentTask.getStatus())) {
                    binding.statusSpinner.setSelection(i);
                    break;
                }
            }
        }

        binding.statusSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String newStatus = parent.getItemAtPosition(position).toString();
                if (currentTask != null && !newStatus.equals(currentTask.getStatus())) {
                    updateTaskStatus(newStatus);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupForwardButton() {
        binding.forwardButton.setOnClickListener(v -> showForwardTaskDialog());
    }

    private void showForwardTaskDialog() {
        // TODO: Replace with actual employee list from database
        Long[] employeeIds = {1L, 2L, 3L, 4L, 5L};
        String[] employeeNames = new String[employeeIds.length];
        
        for (int i = 0; i < employeeIds.length; i++) {
            employeeNames[i] = "Employee " + employeeIds[i];
        }
        
        new MaterialAlertDialogBuilder(this)
            .setTitle("Forward Task")
            .setItems(employeeNames, (dialog, which) -> {
                long newEmployeeId = employeeIds[which];
                forwardTask(newEmployeeId);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void forwardTask(long newEmployeeId) {
        if (currentTask != null) {
            taskViewModel.forwardTask(currentTask.getId(), newEmployeeId, currentTask.getEmployeeId());
            notificationHelper.sendTaskForwardedNotification(
                currentTask.getId(),
                currentTask.getTitle(),
                String.valueOf(newEmployeeId)
            );
            Toast.makeText(this, "Task forwarded successfully", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateTaskStatus(String newStatus) {
        if (currentTask != null) {
            currentTask.setStatus(newStatus);
            taskViewModel.updateTask(currentTask);
            Toast.makeText(this, "Status updated successfully", Toast.LENGTH_SHORT).show();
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
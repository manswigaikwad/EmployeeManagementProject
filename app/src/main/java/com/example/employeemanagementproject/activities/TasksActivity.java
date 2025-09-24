package com.example.employeemanagementproject.activities;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.adapters.TaskAdapter;
import com.example.employeemanagementproject.database.DatabaseHelper;
import com.example.employeemanagementproject.databinding.ActivityTasksBinding;
import com.example.employeemanagementproject.models.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TasksActivity extends AppCompatActivity {
    private static final String TAG = "TasksActivity";
    private ActivityTasksBinding binding;
    private DatabaseHelper databaseHelper;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;
    private long userId;
    private String userRole;
    private boolean isAdmin;
    private ProgressBar progressBar;
    private LinearLayout emptyView;
    private FloatingActionButton fabAddTask;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTasksBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize views and setup toolbar
        initViews();
        setupToolbar();
        setupBackPressedCallback();

        // Get user type and ID from intent
        isAdmin = getIntent().getBooleanExtra("isAdmin", false);
        userId = getIntent().getLongExtra("userId", -1L);

        // Initialize database helper
        databaseHelper = new DatabaseHelper(this);

        // Get user info from shared preferences
        SharedPreferences prefs = getSharedPreferences("EMS", MODE_PRIVATE);
        userRole = prefs.getString("USER_ROLE", "");

        // Setup RecyclerView
        setupRecyclerView();

        // Show add task button only for admin
        if (isAdmin) {
            fabAddTask.setVisibility(View.VISIBLE);
            fabAddTask.setOnClickListener(v -> showAddTaskDialog());
        } else {
            fabAddTask.setVisibility(View.GONE);
        }

        // Load tasks
        loadTasks();

        // Add some default tasks if the list is empty (for testing)
        if (taskList.isEmpty() && !isAdmin) {
            addDefaultTasks();
        }
    }

    private void initViews() {
        progressBar = binding.progressBar;
        emptyView = binding.emptyView;
        fabAddTask = binding.fabAddTask;
        recyclerView = binding.recyclerViewTasks;
    }

    private void setupToolbar() {
        Toolbar toolbar = binding.toolbar;
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_tasks);
        }
    }

    private void setupBackPressedCallback() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void setupRecyclerView() {
        taskList = new ArrayList<>();
        taskAdapter = new TaskAdapter(this, taskList, this::onTaskClick);
        binding.recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewTasks.setAdapter(taskAdapter);
    }

    private void loadTasks() {
        progressBar.setVisibility(View.VISIBLE);
        binding.recyclerViewTasks.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);

        if (userId == -1) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            Cursor cursor;
            if (isAdmin) {
                cursor = databaseHelper.getReadableDatabase().rawQuery(
                        "SELECT * FROM tasks ORDER BY status ASC, due_date ASC", null);
            } else {
                cursor = databaseHelper.getReadableDatabase().rawQuery(
                        "SELECT * FROM tasks WHERE employee_id = ? ORDER BY status ASC, due_date ASC",
                        new String[]{String.valueOf(userId)});
            }

            taskList.clear();
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Task task = new Task();
                    task.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                    task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                    task.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                    task.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                    task.setPriority(cursor.getString(cursor.getColumnIndexOrThrow("priority")));
                    
                    // Handle due date
                    long dueDateMillis = cursor.getLong(cursor.getColumnIndexOrThrow("due_date"));
                    if (!cursor.isNull(cursor.getColumnIndexOrThrow("due_date"))) {
                        task.setDueDate(new Date(dueDateMillis));
                    }
                    
                    task.setEmployeeId(cursor.getLong(cursor.getColumnIndexOrThrow("employee_id")));
                    taskList.add(task);
                } while (cursor.moveToNext());
                cursor.close();
            }

            progressBar.setVisibility(View.GONE);
            if (taskList.isEmpty()) {
                emptyView.setVisibility(View.VISIBLE);
                binding.recyclerViewTasks.setVisibility(View.GONE);
            } else {
                binding.recyclerViewTasks.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
                taskAdapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading tasks: " + e.getMessage());
            progressBar.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            binding.recyclerViewTasks.setVisibility(View.GONE);
            Toast.makeText(this, R.string.error_loading_tasks, Toast.LENGTH_SHORT).show();
        }
    }

    private void showAddTaskDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        TextInputEditText etTitle = dialogView.findViewById(R.id.etTaskTitle);
        TextInputEditText etDescription = dialogView.findViewById(R.id.etTaskDescription);
        TextInputEditText etDueDate = dialogView.findViewById(R.id.etDueDate);
        AutoCompleteTextView actvEmployee = dialogView.findViewById(R.id.actvEmployee);
        AutoCompleteTextView actvPriority = dialogView.findViewById(R.id.actvPriority);

        // Setup priority dropdown
        String[] priorities = {Task.PRIORITY_LOW, Task.PRIORITY_MEDIUM, Task.PRIORITY_HIGH};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, priorities);
        actvPriority.setAdapter(priorityAdapter);

        // Setup employee dropdown
        List<String[]> employees = getEmployees();
        String[] employeeNames = new String[employees.size()];
        for (int i = 0; i < employees.size(); i++) {
            employeeNames[i] = employees.get(i)[1]; // name
        }
        ArrayAdapter<String> employeeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, employeeNames);
        actvEmployee.setAdapter(employeeAdapter);

        // Setup date picker
        Calendar calendar = Calendar.getInstance();
        etDueDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        etDueDate.setText(dateFormat.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        new MaterialAlertDialogBuilder(this)
                .setTitle("Add New Task")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    // Validate inputs
                    String title = etTitle.getText().toString().trim();
                    String description = etDescription.getText().toString().trim();
                    String dueDate = etDueDate.getText().toString().trim();
                    String selectedEmployee = actvEmployee.getText().toString().trim();
                    String priority = actvPriority.getText().toString().trim();

                    if (title.isEmpty() || description.isEmpty() || dueDate.isEmpty() || 
                        selectedEmployee.isEmpty() || priority.isEmpty()) {
                        Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Get employee ID from selected name
                    int employeeId = -1;
                    for (String[] employee : employees) {
                        if (employee[1].equals(selectedEmployee)) {
                            employeeId = Integer.parseInt(employee[0]);
                            break;
                        }
                    }

                    if (employeeId != -1) {
                        addTask(title, description, dueDate, employeeId, priority);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private List<String[]> getEmployees() {
        List<String[]> employees = new ArrayList<>();
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_EMPLOYEES,
                new String[]{"id", "name"},
                "role != ?",
                new String[]{"admin"},
                null,
                null,
                "name ASC"
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    employees.add(new String[]{
                            cursor.getString(cursor.getColumnIndex("id")),
                            cursor.getString(cursor.getColumnIndex("name"))
                    });
                } while (cursor.moveToNext());
            }
        }

        return employees;
    }

    private void addTask(String title, String description, String dueDate, int employeeId, String priority) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("description", description);
        values.put("due_date", dueDate);
        values.put("employee_id", employeeId);
        values.put("status", Task.STATUS_PENDING);
        values.put("priority", priority);

        long result = db.insert(DatabaseHelper.TABLE_TASKS, null, values);
        if (result != -1) {
            Toast.makeText(this, "Task added successfully", Toast.LENGTH_SHORT).show();
            loadTasks();
        } else {
            Toast.makeText(this, "Failed to add task", Toast.LENGTH_SHORT).show();
        }
    }

    private void onTaskClick(Task task) {
        // Show dialog to change task status
        String[] statusOptions = {"Pending", "In Progress", "Completed", "Reassigned"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Update Task Status")
                .setItems(statusOptions, (dialog, which) -> {
                    String newStatus;
                    switch (which) {
                        case 0:
                            newStatus = Task.STATUS_PENDING;
                            break;
                        case 1:
                            newStatus = Task.STATUS_IN_PROGRESS;
                            break;
                        case 2:
                            newStatus = Task.STATUS_COMPLETED;
                            break;
                        case 3:
                            newStatus = Task.STATUS_REASSIGNED;
                            break;
                        default:
                            newStatus = Task.STATUS_PENDING;
                    }
                    updateTaskStatus(task, newStatus);
                })
                .show();
    }

    private void updateTaskStatus(Task task, String newStatus) {
        try {
            SQLiteDatabase db = databaseHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("status", newStatus);
            
            int result = db.update(
                DatabaseHelper.TABLE_TASKS,
                values,
                "id = ?",
                new String[]{String.valueOf(task.getId())}
            );

            if (result > 0) {
                Toast.makeText(this, R.string.task_status_updated, Toast.LENGTH_SHORT).show();
                loadTasks(); // Reload tasks to reflect changes
            } else {
                Toast.makeText(this, R.string.error_updating_task, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating task status: " + e.getMessage());
            Toast.makeText(this, R.string.error_updating_task, Toast.LENGTH_SHORT).show();
        }
    }

    private void addDefaultTasks() {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();

        // Array of default tasks
        String[][] defaultTasks = {
            {"Complete Project Documentation", "Write detailed documentation for the current project phase", "HIGH"},
            {"Team Meeting", "Attend daily standup meeting with the development team", "MEDIUM"},
            {"Code Review", "Review pull requests from team members", "HIGH"},
            {"Testing", "Perform unit testing for new features", "MEDIUM"},
            {"Update Status Report", "Update weekly status report with current progress", "LOW"}
        };

        try {
            db.beginTransaction();
            for (String[] taskData : defaultTasks) {
                ContentValues values = new ContentValues();
                values.put("title", taskData[0]);
                values.put("description", taskData[1]);
                values.put("priority", taskData[2]);
                values.put("status", Task.STATUS_PENDING);
                values.put("employee_id", userId);
                
                // Set due date to a random day within next 7 days
                calendar.setTime(new Date());
                calendar.add(Calendar.DAY_OF_MONTH, (int) (Math.random() * 7) + 1);
                values.put("due_date", sdf.format(calendar.getTime()));

                db.insert(DatabaseHelper.TABLE_TASKS, null, values);
            }
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e(TAG, "Error adding default tasks: " + e.getMessage());
        } finally {
            db.endTransaction();
        }

        // Reload tasks to show the newly added ones
        loadTasks();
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
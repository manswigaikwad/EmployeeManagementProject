package com.example.employeemanagementproject.utils;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.employeemanagementproject.data.AppDatabase;
import com.example.employeemanagementproject.models.Employee;
import com.example.employeemanagementproject.models.Task;
import com.example.employeemanagementproject.viewmodels.PayslipViewModel.Attendance;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AttendanceManager {
    private final Context context;
    private final AppDatabase db;
    private final ExecutorService executorService;
    private final NotificationManager notificationManager;

    public AttendanceManager(Context context) {
        this.context = context;
        this.db = AppDatabase.getInstance(context);
        this.executorService = Executors.newSingleThreadExecutor();
        this.notificationManager = new NotificationManager(context);
    }

    public LiveData<Boolean> markAttendance(String employeeId, boolean isPresent) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        
        executorService.execute(() -> {
            try {
                // Create and save attendance record
                Attendance attendance = new Attendance(employeeId, new Date(), isPresent);
                db.attendanceDao().insert(attendance);

                // Get employee details
                Employee employee = db.employeeDao().getEmployeeById(employeeId);
                employee.setAvailable(isPresent);
                db.employeeDao().update(employee);

                // Send email notification
                String subject = "Attendance Update";
                String message = String.format(
                    "Dear %s,\n\nYour attendance has been marked as %s for %s.\n\nBest regards,\nHR Department",
                    employee.getName(),
                    isPresent ? "Present" : "Absent",
                    new java.text.SimpleDateFormat("dd MMMM yyyy", java.util.Locale.getDefault()).format(new Date())
                );
                
                EmailSender.sendEmail(context, employee.getEmail(), subject, message, emailSuccess -> {
                    if (!emailSuccess) {
                        notificationManager.showNotification(
                            "Attendance Update",
                            "Failed to send email notification"
                        );
                    }
                });

                // If employee is absent, reassign their tasks
                if (!isPresent) {
                    reassignTasks(employee);
                }

                result.postValue(true);
            } catch (Exception e) {
                e.printStackTrace();
                result.postValue(false);
            }
        });

        return result;
    }

    private void reassignTasks(Employee absentEmployee) {
        try {
            // Convert employee ID to int for task queries
            int employeeIdInt;
            try {
                employeeIdInt = Integer.parseInt(absentEmployee.getEmployeeId());
            } catch (NumberFormatException e) {
                notificationManager.showNotification(
                    "Task Reassignment Failed",
                    "Invalid employee ID format"
                );
                return;
            }

            // Get all active tasks assigned to the absent employee
            List<Task> employeeTasks = db.taskDao().getActiveTasksForEmployee(employeeIdInt);
            
            if (employeeTasks.isEmpty()) {
                return;
            }

            // Get available employees from the same department
            List<Employee> availableEmployees = db.employeeDao()
                .getAvailableEmployeesByDepartment(absentEmployee.getDepartment());
            
            // Remove the absent employee from the list
            availableEmployees.removeIf(emp -> emp.getEmployeeId().equals(absentEmployee.getEmployeeId()));

            if (availableEmployees.isEmpty()) {
                notificationManager.showNotification(
                    "Task Reassignment Failed",
                    "No available employees to reassign tasks"
                );
                return;
            }

            // Reassign tasks to available employees
            int employeeIndex = 0;
            for (Task task : employeeTasks) {
                // Get next available employee (round-robin)
                Employee newAssignee = availableEmployees.get(employeeIndex);
                employeeIndex = (employeeIndex + 1) % availableEmployees.size();

                // Convert new assignee's ID to int
                int newAssigneeId = Integer.parseInt(newAssignee.getEmployeeId());

                // Update task assignment
                task.setEmployeeId(newAssigneeId);
                db.taskDao().update(task);

                // Notify the new assignee
                String subject = "New Task Assignment";
                String message = String.format(
                    "Dear %s,\n\n" +
                    "A task has been reassigned to you due to employee absence:\n\n" +
                    "Task: %s\n" +
                    "Description: %s\n" +
                    "Due Date: %s\n\n" +
                    "Best regards,\nHR Department",
                    newAssignee.getName(),
                    task.getTitle(),
                    task.getDescription(),
                    new java.text.SimpleDateFormat("dd MMMM yyyy", java.util.Locale.getDefault())
                        .format(task.getDueDate())
                );

                EmailSender.sendEmail(context, newAssignee.getEmail(), subject, message, null);
            }

            notificationManager.showNotification(
                "Tasks Reassigned",
                String.format("%d tasks have been reassigned", employeeTasks.size())
            );

        } catch (Exception e) {
            e.printStackTrace();
            notificationManager.showNotification(
                "Task Reassignment Failed",
                "An error occurred while reassigning tasks"
            );
        }
    }

    public void shutdown() {
        executorService.shutdown();
    }
}
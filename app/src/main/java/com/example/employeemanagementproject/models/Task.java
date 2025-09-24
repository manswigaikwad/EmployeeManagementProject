package com.example.employeemanagementproject.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.TypeConverters;
import androidx.room.Ignore;
import com.example.employeemanagementproject.utils.DateConverter;
import java.util.Date;
import java.util.Objects;

@Entity(tableName = "tasks")
@TypeConverters(DateConverter.class)
public class Task {
    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "employee_id")
    private long employeeId;

    @ColumnInfo(name = "previous_employee_id")
    private long previousEmployeeId;

    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "status")
    private String status;

    @ColumnInfo(name = "priority")
    private String priority;

    @ColumnInfo(name = "due_date")
    private Date dueDate;

    @ColumnInfo(name = "assigned_date")
    private Date assignedDate;

    @ColumnInfo(name = "completed_date")
    private Date completedDate;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_REASSIGNED = "REASSIGNED";

    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";

    // Required default constructor for Room
    public Task() {
        // Initialize default values
        this.status = STATUS_PENDING;
        this.assignedDate = new Date();
        this.priority = PRIORITY_MEDIUM;
    }

    // Constructor for creating new tasks
    @Ignore
    public Task(long employeeId, String title, String description, String priority, Date dueDate) {
        this();  // Call default constructor for default values
        this.employeeId = employeeId;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    // Copy constructor
    @Ignore
    public Task(Task other) {
        this.id = other.id;
        this.employeeId = other.employeeId;
        this.previousEmployeeId = other.previousEmployeeId;
        this.title = other.title;
        this.description = other.description;
        this.status = other.status;
        this.priority = other.priority;
        this.dueDate = other.dueDate != null ? new Date(other.dueDate.getTime()) : null;
        this.assignedDate = other.assignedDate != null ? new Date(other.assignedDate.getTime()) : null;
        this.completedDate = other.completedDate != null ? new Date(other.completedDate.getTime()) : null;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getEmployeeId() { return employeeId; }
    public void setEmployeeId(long employeeId) { this.employeeId = employeeId; }

    public long getPreviousEmployeeId() { return previousEmployeeId; }
    public void setPreviousEmployeeId(long previousEmployeeId) { this.previousEmployeeId = previousEmployeeId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public Date getAssignedDate() { return assignedDate; }
    public void setAssignedDate(Date assignedDate) { this.assignedDate = assignedDate; }

    public Date getCompletedDate() { return completedDate; }
    public void setCompletedDate(Date completedDate) { this.completedDate = completedDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return id == task.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
} 
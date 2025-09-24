package com.example.employeemanagementproject.models;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import com.example.employeemanagementproject.utils.DateConverter;
import java.util.Date;

@Entity(tableName = "employees")
@TypeConverters(DateConverter.class)
public class Employee {
    @PrimaryKey
    @NonNull
    private String employeeId;
    private String name;
    private String email;
    private String phone;
    private String department;
    private String position;
    private Date joiningDate;
    private double basicSalary;
    private double allowances;
    private double deductions;
    private boolean isAvailable;

    // Default constructor for Room
    public Employee() {
    }

    // Constructor with parameters
    @Ignore
    public Employee(String employeeId, String name, String email, String phone, String department, 
                   String position, Date joiningDate, double basicSalary, double allowances, double deductions) {
        this.employeeId = employeeId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.position = position;
        this.joiningDate = joiningDate;
        this.basicSalary = basicSalary;
        this.allowances = allowances;
        this.deductions = deductions;
        this.isAvailable = true;
    }

    // Getters and setters
    @NonNull
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(@NonNull String employeeId) { this.employeeId = employeeId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    
    public Date getJoiningDate() { return joiningDate; }
    public void setJoiningDate(Date joiningDate) { this.joiningDate = joiningDate; }
    
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    
    public double getAllowances() { return allowances; }
    public void setAllowances(double allowances) { this.allowances = allowances; }
    
    public double getDeductions() { return deductions; }
    public void setDeductions(double deductions) { this.deductions = deductions; }
    
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
} 
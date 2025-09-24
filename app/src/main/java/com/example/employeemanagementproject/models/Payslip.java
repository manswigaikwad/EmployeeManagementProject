package com.example.employeemanagementproject.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;
import java.util.Date;

@Entity(tableName = "payslips")
public class Payslip {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String employeeId;
    private Date payPeriodStart;
    private Date payPeriodEnd;
    private double basicSalary;
    private double allowances;
    private double deductions;
    private double netSalary;

    // Default constructor for Room
    public Payslip() {
    }

    // Constructor with parameters
    @Ignore
    public Payslip(String employeeId, Date payPeriodStart, Date payPeriodEnd, double basicSalary, 
                  double allowances, double deductions) {
        this.employeeId = employeeId;
        this.payPeriodStart = payPeriodStart;
        this.payPeriodEnd = payPeriodEnd;
        this.basicSalary = basicSalary;
        this.allowances = allowances;
        this.deductions = deductions;
        this.netSalary = calculateNetSalary();
    }

    // Getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public Date getPayPeriodStart() { return payPeriodStart; }
    public void setPayPeriodStart(Date payPeriodStart) { this.payPeriodStart = payPeriodStart; }
    public Date getPayPeriodEnd() { return payPeriodEnd; }
    public void setPayPeriodEnd(Date payPeriodEnd) { this.payPeriodEnd = payPeriodEnd; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    public double getAllowances() { return allowances; }
    public void setAllowances(double allowances) { this.allowances = allowances; }
    public double getDeductions() { return deductions; }
    public void setDeductions(double deductions) { this.deductions = deductions; }
    public double getNetSalary() { return netSalary; }
    public void setNetSalary(double netSalary) { this.netSalary = netSalary; }

    // Calculate net salary
    public double calculateNetSalary() {
        return basicSalary + allowances - deductions;
    }
} 
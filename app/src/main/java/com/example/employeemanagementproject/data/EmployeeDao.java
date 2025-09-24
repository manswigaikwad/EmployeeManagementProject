package com.example.employeemanagementproject.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.employeemanagementproject.models.Employee;
import java.util.List;

@Dao
public interface EmployeeDao {
    @Insert
    void insert(Employee employee);

    @Update
    void update(Employee employee);

    @Query("SELECT * FROM employees WHERE employeeId = :employeeId")
    Employee getEmployeeById(String employeeId);

    @Query("SELECT * FROM employees WHERE department = :department AND isAvailable = 1")
    List<Employee> getAvailableEmployeesByDepartment(String department);

    @Query("SELECT * FROM employees")
    List<Employee> getAllEmployees();

    @Query("SELECT * FROM employees WHERE email = :email LIMIT 1")
    Employee getEmployeeByEmail(String email);
} 
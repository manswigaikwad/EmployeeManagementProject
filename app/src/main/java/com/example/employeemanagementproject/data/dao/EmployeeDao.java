package com.example.employeemanagementproject.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.employeemanagementproject.models.Employee;
import java.util.List;

@Dao
public interface EmployeeDao {
    @Insert
    long insert(Employee employee);

    @Update
    void update(Employee employee);

    @Delete
    void delete(Employee employee);

    @Query("SELECT * FROM employees WHERE id = :employeeId")
    Employee getEmployeeById(long employeeId);

    @Query("SELECT * FROM employees WHERE id = :employeeId")
    LiveData<Employee> getEmployeeByIdLive(long employeeId);

    @Query("SELECT * FROM employees")
    LiveData<List<Employee>> getAllEmployees();

    @Query("SELECT * FROM employees WHERE role != 'admin'")
    LiveData<List<Employee>> getAllRegularEmployees();

    @Query("SELECT * FROM employees WHERE email = :email")
    Employee getEmployeeByEmail(String email);

    @Query("SELECT * FROM employees WHERE email = :email AND password = :password")
    Employee login(String email, String password);

    @Query("SELECT EXISTS(SELECT 1 FROM employees WHERE email = :email)")
    boolean isEmailTaken(String email);
} 
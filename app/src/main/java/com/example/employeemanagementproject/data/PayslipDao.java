package com.example.employeemanagementproject.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.employeemanagementproject.models.Payslip;
import java.util.List;

@Dao
public interface PayslipDao {
    @Insert
    void insert(Payslip payslip);

    @Query("SELECT * FROM payslips WHERE employeeId = :employeeId")
    List<Payslip> getPayslipsForEmployee(String employeeId);
} 
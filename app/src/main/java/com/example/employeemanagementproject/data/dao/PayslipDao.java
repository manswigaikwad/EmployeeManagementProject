package com.example.employeemanagementproject.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.employeemanagementproject.models.Payslip;
import java.util.List;

@Dao
public interface PayslipDao {
    @Insert
    long insert(Payslip payslip);

    @Update
    void update(Payslip payslip);

    @Delete
    void delete(Payslip payslip);

    @Query("SELECT * FROM payslips WHERE id = :payslipId")
    Payslip getPayslipById(long payslipId);

    @Query("SELECT * FROM payslips WHERE employee_id = :employeeId")
    LiveData<List<Payslip>> getPayslipsForEmployee(long employeeId);

    @Query("SELECT * FROM payslips WHERE employee_id = :employeeId AND month = :month AND year = :year")
    Payslip getPayslipForMonth(long employeeId, int month, int year);

    @Query("SELECT * FROM payslips WHERE month = :month AND year = :year")
    List<Payslip> getPayslipsForMonth(int month, int year);

    @Query("SELECT * FROM payslips ORDER BY year DESC, month DESC")
    LiveData<List<Payslip>> getAllPayslips();
} 
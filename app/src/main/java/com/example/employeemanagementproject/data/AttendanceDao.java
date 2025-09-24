package com.example.employeemanagementproject.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.employeemanagementproject.viewmodels.PayslipViewModel.Attendance;
import java.util.List;

@Dao
public interface AttendanceDao {
    @Insert
    void insert(Attendance attendance);

    @Query("SELECT * FROM attendance WHERE employeeId = :employeeId")
    List<Attendance> getAttendanceForEmployee(String employeeId);
} 
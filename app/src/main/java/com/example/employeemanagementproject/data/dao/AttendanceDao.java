package com.example.employeemanagementproject.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.employeemanagementproject.viewmodels.PayslipViewModel.Attendance;
import java.util.List;
import java.util.Date;

@Dao
public interface AttendanceDao {
    @Insert
    long insert(Attendance attendance);

    @Update
    void update(Attendance attendance);

    @Delete
    void delete(Attendance attendance);

    @Query("SELECT * FROM attendance WHERE id = :attendanceId")
    Attendance getAttendanceById(long attendanceId);

    @Query("SELECT * FROM attendance WHERE employee_id = :employeeId")
    LiveData<List<Attendance>> getAttendanceForEmployee(long employeeId);

    @Query("SELECT * FROM attendance WHERE employee_id = :employeeId AND date = :date")
    Attendance getAttendanceForDate(long employeeId, Date date);

    @Query("SELECT * FROM attendance WHERE employee_id = :employeeId AND strftime('%m', date) = :month AND strftime('%Y', date) = :year")
    List<Attendance> getAttendanceForMonth(long employeeId, String month, String year);

    @Query("SELECT COUNT(*) FROM attendance WHERE employee_id = :employeeId AND strftime('%m', date) = :month AND strftime('%Y', date) = :year")
    int getAttendanceCountForMonth(long employeeId, String month, String year);

    @Query("SELECT * FROM attendance ORDER BY date DESC")
    LiveData<List<Attendance>> getAllAttendance();
} 
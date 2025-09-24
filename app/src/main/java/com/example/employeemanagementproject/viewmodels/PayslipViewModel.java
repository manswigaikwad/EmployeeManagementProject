package com.example.employeemanagementproject.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Room;
import com.example.employeemanagementproject.models.Employee;
import com.example.employeemanagementproject.models.Payslip;
import com.example.employeemanagementproject.data.AppDatabase;
import com.example.employeemanagementproject.data.PayslipDao;
import com.example.employeemanagementproject.data.AttendanceDao;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import androidx.room.Ignore;

public class PayslipViewModel extends AndroidViewModel {
    private final AppDatabase db;
    private final PayslipDao payslipDao;
    private final AttendanceDao attendanceDao;
    private Employee currentEmployee;
    private final ExecutorService executorService;

    public PayslipViewModel(Application application) {
        super(application);
        db = Room.databaseBuilder(application,
                AppDatabase.class, "employee_management_db")
                .build();
        payslipDao = db.payslipDao();
        attendanceDao = db.attendanceDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    // Get current employee data
    public Employee getCurrentEmployee() {
        return currentEmployee;
    }

    // Set current employee data
    public void setCurrentEmployee(Employee employee) {
        this.currentEmployee = employee;
    }

    // Save payslip locally
    public LiveData<Boolean> savePayslip(Payslip payslip) {
        MutableLiveData<Boolean> operationStatus = new MutableLiveData<>();
        executorService.execute(() -> {
            try {
                payslipDao.insert(payslip);
                operationStatus.postValue(true);
            } catch (Exception e) {
                e.printStackTrace();
                operationStatus.postValue(false);
            }
        });
        return operationStatus;
    }

    // Mark employee attendance locally
    public LiveData<Boolean> markEmployeePresent(String employeeId) {
        MutableLiveData<Boolean> attendanceStatus = new MutableLiveData<>();
        executorService.execute(() -> {
            try {
                Attendance attendance = new Attendance(employeeId, new Date(), true);
                attendanceDao.insert(attendance);
                attendanceStatus.postValue(true);
            } catch (Exception e) {
                e.printStackTrace();
                attendanceStatus.postValue(false);
            }
        });
        return attendanceStatus;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }

    // Inner class for attendance records
    @Entity(tableName = "attendance")
    public static class Attendance {
        @PrimaryKey(autoGenerate = true)
        private long id;
        private String employeeId;
        private Date date;
        private boolean present;

        // Default constructor for Room
        public Attendance() {}

        // Constructor with parameters
        @Ignore
        public Attendance(String employeeId, Date date, boolean present) {
            this.employeeId = employeeId;
            this.date = date;
            this.present = present;
        }

        // Getters and setters
        public long getId() { return id; }
        public void setId(long id) { this.id = id; }
        public String getEmployeeId() { return employeeId; }
        public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
        public Date getDate() { return date; }
        public void setDate(Date date) { this.date = date; }
        public boolean isPresent() { return present; }
        public void setPresent(boolean present) { this.present = present; }
    }
}
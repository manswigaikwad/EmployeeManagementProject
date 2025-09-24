package com.example.employeemanagementproject.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.employeemanagementproject.models.Task;
import java.util.List;

@Dao
public interface TaskDao {
    @Insert
    void insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    Task getTaskById(long taskId);

    @Query("SELECT * FROM tasks WHERE employee_id = :employeeId AND status != 'COMPLETED'")
    List<Task> getActiveTasksForEmployee(long employeeId);

    @Query("SELECT * FROM tasks WHERE employee_id = :employeeId")
    List<Task> getAllTasksForEmployee(long employeeId);

    @Query("SELECT * FROM tasks WHERE status = :status")
    LiveData<List<Task>> getTasksByStatus(String status);

    @Query("SELECT * FROM tasks")
    List<Task> getAllTasks();

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    LiveData<Task> getTaskByIdLive(long taskId);

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    Task getTaskByIdSync(long taskId);

    @Query("SELECT * FROM tasks WHERE employee_id = :employeeId")
    LiveData<List<Task>> getTasksForEmployee(long employeeId);

    @Query("SELECT * FROM tasks WHERE status != 'COMPLETED' ORDER BY priority ASC, due_date ASC")
    LiveData<List<Task>> getAllActiveTasks();

    @Query("SELECT * FROM tasks WHERE employee_id = :employeeId AND status = 'PENDING'")
    LiveData<List<Task>> getPendingTasksForEmployee(long employeeId);

    @Query("SELECT * FROM tasks WHERE employee_id = :employeeId AND status = 'PENDING'")
    List<Task> getPendingTasksForEmployeeSync(long employeeId);

    @Query("UPDATE tasks SET employee_id = :newEmployeeId, previous_employee_id = :oldEmployeeId, status = 'REASSIGNED' " +
           "WHERE id = :taskId")
    void forwardTask(long taskId, long newEmployeeId, long oldEmployeeId);

    @Query("SELECT COUNT(*) FROM tasks WHERE employee_id = :employeeId AND status = 'PENDING'")
    int getPendingTasksCount(long employeeId);
}
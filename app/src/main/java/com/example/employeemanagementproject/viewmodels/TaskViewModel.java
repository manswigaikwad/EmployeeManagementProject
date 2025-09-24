package com.example.employeemanagementproject.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.employeemanagementproject.data.AppDatabase;
import com.example.employeemanagementproject.data.dao.TaskDao;
import com.example.employeemanagementproject.models.Task;
import com.example.employeemanagementproject.utils.NotificationHelper;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskViewModel extends AndroidViewModel {
    private TaskDao taskDao;
    private NotificationHelper notificationHelper;
    private ExecutorService executorService;

    public TaskViewModel(Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        taskDao = db.taskDao();
        notificationHelper = new NotificationHelper(application);
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Task>> getAllActiveTasks() {
        return taskDao.getAllActiveTasks();
    }

    public LiveData<List<Task>> getTasksForEmployee(long employeeId) {
        return taskDao.getTasksForEmployee(employeeId);
    }

    public LiveData<List<Task>> getPendingTasksForEmployee(long employeeId) {
        return taskDao.getPendingTasksForEmployee(employeeId);
    }

    public LiveData<Task> getTaskById(long taskId) {
        return taskDao.getTaskByIdLive(taskId);
    }

    public LiveData<List<Task>> getTasksByStatus(String status) {
        return taskDao.getTasksByStatus(status);
    }

    public void createTask(Task task) {
        executorService.execute(() -> {
            taskDao.insert(task);
            notificationHelper.sendTaskAssignedNotification(
                task.getId(),
                task.getTitle(),
                String.valueOf(task.getEmployeeId())
            );
        });
    }

    public void updateTask(Task task) {
        executorService.execute(() -> {
            taskDao.update(task);
        });
    }

    public void deleteTask(Task task) {
        executorService.execute(() -> {
            taskDao.delete(task);
        });
    }

    public void forwardTask(long taskId, long newEmployeeId, long oldEmployeeId) {
        executorService.execute(() -> {
            taskDao.forwardTask(taskId, newEmployeeId, oldEmployeeId);
            Task task = taskDao.getTaskByIdSync(taskId);
            if (task != null) {
                notificationHelper.sendTaskForwardedNotification(
                    taskId,
                    task.getTitle(),
                    String.valueOf(newEmployeeId)
                );
            }
        });
    }

    public void markEmployeeAbsent(long employeeId) {
        executorService.execute(() -> {
            int pendingTasksCount = taskDao.getPendingTasksCount(employeeId);
            notificationHelper.sendAbsenceNotification(String.valueOf(employeeId), pendingTasksCount);
            
            // Get all pending tasks for the absent employee
            List<Task> pendingTasks = taskDao.getPendingTasksForEmployeeSync(employeeId);
            
            // Auto-assign tasks to available employees (in a real app, you would have logic to determine available employees)
            for (Task task : pendingTasks) {
                // For demonstration, we're just assigning to employee ID 0 as backup
                // In a real app, you would have logic to find the most suitable employee
                forwardTask(task.getId(), 0L, employeeId);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
} 
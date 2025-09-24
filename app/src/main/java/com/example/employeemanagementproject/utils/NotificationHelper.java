package com.example.employeemanagementproject.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.activities.TaskDetailActivity;

public class NotificationHelper {
    private static final String CHANNEL_ID = "task_management_channel";
    private static final String CHANNEL_NAME = "Task Management";
    private static final String CHANNEL_DESC = "Notifications for task management";
    
    private Context context;
    private NotificationManager notificationManager;
    
    public NotificationHelper(Context context) {
        this.context = context;
        notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
    }
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESC);
            notificationManager.createNotificationChannel(channel);
        }
    }
    
    public void sendTaskAssignedNotification(long taskId, String taskTitle, String assignee) {
        Intent intent = new Intent(context, TaskDetailActivity.class);
        intent.putExtra("taskId", taskId);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tasks)
            .setContentTitle("New Task Assigned")
            .setContentText("Task '" + taskTitle + "' has been assigned to you")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent);
            
        notificationManager.notify((int) taskId, builder.build());
    }
    
    public void sendTaskForwardedNotification(long taskId, String taskTitle, String newAssignee) {
        Intent intent = new Intent(context, TaskDetailActivity.class);
        intent.putExtra("taskId", taskId);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tasks)
            .setContentTitle("Task Reassigned")
            .setContentText("Task '" + taskTitle + "' has been reassigned to " + newAssignee)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent);
            
        notificationManager.notify((int) taskId, builder.build());
    }
    
    public void sendAbsenceNotification(String employeeName, int pendingTasksCount) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle("Absence Recorded")
            .setContentText("You have been marked as absent. " + pendingTasksCount + " tasks need attention.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true);
            
        notificationManager.notify(employeeName.hashCode(), builder.build());
    }

    public void sendTaskDueSoonNotification(long taskId, String taskTitle, String dueDate) {
        Intent intent = new Intent(context, TaskDetailActivity.class);
        intent.putExtra("taskId", taskId);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calendar)
            .setContentTitle("Task Due Soon")
            .setContentText("Task '" + taskTitle + "' is due on " + dueDate)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent);
            
        notificationManager.notify((int) (taskId + 1000000), builder.build());
    }
}
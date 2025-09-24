package com.example.employeemanagementproject.utils;

import android.app.NotificationChannel;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.example.employeemanagementproject.R;
import com.example.employeemanagementproject.activities.MainActivity;

public class NotificationManager {
    private static final String CHANNEL_ID = "employee_management_channel";
    private static final String CHANNEL_NAME = "Employee Management";
    private static final String CHANNEL_DESCRIPTION = "Notifications for Employee Management System";
    private static int notificationId = 0;

    private final Context context;
    private final NotificationManagerCompat notificationManagerCompat;

    public NotificationManager(Context context) {
        this.context = context;
        this.notificationManagerCompat = NotificationManagerCompat.from(context);
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                android.app.NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESCRIPTION);

            android.app.NotificationManager notificationManager = 
                context.getSystemService(android.app.NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public void showNotification(String title, String message) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification) // Make sure you have this icon in your drawable resources
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent);

        try {
            notificationManagerCompat.notify(getNextNotificationId(), builder.build());
        } catch (SecurityException e) {
            e.printStackTrace();
            // Handle the case where notification permission is not granted
        }
    }

    private synchronized int getNextNotificationId() {
        return notificationId++;
    }
} 
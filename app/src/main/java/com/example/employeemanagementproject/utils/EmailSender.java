package com.example.employeemanagementproject.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class EmailSender {
    
    public interface EmailCallback {
        void onResult(boolean success);
    }

    public static void sendEmail(Context context, String recipientEmail, String subject, String body, EmailCallback callback) {
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SEND);
            emailIntent.setType("message/rfc822");
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipientEmail});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
            emailIntent.putExtra(Intent.EXTRA_TEXT, body);
            
            // Check if there's an email app available
            if (emailIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(Intent.createChooser(emailIntent, "Send email using..."));
                callback.onResult(true);
            } else {
                callback.onResult(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            callback.onResult(false);
        }
    }

    public static void sendEmailWithAttachment(Context context, String recipientEmail, String subject, 
                                             String body, Uri attachmentUri, EmailCallback callback) {
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SEND);
            emailIntent.setType("message/rfc822");
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipientEmail});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
            emailIntent.putExtra(Intent.EXTRA_TEXT, body);
            
            if (attachmentUri != null) {
                emailIntent.putExtra(Intent.EXTRA_STREAM, attachmentUri);
                emailIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
            
            // Check if there's an email app available
            if (emailIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(Intent.createChooser(emailIntent, "Send email using..."));
                callback.onResult(true);
            } else {
                callback.onResult(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            callback.onResult(false);
        }
    }
} 
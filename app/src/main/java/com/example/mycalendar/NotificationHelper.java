package com.example.mycalendar;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;
import com.example.mycalendar.utils.DateTimeUtils;

public class NotificationHelper {
    
    public static void showEventNotification(Context context, Event event) {
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        
        int notificationId = Constants.NOTIFICATION_ID_BASE + (int) event.getId();
        
        Intent contentIntent = new Intent(context, MainActivity.class);
        contentIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        
        PendingIntent contentPendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                contentIntent,
                flags
        );
        
        String contentText = buildContentText(context, event);
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher))
                .setContentTitle(event.getTitle())
                .setContentText(contentText)
                .setContentIntent(contentPendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setDefaults(Notification.DEFAULT_SOUND | Notification.DEFAULT_VIBRATE | Notification.DEFAULT_LIGHTS)
                .setColor(ContextCompat.getColor(context, DateTimeUtils.getEventColorResId(event.getEventColor())))
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setChannelId(Constants.NOTIFICATION_CHANNEL_ID);
        }
        
        Notification notification = builder.build();
        notificationManager.notify(notificationId, notification);
    }
    
    private static String buildContentText(Context context, Event event) {
        StringBuilder builder = new StringBuilder();
        
        String startTime = DateTimeUtils.formatDateTime(context, event.getStartTime());
        String endTime = DateTimeUtils.formatTime(context, event.getEndTime());
        builder.append(startTime).append(" - ").append(endTime);
        
        if (event.getLocation() != null && !event.getLocation().isEmpty()) {
            builder.append("\n").append(event.getLocation());
        }
        
        return builder.toString();
    }
    
    public static void cancelNotification(Context context, long eventId) {
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        int notificationId = Constants.NOTIFICATION_ID_BASE + (int) eventId;
        notificationManager.cancel(notificationId);
    }
}

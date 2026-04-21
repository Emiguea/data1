package com.example.mycalendar;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;
import com.example.mycalendar.utils.DateTimeUtils;

public class NotificationHelper {
    
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            
            String channelId = Constants.NOTIFICATION_CHANNEL_ID;
            String channelName = context.getString(R.string.channel_name);
            String channelDescription = context.getString(R.string.channel_description);
            int importance = NotificationManager.IMPORTANCE_HIGH;
            
            NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
            channel.setDescription(channelDescription);
            
            Uri alarmSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmSoundUri == null) {
                alarmSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            channel.setSound(alarmSoundUri, audioAttributes);
            
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{500, 500, 500, 500, 500, 2000});
            channel.enableLights(true);
            channel.setShowBadge(true);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            
            notificationManager.createNotificationChannel(channel);
        }
    }
    
    public static void showEventNotification(Context context, Event event) {
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        
        int notificationId = Constants.NOTIFICATION_ID_BASE + (int) event.getId();
        
        Intent fullScreenIntent = new Intent(context, AlarmFullScreenActivity.class);
        fullScreenIntent.putExtra(Constants.EXTRA_EVENT_ID, event.getId());
        fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        
        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                context,
                (int) (System.currentTimeMillis() % 10000),
                fullScreenIntent,
                flags
        );
        
        PendingIntent contentPendingIntent = createContentPendingIntent(context, event, notificationId, flags);
        
        NotificationCompat.Action dismissAction = createDismissAction(context, event, flags);
        NotificationCompat.Action snoozeAction = createSnoozeAction(context, event, flags);
        
        String contentText = buildContentText(context, event);
        
        Uri alarmSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (alarmSoundUri == null) {
            alarmSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        }
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, Constants.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher))
                .setContentTitle(event.getTitle())
                .setContentText(contentText)
                .setContentIntent(contentPendingIntent)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setShowWhen(true)
                .setWhen(System.currentTimeMillis())
                .setColor(ContextCompat.getColor(context, DateTimeUtils.getEventColorResId(event.getEventColor())))
                .setDefaults(Notification.DEFAULT_VIBRATE | Notification.DEFAULT_LIGHTS)
                .setSound(alarmSoundUri);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            builder.setCategory(NotificationCompat.CATEGORY_ALARM);
        }
        
        if (dismissAction != null) {
            builder.addAction(dismissAction);
        }
        
        if (snoozeAction != null) {
            builder.addAction(snoozeAction);
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setChannelId(Constants.NOTIFICATION_CHANNEL_ID);
        }
        
        Notification notification = builder.build();
        notification.flags |= Notification.FLAG_INSISTENT;
        notification.flags |= Notification.FLAG_SHOW_LIGHTS;
        
        notificationManager.notify(notificationId, notification);
    }
    
    private static PendingIntent createContentPendingIntent(Context context, Event event, int requestCode, int flags) {
        Intent contentIntent = new Intent(context, MainActivity.class);
        contentIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        
        return PendingIntent.getActivity(
                context,
                requestCode,
                contentIntent,
                flags
        );
    }
    
    private static NotificationCompat.Action createDismissAction(Context context, Event event, int flags) {
        Intent dismissIntent = new Intent(context, NotificationActionService.class);
        dismissIntent.setAction(Constants.ACTION_STOP_ALARM);
        dismissIntent.putExtra(Constants.EXTRA_EVENT_ID, event.getId());
        
        PendingIntent dismissPendingIntent = PendingIntent.getService(
                context,
                (int) (System.currentTimeMillis() % 10000 + 1),
                dismissIntent,
                flags
        );
        
        return new NotificationCompat.Action.Builder(
                android.R.drawable.ic_menu_close_clear_cancel,
                context.getString(R.string.btn_stop),
                dismissPendingIntent
        ).build();
    }
    
    private static NotificationCompat.Action createSnoozeAction(Context context, Event event, int flags) {
        Intent snoozeIntent = new Intent(context, NotificationActionService.class);
        snoozeIntent.setAction(Constants.ACTION_SNOOZE);
        snoozeIntent.putExtra(Constants.EXTRA_EVENT_ID, event.getId());
        
        PendingIntent snoozePendingIntent = PendingIntent.getService(
                context,
                (int) (System.currentTimeMillis() % 10000 + 2),
                snoozeIntent,
                flags
        );
        
        return new NotificationCompat.Action.Builder(
                android.R.drawable.ic_menu_recent_history,
                context.getString(R.string.btn_snooze, Constants.SNOOZE_DURATION_MINUTES),
                snoozePendingIntent
        ).build();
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
    
    public static void cancelAllNotifications(Context context) {
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.cancelAll();
    }
}

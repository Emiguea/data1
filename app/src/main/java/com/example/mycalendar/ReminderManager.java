package com.example.mycalendar;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;
import com.example.mycalendar.utils.DateTimeUtils;

public class ReminderManager {
    
    public static void scheduleReminder(Context context, Event event) {
        if (event.getReminderTime() <= 0) {
            return;
        }
        
        long reminderTime = event.getReminderTime();
        long currentTime = System.currentTimeMillis();
        
        if (reminderTime < currentTime) {
            if (event.isRepeating()) {
                reminderTime = calculateNextReminderTime(event);
                if (reminderTime <= currentTime) {
                    return;
                }
            } else {
                return;
            }
        }
        
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra(Constants.EXTRA_EVENT_ID, event.getId());
        
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) event.getId(),
                intent,
                flags
        );
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                reminderTime,
                                pendingIntent
                        );
                    } else {
                        alarmManager.setAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                reminderTime,
                                pendingIntent
                        );
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            reminderTime,
                            pendingIntent
                    );
                }
            } else {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        reminderTime,
                        pendingIntent
                );
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }
    
    public static void cancelReminder(Context context, long eventId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                (int) eventId,
                intent,
                flags
        );
        
        try {
            alarmManager.cancel(pendingIntent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static long calculateNextReminderTime(Event event) {
        long currentTime = System.currentTimeMillis();
        long reminderTime = event.getReminderTime();
        
        while (reminderTime <= currentTime) {
            switch (event.getRepeatType()) {
                case Constants.REPEAT_DAILY:
                    reminderTime = DateTimeUtils.addDays(reminderTime, 1);
                    break;
                case Constants.REPEAT_WEEKLY:
                    reminderTime = DateTimeUtils.addWeeks(reminderTime, 1);
                    break;
                case Constants.REPEAT_MONTHLY:
                    reminderTime = DateTimeUtils.addMonths(reminderTime, 1);
                    break;
                case Constants.REPEAT_YEARLY:
                    reminderTime = DateTimeUtils.addYears(reminderTime, 1);
                    break;
                default:
                    return 0;
            }
        }
        
        return reminderTime;
    }
}

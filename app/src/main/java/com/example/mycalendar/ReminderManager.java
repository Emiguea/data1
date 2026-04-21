package com.example.mycalendar;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.example.mycalendar.data.EventDao;
import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;
import com.example.mycalendar.utils.DateTimeUtils;

public class ReminderManager {
    
    private static final String TAG = "ReminderManager";
    
    public static void scheduleReminder(Context context, Event event) {
        if (event.getReminderTime() <= 0) {
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        long reminderTime = event.getReminderTime();
        
        if (reminderTime < currentTime) {
            if (event.isRepeating()) {
                reminderTime = calculateNextReminderTime(event, currentTime);
                if (reminderTime <= currentTime || reminderTime == 0) {
                    Log.d(TAG, "重复事件已结束，无需安排提醒");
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
            Log.d(TAG, "安排提醒: Event ID=" + event.getId() + ", 时间=" + reminderTime);
        } catch (SecurityException e) {
            Log.e(TAG, "安排提醒时权限不足", e);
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
            Log.d(TAG, "取消提醒: Event ID=" + eventId);
        } catch (Exception e) {
            Log.e(TAG, "取消提醒时出错", e);
        }
    }
    
    private static long calculateNextReminderTime(Event event, long fromTime) {
        if (!event.isRepeating()) {
            return 0;
        }
        
        long currentReminderTime = event.getReminderTime();
        long currentTime = fromTime;
        
        if (currentReminderTime <= currentTime) {
            currentReminderTime = DateTimeUtils.calculateNextRepeatDate(event, currentTime);
            if (currentReminderTime <= 0) {
                return 0;
            }
            
            long duration = event.getEndTime() - event.getStartTime();
            long eventStartTime = currentReminderTime;
            currentReminderTime = eventStartTime - (event.getReminderType() * 60L * 1000L);
        }
        
        int maxAttempts = 365 * 100;
        int attempts = 0;
        
        while (currentReminderTime <= currentTime && attempts < maxAttempts) {
            long nextEventStartTime = DateTimeUtils.calculateNextRepeatDate(event, currentReminderTime);
            if (nextEventStartTime <= 0 || nextEventStartTime <= currentReminderTime) {
                Log.d(TAG, "无法计算下一次重复时间，退出循环");
                return 0;
            }
            
            long nextReminderTime = nextEventStartTime - (event.getReminderType() * 60L * 1000L);
            
            if (DateTimeUtils.isRepeatEnded(event, nextEventStartTime, event.getRepeatOccurrences() + 1)) {
                Log.d(TAG, "重复已结束: Event ID=" + event.getId());
                return 0;
            }
            
            currentReminderTime = nextReminderTime;
            attempts++;
        }
        
        if (attempts >= maxAttempts) {
            Log.w(TAG, "达到最大尝试次数，可能存在无限循环");
            return 0;
        }
        
        return currentReminderTime;
    }
    
    public static void scheduleNextRepeatingReminder(Context context, Event event) {
        if (!event.isRepeating()) {
            return;
        }
        
        EventDao eventDao = new EventDao(context);
        int newOccurrences = event.getRepeatOccurrences() + 1;
        event.setRepeatOccurrences(newOccurrences);
        eventDao.updateEvent(event);
        Log.d(TAG, "更新重复次数: Event ID=" + event.getId() + ", 次数=" + newOccurrences);
        
        long fromTime = System.currentTimeMillis();
        long nextReminderTime = calculateNextReminderTime(event, fromTime);
        
        if (nextReminderTime > 0) {
            scheduleReminder(context, event);
        } else {
            Log.d(TAG, "没有下一次提醒，可能重复已结束");
        }
    }
    
    public static void rescheduleAllReminders(Context context) {
        EventDao eventDao = new EventDao(context);
        List<Event> events = eventDao.getEventsWithReminder();
        
        if (events != null) {
            for (Event event : events) {
                scheduleReminder(context, event);
            }
        }
    }
    
    public static void scheduleSnoozeReminder(Context context, Event event) {
        if (event.getReminderTime() <= 0) {
            return;
        }
        
        long reminderTime = event.getReminderTime();
        long currentTime = System.currentTimeMillis();
        
        if (reminderTime < currentTime) {
            return;
        }
        
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra(Constants.EXTRA_EVENT_ID, event.getId());
        
        int requestCode = (int) (System.currentTimeMillis() % 100000);
        
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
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
            Log.d(TAG, "安排延后提醒: Event ID=" + event.getId() + ", 时间=" + reminderTime);
        } catch (SecurityException e) {
            Log.e(TAG, "安排延后提醒时权限不足", e);
        }
    }
}

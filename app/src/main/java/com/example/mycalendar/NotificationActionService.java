package com.example.mycalendar;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.widget.Toast;

import com.example.mycalendar.data.EventDao;
import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;

public class NotificationActionService extends Service {
    
    private Handler handler;
    
    @Override
    public void onCreate() {
        super.onCreate();
        handler = new Handler(Looper.getMainLooper());
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            long eventId = intent.getLongExtra(Constants.EXTRA_EVENT_ID, -1);
            
            if (eventId != -1) {
                handleAction(action, eventId);
            }
        }
        
        stopSelf(startId);
        
        return START_NOT_STICKY;
    }
    
    private void handleAction(String action, long eventId) {
        EventDao eventDao = new EventDao(this);
        Event event = eventDao.getEventById(eventId);
        
        if (event == null) {
            return;
        }
        
        switch (action) {
            case Constants.ACTION_STOP_ALARM:
                stopAlarm(event, eventId);
                break;
                
            case Constants.ACTION_SNOOZE:
                snoozeAlarm(event, eventId);
                break;
                
            case Constants.ACTION_DISMISS_NOTIFICATION:
                dismissNotification(eventId);
                break;
        }
    }
    
    private void stopAlarm(Event event, long eventId) {
        if (event.isRepeating()) {
            ReminderManager.scheduleNextRepeatingReminder(this, event);
        }
        
        dismissNotification(eventId);
        
        showToast(R.string.msg_alarm_stopped);
    }
    
    private void snoozeAlarm(Event event, long eventId) {
        long snoozeTime = System.currentTimeMillis() + (Constants.SNOOZE_DURATION_MINUTES * 60 * 1000L);
        
        Event snoozeEvent = new Event();
        snoozeEvent.setId(event.getId());
        snoozeEvent.setTitle(event.getTitle() + " (" + getString(R.string.btn_snooze, Constants.SNOOZE_DURATION_MINUTES) + ")");
        snoozeEvent.setDescription(event.getDescription());
        snoozeEvent.setLocation(event.getLocation());
        snoozeEvent.setStartTime(snoozeTime + 60000);
        snoozeEvent.setEndTime(snoozeTime + 3600000);
        snoozeEvent.setReminderType(Constants.REMINDER_AT_TIME);
        snoozeEvent.setReminderTime(snoozeTime);
        snoozeEvent.setRepeatType(Constants.REPEAT_NONE);
        snoozeEvent.setEventColor(event.getEventColor());
        
        ReminderManager.scheduleSnoozeReminder(this, snoozeEvent);
        
        dismissNotification(eventId);
        
        showToast(getString(R.string.msg_snoozed, Constants.SNOOZE_DURATION_MINUTES));
    }
    
    private void dismissNotification(long eventId) {
        NotificationHelper.cancelNotification(this, eventId);
    }
    
    private void showToast(final int resId) {
        handler.post(() -> Toast.makeText(NotificationActionService.this, resId, Toast.LENGTH_SHORT).show());
    }
    
    private void showToast(final String message) {
        handler.post(() -> Toast.makeText(NotificationActionService.this, message, Toast.LENGTH_SHORT).show());
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}

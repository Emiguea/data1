package com.example.mycalendar;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.mycalendar.data.EventDao;
import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;

public class AlarmReceiver extends BroadcastReceiver {
    
    @Override
    public void onReceive(Context context, Intent intent) {
        long eventId = intent.getLongExtra(Constants.EXTRA_EVENT_ID, -1);
        
        if (eventId == -1) {
            return;
        }
        
        EventDao eventDao = new EventDao(context);
        Event event = eventDao.getEventById(eventId);
        
        if (event == null) {
            return;
        }
        
        if (event.isEnabled()) {
            NotificationHelper.showEventNotification(context, event);
            
            if (event.isRepeating()) {
                ReminderManager.scheduleNextRepeatingReminder(context, event);
            }
        }
    }
}

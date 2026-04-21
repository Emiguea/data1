package com.example.mycalendar;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Vibrator;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mycalendar.data.EventDao;
import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;
import com.example.mycalendar.utils.DateTimeUtils;

import java.lang.ref.WeakReference;

public class AlarmFullScreenActivity extends AppCompatActivity {
    
    private static final int MSG_STOP_ALARM = 1001;
    
    private Ringtone ringtone;
    private Vibrator vibrator;
    private Event currentEvent;
    private long eventId;
    
    private static class SafeHandler extends Handler {
        private final WeakReference<AlarmFullScreenActivity> activityRef;
        
        SafeHandler(AlarmFullScreenActivity activity) {
            super(Looper.getMainLooper());
            activityRef = new WeakReference<>(activity);
        }
        
        @Override
        public void handleMessage(Message msg) {
            AlarmFullScreenActivity activity = activityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            
            if (msg.what == MSG_STOP_ALARM) {
                activity.stopAlarm();
                if (!activity.isFinishing()) {
                    activity.finish();
                }
            }
        }
        
        void removeAllCallbacksAndMessages() {
            removeCallbacksAndMessages(null);
        }
    }
    
    private SafeHandler safeHandler;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        safeHandler = new SafeHandler(this);
        
        setupWindowFlags();
        
        setContentView(R.layout.activity_alarm_full_screen);
        
        initViews();
        
        handleIntent(getIntent());
        
        startAlarm();
        
        scheduleAutoStop();
    }
    
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }
    
    private void scheduleAutoStop() {
        if (safeHandler != null) {
            safeHandler.removeAllCallbacksAndMessages();
            Message msg = safeHandler.obtainMessage(MSG_STOP_ALARM);
            safeHandler.sendMessageDelayed(msg, Constants.WAKE_LOCK_TIMEOUT);
        }
    }
    
    private void cancelAutoStop() {
        if (safeHandler != null) {
            safeHandler.removeAllCallbacksAndMessages();
        }
    }
    
    private void setupWindowFlags() {
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
        window.addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        window.addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        window.addFlags(WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            
            KeyguardManager keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (keyguardManager != null) {
                keyguardManager.requestDismissKeyguard(this, null);
            }
        }
    }
    
    private void handleIntent(Intent intent) {
        eventId = intent.getLongExtra(Constants.EXTRA_EVENT_ID, -1);
        
        if (eventId != -1) {
            EventDao eventDao = new EventDao(this);
            currentEvent = eventDao.getEventById(eventId);
            
            if (currentEvent != null) {
                updateUI();
            }
        }
    }
    
    private void initViews() {
        Button btnStop = findViewById(R.id.btn_alarm_stop);
        Button btnSnooze = findViewById(R.id.btn_alarm_snooze);
        
        btnStop.setOnClickListener(v -> stopAlarmAndFinish());
        
        btnSnooze.setOnClickListener(v -> snoozeAlarm());
    }
    
    private void updateUI() {
        TextView tvTitle = findViewById(R.id.tv_alarm_title);
        TextView tvTime = findViewById(R.id.tv_alarm_time);
        TextView tvLocation = findViewById(R.id.tv_alarm_location);
        TextView tvReminder = findViewById(R.id.tv_alarm_reminder);
        
        if (currentEvent != null) {
            tvTitle.setText(currentEvent.getTitle());
            
            String timeText = DateTimeUtils.formatDateTime(this, currentEvent.getStartTime());
            tvTime.setText(timeText);
            
            if (currentEvent.getLocation() != null && !currentEvent.getLocation().isEmpty()) {
                tvLocation.setText(currentEvent.getLocation());
                tvLocation.setVisibility(android.view.View.VISIBLE);
            } else {
                tvLocation.setVisibility(android.view.View.GONE);
            }
            
            String reminderText = DateTimeUtils.getReminderText(this, currentEvent.getReminderType());
            tvReminder.setText(reminderText);
        }
    }
    
    private void startAlarm() {
        startRingtone();
        startVibration();
    }
    
    private void startRingtone() {
        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            }
            
            ringtone = RingtoneManager.getRingtone(this, alarmUri);
            
            if (ringtone != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    AudioAttributes audioAttributes = new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build();
                    ringtone.setAudioAttributes(audioAttributes);
                } else {
                    ringtone.setStreamType(AudioManager.STREAM_ALARM);
                }
                
                ringtone.play();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void startVibration() {
        try {
            vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            
            if (vibrator != null && vibrator.hasVibrator()) {
                long[] pattern = {
                        500, 500,
                        500, 500,
                        500, 500,
                        500, 2000
                };
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    AudioAttributes audioAttributes = new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build();
                    vibrator.vibrate(android.os.VibrationEffect.createWaveform(pattern, 0), audioAttributes);
                } else {
                    vibrator.vibrate(pattern, 0);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    void stopAlarm() {
        if (ringtone != null && ringtone.isPlaying()) {
            ringtone.stop();
        }
        
        if (vibrator != null) {
            vibrator.cancel();
        }
        
        cancelAutoStop();
    }
    
    private void stopAlarmAndFinish() {
        stopAlarm();
        
        if (currentEvent != null && currentEvent.isRepeating()) {
            ReminderManager.scheduleNextRepeatingReminder(this, currentEvent);
        }
        
        NotificationHelper.cancelNotification(this, eventId);
        
        finish();
    }
    
    private void snoozeAlarm() {
        stopAlarm();
        
        if (currentEvent != null) {
            long snoozeTime = System.currentTimeMillis() + (Constants.SNOOZE_DURATION_MINUTES * 60 * 1000L);
            
            Event snoozeEvent = new Event();
            snoozeEvent.setId(currentEvent.getId());
            snoozeEvent.setTitle(currentEvent.getTitle() + " (" + getString(R.string.btn_snooze, Constants.SNOOZE_DURATION_MINUTES) + ")");
            snoozeEvent.setDescription(currentEvent.getDescription());
            snoozeEvent.setLocation(currentEvent.getLocation());
            snoozeEvent.setStartTime(snoozeTime + 60000);
            snoozeEvent.setEndTime(snoozeTime + 3600000);
            snoozeEvent.setReminderType(Constants.REMINDER_AT_TIME);
            snoozeEvent.setReminderTime(snoozeTime);
            snoozeEvent.setRepeatType(Constants.REPEAT_NONE);
            snoozeEvent.setEventColor(currentEvent.getEventColor());
            
            ReminderManager.scheduleSnoozeReminder(this, snoozeEvent);
            
            Toast.makeText(this, 
                    getString(R.string.msg_snoozed, Constants.SNOOZE_DURATION_MINUTES), 
                    Toast.LENGTH_SHORT).show();
        }
        
        NotificationHelper.cancelNotification(this, eventId);
        
        finish();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        
        if (isFinishing()) {
            cancelAutoStop();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAlarm();
        
        if (safeHandler != null) {
            safeHandler.removeAllCallbacksAndMessages();
        }
        
        safeHandler = null;
        ringtone = null;
        vibrator = null;
        currentEvent = null;
    }
    
    @Override
    public void onBackPressed() {
    }
}

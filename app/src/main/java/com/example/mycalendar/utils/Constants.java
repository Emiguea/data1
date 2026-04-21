package com.example.mycalendar.utils;

public class Constants {
    
    public static final String DATABASE_NAME = "MyCalendar.db";
    public static final int DATABASE_VERSION = 1;
    
    public static final String TABLE_EVENTS = "events";
    
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_START_TIME = "start_time";
    public static final String COLUMN_END_TIME = "end_time";
    public static final String COLUMN_REMINDER_TYPE = "reminder_type";
    public static final String COLUMN_REMINDER_TIME = "reminder_time";
    public static final String COLUMN_REPEAT_TYPE = "repeat_type";
    public static final String COLUMN_EVENT_COLOR = "event_color";
    public static final String COLUMN_CREATED_AT = "created_at";
    public static final String COLUMN_UPDATED_AT = "updated_at";
    public static final String COLUMN_IS_ENABLED = "is_enabled";
    
    public static final int REMINDER_NONE = -1;
    public static final int REMINDER_AT_TIME = 0;
    public static final int REMINDER_5_MIN = 5;
    public static final int REMINDER_15_MIN = 15;
    public static final int REMINDER_30_MIN = 30;
    public static final int REMINDER_1_HOUR = 60;
    public static final int REMINDER_1_DAY = 1440;
    
    public static final int REPEAT_NONE = 0;
    public static final int REPEAT_DAILY = 1;
    public static final int REPEAT_WEEKLY = 2;
    public static final int REPEAT_MONTHLY = 3;
    public static final int REPEAT_YEARLY = 4;
    
    public static final int COLOR_PINK = 0;
    public static final int COLOR_ROSE = 1;
    public static final int COLOR_CORAL = 2;
    public static final int COLOR_PEACH = 3;
    public static final int COLOR_LILAC = 4;
    public static final int COLOR_MINT = 5;
    
    public static final int REPEAT_END_NEVER = 0;
    public static final int REPEAT_END_AFTER = 1;
    public static final int REPEAT_END_ON_DATE = 2;
    
    public static final int WEEKDAY_SUNDAY = 1;
    public static final int WEEKDAY_MONDAY = 2;
    public static final int WEEKDAY_TUESDAY = 4;
    public static final int WEEKDAY_WEDNESDAY = 8;
    public static final int WEEKDAY_THURSDAY = 16;
    public static final int WEEKDAY_FRIDAY = 32;
    public static final int WEEKDAY_SATURDAY = 64;
    
    public static final int WEEKDAY_MASK_ALL = WEEKDAY_SUNDAY | WEEKDAY_MONDAY | WEEKDAY_TUESDAY 
            | WEEKDAY_WEDNESDAY | WEEKDAY_THURSDAY | WEEKDAY_FRIDAY | WEEKDAY_SATURDAY;
    public static final int WEEKDAY_MASK_WEEKDAYS = WEEKDAY_MONDAY | WEEKDAY_TUESDAY 
            | WEEKDAY_WEDNESDAY | WEEKDAY_THURSDAY | WEEKDAY_FRIDAY;
    public static final int WEEKDAY_MASK_WEEKEND = WEEKDAY_SATURDAY | WEEKDAY_SUNDAY;
    
    public static final String COLUMN_REPEAT_END_TYPE = "repeat_end_type";
    public static final String COLUMN_REPEAT_END_COUNT = "repeat_end_count";
    public static final String COLUMN_REPEAT_END_DATE = "repeat_end_date";
    public static final String COLUMN_REPEAT_WEEKDAYS = "repeat_weekdays";
    public static final String COLUMN_REPEAT_MONTH_DAY = "repeat_month_day";
    public static final String COLUMN_REPEAT_OCCURRENCES = "repeat_occurrences";
    
    public static final int DATABASE_VERSION = 2;
    
    public static final String EXTRA_EVENT_ID = "extra_event_id";
    public static final String EXTRA_IS_NEW_EVENT = "extra_is_new_event";
    
    public static final String NOTIFICATION_CHANNEL_ID = "event_reminder_channel";
    public static final int NOTIFICATION_ID_BASE = 10000;
    
    public static final String ACTION_DISMISS_NOTIFICATION = "com.example.mycalendar.ACTION_DISMISS";
    public static final String ACTION_OPEN_EVENT = "com.example.mycalendar.ACTION_OPEN";
    public static final String ACTION_SNOOZE = "com.example.mycalendar.ACTION_SNOOZE";
    public static final String ACTION_STOP_ALARM = "com.example.mycalendar.ACTION_STOP_ALARM";
    public static final String ACTION_FULL_SCREEN = "com.example.mycalendar.ACTION_FULL_SCREEN";
    
    public static final int REQUEST_CODE_EDIT_EVENT = 1001;
    public static final int RESULT_EVENT_SAVED = 1002;
    public static final int RESULT_EVENT_DELETED = 1003;
    
    public static final int SNOOZE_DURATION_MINUTES = 5;
    
    public static final String WAKE_LOCK_TAG = "MyCalendar:AlarmWakeLock";
    public static final long WAKE_LOCK_TIMEOUT = 5 * 60 * 1000L;
}

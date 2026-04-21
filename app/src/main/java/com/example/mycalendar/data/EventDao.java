package com.example.mycalendar.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class EventDao {
    
    private static final String TAG = "EventDao";
    
    private final DatabaseHelper dbHelper;
    
    public EventDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context.getApplicationContext());
    }
    
    @FunctionalInterface
    public interface DatabaseOperation<T> {
        T execute(SQLiteDatabase db) throws Exception;
    }
    
    private <T> T executeRead(DatabaseOperation<T> operation) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getReadableDatabase();
            return operation.execute(db);
        } catch (Exception e) {
            Log.e(TAG, "读取数据库操作失败", e);
            return null;
        }
    }
    
    private <T> T executeWrite(DatabaseOperation<T> operation) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            T result = operation.execute(db);
            db.setTransactionSuccessful();
            return result;
        } catch (Exception e) {
            Log.e(TAG, "写入数据库操作失败", e);
            return (T) Long.valueOf(-1);
        } finally {
            if (db != null && db.inTransaction()) {
                db.endTransaction();
            }
        }
    }
    
    public long insertEvent(final Event event) {
        return executeWrite(db -> {
            ContentValues values = new ContentValues();
            values.put(Constants.COLUMN_TITLE, event.getTitle());
            values.put(Constants.COLUMN_DESCRIPTION, event.getDescription());
            values.put(Constants.COLUMN_LOCATION, event.getLocation());
            values.put(Constants.COLUMN_START_TIME, event.getStartTime());
            values.put(Constants.COLUMN_END_TIME, event.getEndTime());
            values.put(Constants.COLUMN_REMINDER_TYPE, event.getReminderType());
            values.put(Constants.COLUMN_REMINDER_TIME, event.getReminderTime());
            values.put(Constants.COLUMN_REPEAT_TYPE, event.getRepeatType());
            values.put(Constants.COLUMN_REPEAT_END_TYPE, event.getRepeatEndType());
            values.put(Constants.COLUMN_REPEAT_END_COUNT, event.getRepeatEndCount());
            values.put(Constants.COLUMN_REPEAT_END_DATE, event.getRepeatEndDate());
            values.put(Constants.COLUMN_REPEAT_WEEKDAYS, event.getRepeatWeekDays());
            values.put(Constants.COLUMN_REPEAT_MONTH_DAY, event.getRepeatMonthDay());
            values.put(Constants.COLUMN_REPEAT_OCCURRENCES, event.getRepeatOccurrences());
            values.put(Constants.COLUMN_EVENT_COLOR, event.getEventColor());
            values.put(Constants.COLUMN_CREATED_AT, System.currentTimeMillis());
            values.put(Constants.COLUMN_UPDATED_AT, System.currentTimeMillis());
            values.put(Constants.COLUMN_IS_ENABLED, event.isEnabled() ? 1 : 0);
            
            long id = db.insert(Constants.TABLE_EVENTS, null, values);
            Log.d(TAG, "插入事件成功，ID: " + id);
            return id;
        });
    }
    
    public int updateEvent(final Event event) {
        return executeWrite(db -> {
            ContentValues values = new ContentValues();
            values.put(Constants.COLUMN_TITLE, event.getTitle());
            values.put(Constants.COLUMN_DESCRIPTION, event.getDescription());
            values.put(Constants.COLUMN_LOCATION, event.getLocation());
            values.put(Constants.COLUMN_START_TIME, event.getStartTime());
            values.put(Constants.COLUMN_END_TIME, event.getEndTime());
            values.put(Constants.COLUMN_REMINDER_TYPE, event.getReminderType());
            values.put(Constants.COLUMN_REMINDER_TIME, event.getReminderTime());
            values.put(Constants.COLUMN_REPEAT_TYPE, event.getRepeatType());
            values.put(Constants.COLUMN_REPEAT_END_TYPE, event.getRepeatEndType());
            values.put(Constants.COLUMN_REPEAT_END_COUNT, event.getRepeatEndCount());
            values.put(Constants.COLUMN_REPEAT_END_DATE, event.getRepeatEndDate());
            values.put(Constants.COLUMN_REPEAT_WEEKDAYS, event.getRepeatWeekDays());
            values.put(Constants.COLUMN_REPEAT_MONTH_DAY, event.getRepeatMonthDay());
            values.put(Constants.COLUMN_REPEAT_OCCURRENCES, event.getRepeatOccurrences());
            values.put(Constants.COLUMN_EVENT_COLOR, event.getEventColor());
            values.put(Constants.COLUMN_UPDATED_AT, System.currentTimeMillis());
            values.put(Constants.COLUMN_IS_ENABLED, event.isEnabled() ? 1 : 0);
            
            String selection = Constants.COLUMN_ID + " = ?";
            String[] selectionArgs = {String.valueOf(event.getId())};
            
            int rows = db.update(Constants.TABLE_EVENTS, values, selection, selectionArgs);
            Log.d(TAG, "更新事件成功，影响行数: " + rows);
            return rows;
        });
    }
    
    public int deleteEvent(final long eventId) {
        return executeWrite(db -> {
            String selection = Constants.COLUMN_ID + " = ?";
            String[] selectionArgs = {String.valueOf(eventId)};
            
            int rows = db.delete(Constants.TABLE_EVENTS, selection, selectionArgs);
            Log.d(TAG, "删除事件成功，影响行数: " + rows);
            return rows;
        });
    }
    
    public Event getEventById(final long eventId) {
        return executeRead(db -> {
            String[] projection = getFullProjection();
            
            String selection = Constants.COLUMN_ID + " = ?";
            String[] selectionArgs = {String.valueOf(eventId)};
            
            Cursor cursor = null;
            Event event = null;
            
            try {
                cursor = db.query(
                        Constants.TABLE_EVENTS,
                        projection,
                        selection,
                        selectionArgs,
                        null,
                        null,
                        null
                );
                
                if (cursor != null && cursor.moveToFirst()) {
                    event = cursorToEvent(cursor);
                }
            } finally {
                closeCursor(cursor);
            }
            
            return event;
        });
    }
    
    public List<Event> getAllEvents() {
        return executeRead(db -> {
            List<Event> events = new ArrayList<>();
            
            String[] projection = getFullProjection();
            String sortOrder = Constants.COLUMN_START_TIME + " ASC";
            
            Cursor cursor = null;
            
            try {
                cursor = db.query(
                        Constants.TABLE_EVENTS,
                        projection,
                        null,
                        null,
                        null,
                        null,
                        sortOrder
                );
                
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        events.add(cursorToEvent(cursor));
                    }
                }
            } finally {
                closeCursor(cursor);
            }
            
            return events;
        });
    }
    
    public List<Event> getEventsByDateRange(final long startTime, final long endTime) {
        return executeRead(db -> {
            List<Event> events = new ArrayList<>();
            
            String[] projection = getFullProjection();
            
            String selection = Constants.COLUMN_START_TIME + " >= ? AND " + Constants.COLUMN_START_TIME + " <= ?";
            String[] selectionArgs = {String.valueOf(startTime), String.valueOf(endTime)};
            
            String sortOrder = Constants.COLUMN_START_TIME + " ASC";
            
            Cursor cursor = null;
            
            try {
                cursor = db.query(
                        Constants.TABLE_EVENTS,
                        projection,
                        selection,
                        selectionArgs,
                        null,
                        null,
                        sortOrder
                );
                
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        events.add(cursorToEvent(cursor));
                    }
                }
            } finally {
                closeCursor(cursor);
            }
            
            return events;
        });
    }
    
    public List<Event> getEventsWithReminder() {
        return executeRead(db -> {
            List<Event> events = new ArrayList<>();
            
            String[] projection = getFullProjection();
            
            String selection = Constants.COLUMN_REMINDER_TYPE + " != ? AND " + Constants.COLUMN_IS_ENABLED + " = ?";
            String[] selectionArgs = {String.valueOf(Constants.REMINDER_NONE), "1"};
            
            String sortOrder = Constants.COLUMN_REMINDER_TIME + " ASC";
            
            Cursor cursor = null;
            
            try {
                cursor = db.query(
                        Constants.TABLE_EVENTS,
                        projection,
                        selection,
                        selectionArgs,
                        null,
                        null,
                        sortOrder
                );
                
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        events.add(cursorToEvent(cursor));
                    }
                }
            } finally {
                closeCursor(cursor);
            }
            
            return events;
        });
    }
    
    public int incrementRepeatOccurrences(long eventId) {
        return executeWrite(db -> {
            String selection = Constants.COLUMN_ID + " = ?";
            String[] selectionArgs = {String.valueOf(eventId)};
            
            Cursor cursor = null;
            try {
                cursor = db.query(Constants.TABLE_EVENTS,
                        new String[]{Constants.COLUMN_REPEAT_OCCURRENCES},
                        selection, selectionArgs, null, null, null);
                
                if (cursor != null && cursor.moveToFirst()) {
                    int countIndex = cursor.getColumnIndex(Constants.COLUMN_REPEAT_OCCURRENCES);
                    int currentCount = cursor.getInt(countIndex);
                    
                    ContentValues values = new ContentValues();
                    values.put(Constants.COLUMN_REPEAT_OCCURRENCES, currentCount + 1);
                    
                    int rows = db.update(Constants.TABLE_EVENTS, values, selection, selectionArgs);
                    Log.d(TAG, "更新重复次数: " + currentCount + " -> " + (currentCount + 1));
                    return rows;
                }
                return 0;
            } finally {
                closeCursor(cursor);
            }
        });
    }
    
    private String[] getFullProjection() {
        return new String[]{
                Constants.COLUMN_ID,
                Constants.COLUMN_TITLE,
                Constants.COLUMN_DESCRIPTION,
                Constants.COLUMN_LOCATION,
                Constants.COLUMN_START_TIME,
                Constants.COLUMN_END_TIME,
                Constants.COLUMN_REMINDER_TYPE,
                Constants.COLUMN_REMINDER_TIME,
                Constants.COLUMN_REPEAT_TYPE,
                Constants.COLUMN_REPEAT_END_TYPE,
                Constants.COLUMN_REPEAT_END_COUNT,
                Constants.COLUMN_REPEAT_END_DATE,
                Constants.COLUMN_REPEAT_WEEKDAYS,
                Constants.COLUMN_REPEAT_MONTH_DAY,
                Constants.COLUMN_REPEAT_OCCURRENCES,
                Constants.COLUMN_EVENT_COLOR,
                Constants.COLUMN_CREATED_AT,
                Constants.COLUMN_UPDATED_AT,
                Constants.COLUMN_IS_ENABLED
        };
    }
    
    private void closeCursor(Cursor cursor) {
        if (cursor != null && !cursor.isClosed()) {
            try {
                cursor.close();
            } catch (Exception e) {
                Log.w(TAG, "关闭 Cursor 时出现异常", e);
            }
        }
    }
    
    private Event cursorToEvent(Cursor cursor) {
        Event event = new Event();
        
        int idIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_ID);
        int titleIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_TITLE);
        int descriptionIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_DESCRIPTION);
        int locationIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_LOCATION);
        int startTimeIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_START_TIME);
        int endTimeIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_END_TIME);
        int reminderTypeIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_REMINDER_TYPE);
        int reminderTimeIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_REMINDER_TIME);
        int repeatTypeIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_REPEAT_TYPE);
        int repeatEndTypeIndex = cursor.getColumnIndex(Constants.COLUMN_REPEAT_END_TYPE);
        int repeatEndCountIndex = cursor.getColumnIndex(Constants.COLUMN_REPEAT_END_COUNT);
        int repeatEndDateIndex = cursor.getColumnIndex(Constants.COLUMN_REPEAT_END_DATE);
        int repeatWeekDaysIndex = cursor.getColumnIndex(Constants.COLUMN_REPEAT_WEEKDAYS);
        int repeatMonthDayIndex = cursor.getColumnIndex(Constants.COLUMN_REPEAT_MONTH_DAY);
        int repeatOccurrencesIndex = cursor.getColumnIndex(Constants.COLUMN_REPEAT_OCCURRENCES);
        int eventColorIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_EVENT_COLOR);
        int createdAtIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_CREATED_AT);
        int updatedAtIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_UPDATED_AT);
        int isEnabledIndex = cursor.getColumnIndexOrThrow(Constants.COLUMN_IS_ENABLED);
        
        event.setId(cursor.getLong(idIndex));
        event.setTitle(cursor.getString(titleIndex));
        event.setDescription(cursor.getString(descriptionIndex));
        event.setLocation(cursor.getString(locationIndex));
        event.setStartTime(cursor.getLong(startTimeIndex));
        event.setEndTime(cursor.getLong(endTimeIndex));
        event.setReminderType(cursor.getInt(reminderTypeIndex));
        event.setReminderTime(cursor.getLong(reminderTimeIndex));
        event.setRepeatType(cursor.getInt(repeatTypeIndex));
        
        if (repeatEndTypeIndex >= 0 && !cursor.isNull(repeatEndTypeIndex)) {
            event.setRepeatEndType(cursor.getInt(repeatEndTypeIndex));
        }
        if (repeatEndCountIndex >= 0 && !cursor.isNull(repeatEndCountIndex)) {
            event.setRepeatEndCount(cursor.getInt(repeatEndCountIndex));
        }
        if (repeatEndDateIndex >= 0 && !cursor.isNull(repeatEndDateIndex)) {
            event.setRepeatEndDate(cursor.getLong(repeatEndDateIndex));
        }
        if (repeatWeekDaysIndex >= 0 && !cursor.isNull(repeatWeekDaysIndex)) {
            event.setRepeatWeekDays(cursor.getInt(repeatWeekDaysIndex));
        }
        if (repeatMonthDayIndex >= 0 && !cursor.isNull(repeatMonthDayIndex)) {
            event.setRepeatMonthDay(cursor.getInt(repeatMonthDayIndex));
        }
        if (repeatOccurrencesIndex >= 0 && !cursor.isNull(repeatOccurrencesIndex)) {
            event.setRepeatOccurrences(cursor.getInt(repeatOccurrencesIndex));
        }
        
        event.setEventColor(cursor.getInt(eventColorIndex));
        event.setCreatedAt(cursor.getLong(createdAtIndex));
        event.setUpdatedAt(cursor.getLong(updatedAtIndex));
        event.setEnabled(cursor.getInt(isEnabledIndex) == 1);
        
        return event;
    }
}

package com.example.mycalendar.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class EventDao {
    
    private final DatabaseHelper dbHelper;
    
    public EventDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }
    
    public long insertEvent(Event event) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = -1;
        
        try {
            db.beginTransaction();
            
            ContentValues values = new ContentValues();
            values.put(Constants.COLUMN_TITLE, event.getTitle());
            values.put(Constants.COLUMN_DESCRIPTION, event.getDescription());
            values.put(Constants.COLUMN_LOCATION, event.getLocation());
            values.put(Constants.COLUMN_START_TIME, event.getStartTime());
            values.put(Constants.COLUMN_END_TIME, event.getEndTime());
            values.put(Constants.COLUMN_REMINDER_TYPE, event.getReminderType());
            values.put(Constants.COLUMN_REMINDER_TIME, event.getReminderTime());
            values.put(Constants.COLUMN_REPEAT_TYPE, event.getRepeatType());
            values.put(Constants.COLUMN_EVENT_COLOR, event.getEventColor());
            values.put(Constants.COLUMN_CREATED_AT, System.currentTimeMillis());
            values.put(Constants.COLUMN_UPDATED_AT, System.currentTimeMillis());
            values.put(Constants.COLUMN_IS_ENABLED, event.isEnabled() ? 1 : 0);
            
            id = db.insert(Constants.TABLE_EVENTS, null, values);
            
            if (id != -1) {
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        
        return id;
    }
    
    public int updateEvent(Event event) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = 0;
        
        try {
            db.beginTransaction();
            
            ContentValues values = new ContentValues();
            values.put(Constants.COLUMN_TITLE, event.getTitle());
            values.put(Constants.COLUMN_DESCRIPTION, event.getDescription());
            values.put(Constants.COLUMN_LOCATION, event.getLocation());
            values.put(Constants.COLUMN_START_TIME, event.getStartTime());
            values.put(Constants.COLUMN_END_TIME, event.getEndTime());
            values.put(Constants.COLUMN_REMINDER_TYPE, event.getReminderType());
            values.put(Constants.COLUMN_REMINDER_TIME, event.getReminderTime());
            values.put(Constants.COLUMN_REPEAT_TYPE, event.getRepeatType());
            values.put(Constants.COLUMN_EVENT_COLOR, event.getEventColor());
            values.put(Constants.COLUMN_UPDATED_AT, System.currentTimeMillis());
            values.put(Constants.COLUMN_IS_ENABLED, event.isEnabled() ? 1 : 0);
            
            String selection = Constants.COLUMN_ID + " = ?";
            String[] selectionArgs = {String.valueOf(event.getId())};
            
            rowsAffected = db.update(Constants.TABLE_EVENTS, values, selection, selectionArgs);
            
            if (rowsAffected > 0) {
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        
        return rowsAffected;
    }
    
    public int deleteEvent(long eventId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = 0;
        
        try {
            db.beginTransaction();
            
            String selection = Constants.COLUMN_ID + " = ?";
            String[] selectionArgs = {String.valueOf(eventId)};
            
            rowsAffected = db.delete(Constants.TABLE_EVENTS, selection, selectionArgs);
            
            if (rowsAffected > 0) {
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        
        return rowsAffected;
    }
    
    public Event getEventById(long eventId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Event event = null;
        
        String[] projection = {
                Constants.COLUMN_ID,
                Constants.COLUMN_TITLE,
                Constants.COLUMN_DESCRIPTION,
                Constants.COLUMN_LOCATION,
                Constants.COLUMN_START_TIME,
                Constants.COLUMN_END_TIME,
                Constants.COLUMN_REMINDER_TYPE,
                Constants.COLUMN_REMINDER_TIME,
                Constants.COLUMN_REPEAT_TYPE,
                Constants.COLUMN_EVENT_COLOR,
                Constants.COLUMN_CREATED_AT,
                Constants.COLUMN_UPDATED_AT,
                Constants.COLUMN_IS_ENABLED
        };
        
        String selection = Constants.COLUMN_ID + " = ?";
        String[] selectionArgs = {String.valueOf(eventId)};
        
        Cursor cursor = db.query(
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
            cursor.close();
        }
        
        return event;
    }
    
    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String[] projection = {
                Constants.COLUMN_ID,
                Constants.COLUMN_TITLE,
                Constants.COLUMN_DESCRIPTION,
                Constants.COLUMN_LOCATION,
                Constants.COLUMN_START_TIME,
                Constants.COLUMN_END_TIME,
                Constants.COLUMN_REMINDER_TYPE,
                Constants.COLUMN_REMINDER_TIME,
                Constants.COLUMN_REPEAT_TYPE,
                Constants.COLUMN_EVENT_COLOR,
                Constants.COLUMN_CREATED_AT,
                Constants.COLUMN_UPDATED_AT,
                Constants.COLUMN_IS_ENABLED
        };
        
        String sortOrder = Constants.COLUMN_START_TIME + " ASC";
        
        Cursor cursor = db.query(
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
            cursor.close();
        }
        
        return events;
    }
    
    public List<Event> getEventsByDateRange(long startTime, long endTime) {
        List<Event> events = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String[] projection = {
                Constants.COLUMN_ID,
                Constants.COLUMN_TITLE,
                Constants.COLUMN_DESCRIPTION,
                Constants.COLUMN_LOCATION,
                Constants.COLUMN_START_TIME,
                Constants.COLUMN_END_TIME,
                Constants.COLUMN_REMINDER_TYPE,
                Constants.COLUMN_REMINDER_TIME,
                Constants.COLUMN_REPEAT_TYPE,
                Constants.COLUMN_EVENT_COLOR,
                Constants.COLUMN_CREATED_AT,
                Constants.COLUMN_UPDATED_AT,
                Constants.COLUMN_IS_ENABLED
        };
        
        String selection = Constants.COLUMN_START_TIME + " >= ? AND " + Constants.COLUMN_START_TIME + " <= ?";
        String[] selectionArgs = {String.valueOf(startTime), String.valueOf(endTime)};
        
        String sortOrder = Constants.COLUMN_START_TIME + " ASC";
        
        Cursor cursor = db.query(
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
            cursor.close();
        }
        
        return events;
    }
    
    public List<Event> getEventsWithReminder() {
        List<Event> events = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String[] projection = {
                Constants.COLUMN_ID,
                Constants.COLUMN_TITLE,
                Constants.COLUMN_DESCRIPTION,
                Constants.COLUMN_LOCATION,
                Constants.COLUMN_START_TIME,
                Constants.COLUMN_END_TIME,
                Constants.COLUMN_REMINDER_TYPE,
                Constants.COLUMN_REMINDER_TIME,
                Constants.COLUMN_REPEAT_TYPE,
                Constants.COLUMN_EVENT_COLOR,
                Constants.COLUMN_CREATED_AT,
                Constants.COLUMN_UPDATED_AT,
                Constants.COLUMN_IS_ENABLED
        };
        
        String selection = Constants.COLUMN_REMINDER_TYPE + " != ? AND " + Constants.COLUMN_IS_ENABLED + " = ?";
        String[] selectionArgs = {String.valueOf(Constants.REMINDER_NONE), "1"};
        
        String sortOrder = Constants.COLUMN_REMINDER_TIME + " ASC";
        
        Cursor cursor = db.query(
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
            cursor.close();
        }
        
        return events;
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
        event.setEventColor(cursor.getInt(eventColorIndex));
        event.setCreatedAt(cursor.getLong(createdAtIndex));
        event.setUpdatedAt(cursor.getLong(updatedAtIndex));
        event.setEnabled(cursor.getInt(isEnabledIndex) == 1);
        
        return event;
    }
}

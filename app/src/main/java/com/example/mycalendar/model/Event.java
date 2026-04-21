package com.example.mycalendar.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.example.mycalendar.utils.Constants;

public class Event implements Parcelable {
    
    private long id;
    private String title;
    private String description;
    private String location;
    private long startTime;
    private long endTime;
    private int reminderType;
    private long reminderTime;
    private int repeatType;
    private int eventColor;
    private long createdAt;
    private long updatedAt;
    private boolean isEnabled;
    
    public Event() {
        this.id = -1;
        this.title = "";
        this.description = "";
        this.location = "";
        this.startTime = System.currentTimeMillis();
        this.endTime = System.currentTimeMillis() + 3600000;
        this.reminderType = Constants.REMINDER_NONE;
        this.reminderTime = 0;
        this.repeatType = Constants.REPEAT_NONE;
        this.eventColor = Constants.COLOR_PINK;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.isEnabled = true;
    }
    
    protected Event(Parcel in) {
        id = in.readLong();
        title = in.readString();
        description = in.readString();
        location = in.readString();
        startTime = in.readLong();
        endTime = in.readLong();
        reminderType = in.readInt();
        reminderTime = in.readLong();
        repeatType = in.readInt();
        eventColor = in.readInt();
        createdAt = in.readLong();
        updatedAt = in.readLong();
        isEnabled = in.readByte() != 0;
    }
    
    public static final Creator<Event> CREATOR = new Creator<Event>() {
        @Override
        public Event createFromParcel(Parcel in) {
            return new Event(in);
        }
        
        @Override
        public Event[] newArray(int size) {
            return new Event[size];
        }
    };
    
    @Override
    public int describeContents() {
        return 0;
    }
    
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeString(location);
        dest.writeLong(startTime);
        dest.writeLong(endTime);
        dest.writeInt(reminderType);
        dest.writeLong(reminderTime);
        dest.writeInt(repeatType);
        dest.writeInt(eventColor);
        dest.writeLong(createdAt);
        dest.writeLong(updatedAt);
        dest.writeByte((byte) (isEnabled ? 1 : 0));
    }
    
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
        updateReminderTime();
    }
    
    public long getEndTime() {
        return endTime;
    }
    
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
    
    public int getReminderType() {
        return reminderType;
    }
    
    public void setReminderType(int reminderType) {
        this.reminderType = reminderType;
        updateReminderTime();
    }
    
    public long getReminderTime() {
        return reminderTime;
    }
    
    public void setReminderTime(long reminderTime) {
        this.reminderTime = reminderTime;
    }
    
    public int getRepeatType() {
        return repeatType;
    }
    
    public void setRepeatType(int repeatType) {
        this.repeatType = repeatType;
    }
    
    public int getEventColor() {
        return eventColor;
    }
    
    public void setEventColor(int eventColor) {
        this.eventColor = eventColor;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public long getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public boolean isEnabled() {
        return isEnabled;
    }
    
    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }
    
    private void updateReminderTime() {
        if (reminderType == Constants.REMINDER_NONE) {
            this.reminderTime = 0;
        } else {
            this.reminderTime = startTime - (reminderType * 60L * 1000L);
        }
    }
    
    public boolean hasReminder() {
        return reminderType != Constants.REMINDER_NONE && isEnabled;
    }
    
    public boolean isRepeating() {
        return repeatType != Constants.REPEAT_NONE;
    }
}

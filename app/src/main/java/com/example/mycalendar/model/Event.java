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
    private int repeatEndType;
    private int repeatEndCount;
    private long repeatEndDate;
    private int repeatWeekDays;
    private int repeatMonthDay;
    private int repeatOccurrences;
    private int eventColor;
    private long createdAt;
    private long updatedAt;
    private boolean isEnabled;
    
    private long instanceStartTime;
    private long instanceEndTime;
    private boolean isInstance;
    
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
        this.repeatEndType = Constants.REPEAT_END_NEVER;
        this.repeatEndCount = 0;
        this.repeatEndDate = 0;
        this.repeatWeekDays = Constants.WEEKDAY_MASK_ALL;
        this.repeatMonthDay = -1;
        this.repeatOccurrences = 0;
        this.eventColor = Constants.COLOR_PINK;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.isEnabled = true;
        this.isInstance = false;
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
        repeatEndType = in.readInt();
        repeatEndCount = in.readInt();
        repeatEndDate = in.readLong();
        repeatWeekDays = in.readInt();
        repeatMonthDay = in.readInt();
        repeatOccurrences = in.readInt();
        eventColor = in.readInt();
        createdAt = in.readLong();
        updatedAt = in.readLong();
        isEnabled = in.readByte() != 0;
        instanceStartTime = in.readLong();
        instanceEndTime = in.readLong();
        isInstance = in.readByte() != 0;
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
        dest.writeInt(repeatEndType);
        dest.writeInt(repeatEndCount);
        dest.writeLong(repeatEndDate);
        dest.writeInt(repeatWeekDays);
        dest.writeInt(repeatMonthDay);
        dest.writeInt(repeatOccurrences);
        dest.writeInt(eventColor);
        dest.writeLong(createdAt);
        dest.writeLong(updatedAt);
        dest.writeByte((byte) (isEnabled ? 1 : 0));
        dest.writeLong(instanceStartTime);
        dest.writeLong(instanceEndTime);
        dest.writeByte((byte) (isInstance ? 1 : 0));
    }
    
    public Event createInstance(long instanceStartTime, long instanceEndTime) {
        Event instance = new Event();
        instance.id = this.id;
        instance.title = this.title;
        instance.description = this.description;
        instance.location = this.location;
        instance.startTime = this.startTime;
        instance.endTime = this.endTime;
        instance.reminderType = this.reminderType;
        instance.reminderTime = this.reminderTime;
        instance.repeatType = this.repeatType;
        instance.repeatEndType = this.repeatEndType;
        instance.repeatEndCount = this.repeatEndCount;
        instance.repeatEndDate = this.repeatEndDate;
        instance.repeatWeekDays = this.repeatWeekDays;
        instance.repeatMonthDay = this.repeatMonthDay;
        instance.repeatOccurrences = this.repeatOccurrences;
        instance.eventColor = this.eventColor;
        instance.createdAt = this.createdAt;
        instance.updatedAt = this.updatedAt;
        instance.isEnabled = this.isEnabled;
        instance.instanceStartTime = instanceStartTime;
        instance.instanceEndTime = instanceEndTime;
        instance.isInstance = true;
        return instance;
    }
    
    public long getEffectiveStartTime() {
        return isInstance ? instanceStartTime : startTime;
    }
    
    public long getEffectiveEndTime() {
        return isInstance ? instanceEndTime : endTime;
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
    
    public int getRepeatEndType() {
        return repeatEndType;
    }
    
    public void setRepeatEndType(int repeatEndType) {
        this.repeatEndType = repeatEndType;
    }
    
    public int getRepeatEndCount() {
        return repeatEndCount;
    }
    
    public void setRepeatEndCount(int repeatEndCount) {
        this.repeatEndCount = repeatEndCount;
    }
    
    public long getRepeatEndDate() {
        return repeatEndDate;
    }
    
    public void setRepeatEndDate(long repeatEndDate) {
        this.repeatEndDate = repeatEndDate;
    }
    
    public int getRepeatWeekDays() {
        return repeatWeekDays;
    }
    
    public void setRepeatWeekDays(int repeatWeekDays) {
        this.repeatWeekDays = repeatWeekDays;
    }
    
    public int getRepeatMonthDay() {
        return repeatMonthDay;
    }
    
    public void setRepeatMonthDay(int repeatMonthDay) {
        this.repeatMonthDay = repeatMonthDay;
    }
    
    public int getRepeatOccurrences() {
        return repeatOccurrences;
    }
    
    public void setRepeatOccurrences(int repeatOccurrences) {
        this.repeatOccurrences = repeatOccurrences;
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
    
    public long getInstanceStartTime() {
        return instanceStartTime;
    }
    
    public void setInstanceStartTime(long instanceStartTime) {
        this.instanceStartTime = instanceStartTime;
    }
    
    public long getInstanceEndTime() {
        return instanceEndTime;
    }
    
    public void setInstanceEndTime(long instanceEndTime) {
        this.instanceEndTime = instanceEndTime;
    }
    
    public boolean isInstance() {
        return isInstance;
    }
    
    public void setInstance(boolean instance) {
        isInstance = instance;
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
    
    public boolean hasRepeatEnd() {
        return repeatEndType != Constants.REPEAT_END_NEVER;
    }
    
    public boolean isRepeatEndByCount() {
        return repeatEndType == Constants.REPEAT_END_AFTER;
    }
    
    public boolean isRepeatEndByDate() {
        return repeatEndType == Constants.REPEAT_END_ON_DATE;
    }
    
    public void addWeekDay(int weekDayConstant) {
        this.repeatWeekDays |= weekDayConstant;
    }
    
    public void removeWeekDay(int weekDayConstant) {
        this.repeatWeekDays &= ~weekDayConstant;
    }
    
    public boolean hasWeekDay(int weekDayConstant) {
        return (this.repeatWeekDays & weekDayConstant) != 0;
    }
    
    public void setToDefaultWeekDays() {
        this.repeatWeekDays = Constants.WEEKDAY_MASK_ALL;
    }
    
    public void setToWeekdaysOnly() {
        this.repeatWeekDays = Constants.WEEKDAY_MASK_WEEKDAYS;
    }
    
    public void setToWeekendOnly() {
        this.repeatWeekDays = Constants.WEEKDAY_MASK_WEEKEND;
    }
}

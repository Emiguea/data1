package com.example.mycalendar.utils;

import android.content.Context;
import android.text.format.DateFormat;

import com.example.mycalendar.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DateTimeUtils {
    
    public static String formatDate(Context context, long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        
        Calendar today = Calendar.getInstance();
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);
        
        if (isSameDay(calendar, today)) {
            return context.getString(R.string.today);
        } else if (isSameDay(calendar, tomorrow)) {
            return context.getString(R.string.tomorrow);
        } else {
            java.text.DateFormat dateFormat = DateFormat.getDateFormat(context);
            return dateFormat.format(calendar.getTime());
        }
    }
    
    public static String formatTime(Context context, long timestamp) {
        java.text.DateFormat timeFormat = DateFormat.getTimeFormat(context);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        return timeFormat.format(calendar.getTime());
    }
    
    public static String formatDateTime(Context context, long timestamp) {
        return formatDate(context, timestamp) + " " + formatTime(context, timestamp);
    }
    
    public static String formatDuration(long startTime, long endTime) {
        long duration = endTime - startTime;
        if (duration <= 0) {
            return "";
        }
        
        long hours = TimeUnit.MILLISECONDS.toHours(duration);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(duration) - TimeUnit.HOURS.toMinutes(hours);
        
        if (hours > 0 && minutes > 0) {
            return hours + "小时" + minutes + "分钟";
        } else if (hours > 0) {
            return hours + "小时";
        } else {
            return minutes + "分钟";
        }
    }
    
    public static String getReminderText(Context context, int reminderType) {
        switch (reminderType) {
            case Constants.REMINDER_NONE:
                return context.getString(R.string.reminder_none);
            case Constants.REMINDER_AT_TIME:
                return context.getString(R.string.reminder_at_time);
            case Constants.REMINDER_5_MIN:
                return context.getString(R.string.reminder_5_min);
            case Constants.REMINDER_15_MIN:
                return context.getString(R.string.reminder_15_min);
            case Constants.REMINDER_30_MIN:
                return context.getString(R.string.reminder_30_min);
            case Constants.REMINDER_1_HOUR:
                return context.getString(R.string.reminder_1_hour);
            case Constants.REMINDER_1_DAY:
                return context.getString(R.string.reminder_1_day);
            default:
                return context.getString(R.string.reminder_none);
        }
    }
    
    public static String getRepeatText(Context context, int repeatType) {
        switch (repeatType) {
            case Constants.REPEAT_NONE:
                return context.getString(R.string.repeat_none);
            case Constants.REPEAT_DAILY:
                return context.getString(R.string.repeat_daily);
            case Constants.REPEAT_WEEKLY:
                return context.getString(R.string.repeat_weekly);
            case Constants.REPEAT_MONTHLY:
                return context.getString(R.string.repeat_monthly);
            case Constants.REPEAT_YEARLY:
                return context.getString(R.string.repeat_yearly);
            default:
                return context.getString(R.string.repeat_none);
        }
    }
    
    public static int getEventColorResId(int colorIndex) {
        switch (colorIndex) {
            case Constants.COLOR_PINK:
                return R.color.event_color_pink;
            case Constants.COLOR_ROSE:
                return R.color.event_color_rose;
            case Constants.COLOR_CORAL:
                return R.color.event_color_coral;
            case Constants.COLOR_PEACH:
                return R.color.event_color_peach;
            case Constants.COLOR_LILAC:
                return R.color.event_color_lilac;
            case Constants.COLOR_MINT:
                return R.color.event_color_mint;
            default:
                return R.color.event_color_pink;
        }
    }
    
    public static boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }
    
    public static long getStartOfDay(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }
    
    public static long getEndOfDay(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTimeInMillis();
    }
    
    public static long addDays(long timestamp, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.add(Calendar.DAY_OF_YEAR, days);
        return calendar.getTimeInMillis();
    }
    
    public static long addWeeks(long timestamp, int weeks) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.add(Calendar.WEEK_OF_YEAR, weeks);
        return calendar.getTimeInMillis();
    }
    
    public static long addMonths(long timestamp, int months) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.add(Calendar.MONTH, months);
        return calendar.getTimeInMillis();
    }
    
    public static long addYears(long timestamp, int years) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.add(Calendar.YEAR, years);
        return calendar.getTimeInMillis();
    }
    
    public static int calendarDayToWeekDayConstant(int calendarDayOfWeek) {
        switch (calendarDayOfWeek) {
            case Calendar.SUNDAY:
                return Constants.WEEKDAY_SUNDAY;
            case Calendar.MONDAY:
                return Constants.WEEKDAY_MONDAY;
            case Calendar.TUESDAY:
                return Constants.WEEKDAY_TUESDAY;
            case Calendar.WEDNESDAY:
                return Constants.WEEKDAY_WEDNESDAY;
            case Calendar.THURSDAY:
                return Constants.WEEKDAY_THURSDAY;
            case Calendar.FRIDAY:
                return Constants.WEEKDAY_FRIDAY;
            case Calendar.SATURDAY:
                return Constants.WEEKDAY_SATURDAY;
            default:
                return Constants.WEEKDAY_SUNDAY;
        }
    }
    
    public static int weekDayConstantToCalendarDay(int weekDayConstant) {
        switch (weekDayConstant) {
            case Constants.WEEKDAY_SUNDAY:
                return Calendar.SUNDAY;
            case Constants.WEEKDAY_MONDAY:
                return Calendar.MONDAY;
            case Constants.WEEKDAY_TUESDAY:
                return Calendar.TUESDAY;
            case Constants.WEEKDAY_WEDNESDAY:
                return Calendar.WEDNESDAY;
            case Constants.WEEKDAY_THURSDAY:
                return Calendar.THURSDAY;
            case Constants.WEEKDAY_FRIDAY:
                return Calendar.FRIDAY;
            case Constants.WEEKDAY_SATURDAY:
                return Calendar.SATURDAY;
            default:
                return Calendar.SUNDAY;
        }
    }
    
    public static boolean isDayInWeekDays(long timestamp, int weekDaysMask) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        int calendarDay = calendar.get(Calendar.DAY_OF_WEEK);
        int weekDayConstant = calendarDayToWeekDayConstant(calendarDay);
        return (weekDaysMask & weekDayConstant) != 0;
    }
    
    public static long calculateNextRepeatDate(com.example.mycalendar.model.Event event, long fromTime) {
        if (!event.isRepeating()) {
            return -1;
        }
        
        long currentTime = event.getStartTime();
        if (currentTime <= fromTime) {
            currentTime = fromTime + 60000;
        }
        
        Calendar baseCal = Calendar.getInstance();
        baseCal.setTimeInMillis(event.getStartTime());
        
        Calendar checkCal = Calendar.getInstance();
        checkCal.setTimeInMillis(currentTime);
        
        long duration = event.getEndTime() - event.getStartTime();
        
        switch (event.getRepeatType()) {
            case Constants.REPEAT_DAILY:
                while (checkCal.getTimeInMillis() <= fromTime) {
                    checkCal.add(Calendar.DAY_OF_YEAR, 1);
                }
                return checkCal.getTimeInMillis();
                
            case Constants.REPEAT_WEEKLY:
                while (checkCal.getTimeInMillis() <= fromTime || 
                       !isDayInWeekDays(checkCal.getTimeInMillis(), event.getRepeatWeekDays())) {
                    checkCal.add(Calendar.DAY_OF_YEAR, 1);
                }
                return checkCal.getTimeInMillis();
                
            case Constants.REPEAT_MONTHLY:
                int targetDay;
                if (event.getRepeatMonthDay() > 0) {
                    targetDay = event.getRepeatMonthDay();
                } else {
                    targetDay = baseCal.get(Calendar.DAY_OF_MONTH);
                }
                
                while (checkCal.getTimeInMillis() <= fromTime) {
                    int maxDay = checkCal.getActualMaximum(Calendar.DAY_OF_MONTH);
                    int actualDay = Math.min(targetDay, maxDay);
                    checkCal.set(Calendar.DAY_OF_MONTH, actualDay);
                    
                    if (checkCal.getTimeInMillis() <= fromTime) {
                        checkCal.add(Calendar.MONTH, 1);
                    } else {
                        break;
                    }
                }
                return checkCal.getTimeInMillis();
                
            case Constants.REPEAT_YEARLY:
                while (checkCal.getTimeInMillis() <= fromTime) {
                    checkCal.add(Calendar.YEAR, 1);
                }
                return checkCal.getTimeInMillis();
                
            default:
                return -1;
        }
    }
    
    public static boolean isRepeatEnded(com.example.mycalendar.model.Event event, long checkTime, int occurrences) {
        if (!event.hasRepeatEnd()) {
            return false;
        }
        
        switch (event.getRepeatEndType()) {
            case Constants.REPEAT_END_AFTER:
                return occurrences >= event.getRepeatEndCount();
                
            case Constants.REPEAT_END_ON_DATE:
                return checkTime > event.getRepeatEndDate();
                
            default:
                return false;
        }
    }
    
    public static String getWeekDaysDisplayText(Context context, int weekDaysMask) {
        StringBuilder builder = new StringBuilder();
        String[] dayNames = context.getResources().getStringArray(R.array.weekday_names);
        
        int[] constants = {
                Constants.WEEKDAY_SUNDAY,
                Constants.WEEKDAY_MONDAY,
                Constants.WEEKDAY_TUESDAY,
                Constants.WEEKDAY_WEDNESDAY,
                Constants.WEEKDAY_THURSDAY,
                Constants.WEEKDAY_FRIDAY,
                Constants.WEEKDAY_SATURDAY
        };
        
        boolean first = true;
        for (int i = 0; i < constants.length; i++) {
            if ((weekDaysMask & constants[i]) != 0) {
                if (!first) {
                    builder.append(", ");
                }
                builder.append(dayNames[i]);
                first = false;
            }
        }
        
        return builder.toString();
    }
    
    public static String getRepeatEndDisplayText(Context context, com.example.mycalendar.model.Event event) {
        if (!event.hasRepeatEnd()) {
            return context.getString(R.string.repeat_end_never);
        }
        
        switch (event.getRepeatEndType()) {
            case Constants.REPEAT_END_AFTER:
                return context.getString(R.string.repeat_end_after, event.getRepeatEndCount());
                
            case Constants.REPEAT_END_ON_DATE:
                return context.getString(R.string.repeat_end_on, formatDate(context, event.getRepeatEndDate()));
                
            default:
                return "";
        }
    }
}

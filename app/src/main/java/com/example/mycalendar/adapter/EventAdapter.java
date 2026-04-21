package com.example.mycalendar.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycalendar.R;
import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;
import com.example.mycalendar.utils.DateTimeUtils;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    
    private final Context context;
    private List<Event> events;
    private final OnEventClickListener listener;
    
    public interface OnEventClickListener {
        void onEventClick(Event event);
    }
    
    public EventAdapter(Context context, OnEventClickListener listener) {
        this.context = context;
        this.listener = listener;
    }
    
    public void setEvents(List<Event> events) {
        this.events = events;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);
        holder.bind(event);
    }
    
    @Override
    public int getItemCount() {
        return events != null ? events.size() : 0;
    }
    
    class EventViewHolder extends RecyclerView.ViewHolder {
        
        private final View colorIndicator;
        private final TextView tvTitle;
        private final TextView tvTime;
        private final LinearLayout locationContainer;
        private final TextView tvLocation;
        private final LinearLayout reminderContainer;
        private final TextView tvReminder;
        private final LinearLayout repeatContainer;
        private final TextView tvRepeat;
        
        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            
            colorIndicator = itemView.findViewById(R.id.color_indicator);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvTime = itemView.findViewById(R.id.tv_time);
            locationContainer = itemView.findViewById(R.id.location_container);
            tvLocation = itemView.findViewById(R.id.tv_location);
            reminderContainer = itemView.findViewById(R.id.reminder_container);
            tvReminder = itemView.findViewById(R.id.tv_reminder);
            repeatContainer = itemView.findViewById(R.id.repeat_container);
            tvRepeat = itemView.findViewById(R.id.tv_repeat);
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onEventClick(events.get(position));
                }
            });
        }
        
        void bind(Event event) {
            tvTitle.setText(event.getTitle());
            
            long effectiveStartTime = event.getEffectiveStartTime();
            long effectiveEndTime = event.getEffectiveEndTime();
            
            String startTime = DateTimeUtils.formatTime(context, effectiveStartTime);
            String endTime = DateTimeUtils.formatTime(context, effectiveEndTime);
            tvTime.setText(startTime + " - " + endTime);
            
            int colorRes = DateTimeUtils.getEventColorResId(event.getEventColor());
            colorIndicator.setBackgroundResource(colorRes);
            
            if (event.getLocation() != null && !event.getLocation().isEmpty()) {
                locationContainer.setVisibility(View.VISIBLE);
                tvLocation.setText(event.getLocation());
            } else {
                locationContainer.setVisibility(View.GONE);
            }
            
            if (event.hasReminder()) {
                reminderContainer.setVisibility(View.VISIBLE);
                tvReminder.setText(DateTimeUtils.getReminderText(context, event.getReminderType()));
            } else {
                reminderContainer.setVisibility(View.GONE);
            }
            
            if (event.isRepeating()) {
                repeatContainer.setVisibility(View.VISIBLE);
                
                StringBuilder repeatText = new StringBuilder();
                repeatText.append(DateTimeUtils.getRepeatText(context, event.getRepeatType()));
                
                if (event.getRepeatType() == Constants.REPEAT_WEEKLY) {
                    String weekDaysText = DateTimeUtils.getWeekDaysDisplayText(context, event.getRepeatWeekDays());
                    if (!weekDaysText.isEmpty()) {
                        repeatText.append(" (").append(weekDaysText).append(")");
                    }
                }
                
                if (event.hasRepeatEnd()) {
                    String endText = DateTimeUtils.getRepeatEndDisplayText(context, event);
                    if (!endText.isEmpty()) {
                        repeatText.append(" - ").append(endText);
                    }
                }
                
                tvRepeat.setText(repeatText.toString());
            } else {
                repeatContainer.setVisibility(View.GONE);
            }
        }
    }
}

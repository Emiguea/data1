package com.example.mycalendar;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.mycalendar.data.EventDao;
import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;
import com.example.mycalendar.utils.DateTimeUtils;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class EditEventActivity extends AppCompatActivity {
    
    private TextInputEditText etTitle;
    private TextInputEditText etLocation;
    private TextInputEditText etDescription;
    private MaterialAutoCompleteTextView actvReminder;
    private MaterialAutoCompleteTextView actvRepeat;
    
    private Button btnStartDate;
    private Button btnStartTime;
    private Button btnEndDate;
    private Button btnEndTime;
    private Button btnSave;
    private Button btnDelete;
    private Button btnCancel;
    
    private EventDao eventDao;
    private Event currentEvent;
    private boolean isNewEvent;
    
    private Calendar startCalendar;
    private Calendar endCalendar;
    private int selectedReminderType;
    private int selectedRepeatType;
    
    private final List<String> reminderOptions = new ArrayList<>();
    private final List<Integer> reminderValues = Arrays.asList(
            Constants.REMINDER_NONE,
            Constants.REMINDER_AT_TIME,
            Constants.REMINDER_5_MIN,
            Constants.REMINDER_15_MIN,
            Constants.REMINDER_30_MIN,
            Constants.REMINDER_1_HOUR,
            Constants.REMINDER_1_DAY
    );
    
    private final List<String> repeatOptions = new ArrayList<>();
    private final List<Integer> repeatValues = Arrays.asList(
            Constants.REPEAT_NONE,
            Constants.REPEAT_DAILY,
            Constants.REPEAT_WEEKLY,
            Constants.REPEAT_MONTHLY,
            Constants.REPEAT_YEARLY
    );
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_event);
        
        initViews();
        initData();
        setupListeners();
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        etTitle = findViewById(R.id.et_title);
        etLocation = findViewById(R.id.et_location);
        etDescription = findViewById(R.id.et_description);
        actvReminder = findViewById(R.id.actv_reminder);
        actvRepeat = findViewById(R.id.actv_repeat);
        
        btnStartDate = findViewById(R.id.btn_start_date);
        btnStartTime = findViewById(R.id.btn_start_time);
        btnEndDate = findViewById(R.id.btn_end_date);
        btnEndTime = findViewById(R.id.btn_end_time);
        btnSave = findViewById(R.id.btn_save);
        btnDelete = findViewById(R.id.btn_delete);
        btnCancel = findViewById(R.id.btn_cancel);
    }
    
    private void initData() {
        eventDao = new EventDao(this);
        startCalendar = Calendar.getInstance();
        endCalendar = Calendar.getInstance();
        endCalendar.add(Calendar.HOUR_OF_DAY, 1);
        
        initOptions();
        
        isNewEvent = getIntent().getBooleanExtra(Constants.EXTRA_IS_NEW_EVENT, true);
        long eventId = getIntent().getLongExtra(Constants.EXTRA_EVENT_ID, -1);
        
        if (!isNewEvent && eventId != -1) {
            currentEvent = eventDao.getEventById(eventId);
            if (currentEvent != null) {
                loadEventData();
                btnDelete.setVisibility(View.VISIBLE);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(R.string.title_edit_event);
                }
            }
        }
        
        updateDateTimeButtons();
    }
    
    private void initOptions() {
        reminderOptions.add(getString(R.string.reminder_none));
        reminderOptions.add(getString(R.string.reminder_at_time));
        reminderOptions.add(getString(R.string.reminder_5_min));
        reminderOptions.add(getString(R.string.reminder_15_min));
        reminderOptions.add(getString(R.string.reminder_30_min));
        reminderOptions.add(getString(R.string.reminder_1_hour));
        reminderOptions.add(getString(R.string.reminder_1_day));
        
        repeatOptions.add(getString(R.string.repeat_none));
        repeatOptions.add(getString(R.string.repeat_daily));
        repeatOptions.add(getString(R.string.repeat_weekly));
        repeatOptions.add(getString(R.string.repeat_monthly));
        repeatOptions.add(getString(R.string.repeat_yearly));
        
        android.widget.ArrayAdapter<String> reminderAdapter = new android.widget.ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, reminderOptions);
        actvReminder.setAdapter(reminderAdapter);
        actvReminder.setText(reminderOptions.get(0), false);
        selectedReminderType = Constants.REMINDER_NONE;
        
        android.widget.ArrayAdapter<String> repeatAdapter = new android.widget.ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, repeatOptions);
        actvRepeat.setAdapter(repeatAdapter);
        actvRepeat.setText(repeatOptions.get(0), false);
        selectedRepeatType = Constants.REPEAT_NONE;
    }
    
    private void loadEventData() {
        etTitle.setText(currentEvent.getTitle());
        etLocation.setText(currentEvent.getLocation());
        etDescription.setText(currentEvent.getDescription());
        
        startCalendar.setTimeInMillis(currentEvent.getStartTime());
        endCalendar.setTimeInMillis(currentEvent.getEndTime());
        
        selectedReminderType = currentEvent.getReminderType();
        int reminderIndex = reminderValues.indexOf(selectedReminderType);
        if (reminderIndex >= 0) {
            actvReminder.setText(reminderOptions.get(reminderIndex), false);
        }
        
        selectedRepeatType = currentEvent.getRepeatType();
        int repeatIndex = repeatValues.indexOf(selectedRepeatType);
        if (repeatIndex >= 0) {
            actvRepeat.setText(repeatOptions.get(repeatIndex), false);
        }
    }
    
    private void setupListeners() {
        btnStartDate.setOnClickListener(v -> showDatePickerDialog(startCalendar, (view, year, month, dayOfMonth) -> {
            startCalendar.set(Calendar.YEAR, year);
            startCalendar.set(Calendar.MONTH, month);
            startCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            
            if (endCalendar.before(startCalendar)) {
                endCalendar.setTimeInMillis(startCalendar.getTimeInMillis());
                endCalendar.add(Calendar.HOUR_OF_DAY, 1);
            }
            updateDateTimeButtons();
        }));
        
        btnStartTime.setOnClickListener(v -> showTimePickerDialog(startCalendar, (view, hourOfDay, minute) -> {
            startCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            startCalendar.set(Calendar.MINUTE, minute);
            startCalendar.set(Calendar.SECOND, 0);
            startCalendar.set(Calendar.MILLISECOND, 0);
            
            if (endCalendar.before(startCalendar)) {
                endCalendar.setTimeInMillis(startCalendar.getTimeInMillis());
                endCalendar.add(Calendar.HOUR_OF_DAY, 1);
            }
            updateDateTimeButtons();
        }));
        
        btnEndDate.setOnClickListener(v -> showDatePickerDialog(endCalendar, (view, year, month, dayOfMonth) -> {
            endCalendar.set(Calendar.YEAR, year);
            endCalendar.set(Calendar.MONTH, month);
            endCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateTimeButtons();
        }));
        
        btnEndTime.setOnClickListener(v -> showTimePickerDialog(endCalendar, (view, hourOfDay, minute) -> {
            endCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            endCalendar.set(Calendar.MINUTE, minute);
            endCalendar.set(Calendar.SECOND, 0);

            endCalendar.set(Calendar.MILLISECOND, 0);
            updateDateTimeButtons();
        }));
        
        actvReminder.setOnItemClickListener((parent, view, position, id) -> {
            selectedReminderType = reminderValues.get(position);
        });
        
        actvRepeat.setOnItemClickListener((parent, view, position, id) -> {
            selectedRepeatType = repeatValues.get(position);
        });
        
        btnSave.setOnClickListener(v -> saveEvent());
        
        btnDelete.setOnClickListener(v -> confirmDeleteEvent());
        
        btnCancel.setOnClickListener(v -> finish());
    }
    
    private void showDatePickerDialog(Calendar calendar, DatePickerDialog.OnDateSetListener listener) {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                listener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }
    
    private void showTimePickerDialog(Calendar calendar, TimePickerDialog.OnTimeSetListener listener) {
        boolean is24Hour = android.text.format.DateFormat.is24HourFormat(this);
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                listener,
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                is24Hour
        );
        dialog.show();
    }
    
    private void updateDateTimeButtons() {
        btnStartDate.setText(DateTimeUtils.formatDate(this, startCalendar.getTimeInMillis()));
        btnStartTime.setText(DateTimeUtils.formatTime(this, startCalendar.getTimeInMillis()));
        btnEndDate.setText(DateTimeUtils.formatDate(this, endCalendar.getTimeInMillis()));
        btnEndTime.setText(DateTimeUtils.formatTime(this, endCalendar.getTimeInMillis()));
    }
    
    private void saveEvent() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        
        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.hint_event_title) + "不能为空");
            etTitle.requestFocus();
            return;
        }
        
        if (endCalendar.before(startCalendar)) {
            Toast.makeText(this, "结束时间不能早于开始时间", Toast.LENGTH_SHORT).show();
            return;
        }
        
        Event event;
        if (isNewEvent) {
            event = new Event();
        } else {
            event = currentEvent;
        }
        
        event.setTitle(title);
        event.setLocation(etLocation.getText() != null ? etLocation.getText().toString().trim() : "");
        event.setDescription(etDescription.getText() != null ? etDescription.getText().toString().trim() : "");
        event.setStartTime(startCalendar.getTimeInMillis());
        event.setEndTime(endCalendar.getTimeInMillis());
        event.setReminderType(selectedReminderType);
        event.setRepeatType(selectedRepeatType);
        
        boolean success;
        if (isNewEvent) {
            long id = eventDao.insertEvent(event);
            success = id != -1;
            if (success) {
                event.setId(id);
            }
        } else {
            int rows = eventDao.updateEvent(event);
            success = rows > 0;
        }
        
        if (success) {
            if (event.hasReminder()) {
                scheduleReminder(event);
            } else {
                cancelReminder(event);
            }
            
            Toast.makeText(this, R.string.msg_save_success, Toast.LENGTH_SHORT).show();
            setResult(Constants.RESULT_EVENT_SAVED);
            finish();
        } else {
            Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void confirmDeleteEvent() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.msg_delete_confirm)
                .setPositiveButton(R.string.msg_confirm, (dialog, which) -> deleteEvent())
                .setNegativeButton(R.string.msg_cancel, null)
                .show();
    }
    
    private void deleteEvent() {
        if (currentEvent != null) {
            cancelReminder(currentEvent);
            int rows = eventDao.deleteEvent(currentEvent.getId());
            if (rows > 0) {
                Toast.makeText(this, R.string.msg_delete_success, Toast.LENGTH_SHORT).show();
                setResult(Constants.RESULT_EVENT_DELETED);
                finish();
            } else {
                Toast.makeText(this, "删除失败，请重试", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void scheduleReminder(Event event) {
        ReminderManager.scheduleReminder(this, event);
    }
    
    private void cancelReminder(Event event) {
        ReminderManager.cancelReminder(this, event.getId());
    }
}

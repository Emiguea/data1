package com.example.mycalendar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mycalendar.adapter.EventAdapter;
import com.example.mycalendar.data.EventDao;
import com.example.mycalendar.model.Event;
import com.example.mycalendar.utils.Constants;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity implements EventAdapter.OnEventClickListener {
    
    private EventAdapter eventAdapter;
    private EventDao eventDao;
    private FrameLayout emptyViewContainer;
    private RecyclerView eventsRecyclerView;
    
    private final ActivityResultLauncher<Intent> editEventLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Constants.RESULT_EVENT_SAVED
                        || result.getResultCode() == Constants.RESULT_EVENT_DELETED) {
                    loadEvents();
                }
            }
    );
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();
        initData();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }
    
    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        eventsRecyclerView = findViewById(R.id.events_recycler_view);
        emptyViewContainer = findViewById(R.id.empty_view_container);
        
        eventsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventAdapter = new EventAdapter(this, this);
        eventsRecyclerView.setAdapter(eventAdapter);
        
        FloatingActionButton fabAdd = findViewById(R.id.fab_add);
        fabAdd.setOnClickListener(v -> openEditEventActivity(true, -1));
    }
    
    private void initData() {
        eventDao = new EventDao(this);
    }
    
    private void loadEvents() {
        List<Event> events = eventDao.getAllEvents();
        
        if (events == null || events.isEmpty()) {
            emptyViewContainer.setVisibility(View.VISIBLE);
            eventsRecyclerView.setVisibility(View.GONE);
        } else {
            emptyViewContainer.setVisibility(View.GONE);
            eventsRecyclerView.setVisibility(View.VISIBLE);
            eventAdapter.setEvents(events);
        }
    }
    
    private void openEditEventActivity(boolean isNewEvent, long eventId) {
        Intent intent = new Intent(this, EditEventActivity.class);
        intent.putExtra(Constants.EXTRA_IS_NEW_EVENT, isNewEvent);
        intent.putExtra(Constants.EXTRA_EVENT_ID, eventId);
        editEventLauncher.launch(intent);
    }
    
    @Override
    public void onEventClick(Event event) {
        openEditEventActivity(false, event.getId());
    }
}

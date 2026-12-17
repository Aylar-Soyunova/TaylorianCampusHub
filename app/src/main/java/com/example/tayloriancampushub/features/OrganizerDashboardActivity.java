package com.example.tayloriancampushub.features;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.MainActivity;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.adapters.BoothApplicationAdapter;
import com.example.tayloriancampushub.adapters.EventAdapter;
import com.example.tayloriancampushub.database.DatabaseHelper;
import com.example.tayloriancampushub.models.BoothApplication;
import com.example.tayloriancampushub.models.Event;

public class OrganizerDashboardActivity extends ScreenActivity {
    private EventAdapter events;
    private BoothApplicationAdapter booths;
    private NestedScrollView scroll;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.ORGANIZER)) return;
        setContentView(R.layout.activity_organizer_dashboard);
        db = new DatabaseHelper(this);
        scroll = findViewById(R.id.scroll_activity_organizer_dashboard);
        RecyclerView eventList = findViewById(R.id.organizerEventsRecycler);
        RecyclerView boothList = findViewById(R.id.organizerBoothApplicationsRecycler);
        eventList.setLayoutManager(new LinearLayoutManager(this));
        boothList.setLayoutManager(new LinearLayoutManager(this));
        events = new EventAdapter(this::openEvent);
        booths = new BoothApplicationAdapter(this::reviewBooth);
        eventList.setAdapter(events);
        boothList.setAdapter(booths);
        findViewById(R.id.organizerCreateEvent).setOnClickListener(v -> open(CreateEventActivity.class));
        findViewById(R.id.organizerManageEvents).setOnClickListener(v -> scrollTo(R.id.organizerEventsRecycler));
        findViewById(R.id.organizerReviewBooths).setOnClickListener(v -> scrollTo(R.id.organizerBoothApplicationsRecycler));
        findViewById(R.id.organizerEditProfile).setOnClickListener(v -> open(ProfileActivity.class));
        findViewById(R.id.logoutButton).setOnClickListener(v -> logout());
        findViewById(R.id.navDiscover).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        findViewById(R.id.navEvents).setOnClickListener(v -> {
            Intent intent = new Intent(this, PublicListingActivity.class);
            intent.putExtra(PublicListingActivity.EXTRA_SECTION, PublicListingActivity.EVENTS);
            startActivity(intent);
        });
        findViewById(R.id.navProfile).setOnClickListener(v -> open(ProfileActivity.class));
        refreshLists();
    }

    @Override protected void onResume() {
        super.onResume();
        if (events != null) refreshLists();
    }

    private void refreshLists() {
        java.util.ArrayList<Event> eventRows = db.getEventsByOrganizer(SessionManager.userId(this));
        java.util.ArrayList<BoothApplication> boothRows = db.getBoothApplicationsForOrganizer(SessionManager.userId(this));
        events.submit(eventRows);
        booths.submit(boothRows);
        findViewById(R.id.organizerEventsEmpty).setVisibility(eventRows.isEmpty() ? View.VISIBLE : View.GONE);
        findViewById(R.id.organizerBoothsEmpty).setVisibility(boothRows.isEmpty() ? View.VISIBLE : View.GONE);
        int pending = 0;
        for (BoothApplication application : boothRows)
            if ("Pending".equalsIgnoreCase(application.getStatus())) pending++;
        TextView welcome = findViewById(R.id.subtitle_activity_organizer_dashboard);
        ((TextView) findViewById(R.id.organizerNameText)).setText(SessionManager.name(this));
        welcome.setText("Welcome, " + SessionManager.name(this) + ". Events: " + eventRows.size() + "  •  Booth requests: " + boothRows.size() + "  •  Pending: " + pending);
    }

    private void scrollTo(int viewId) {
        View target = findViewById(viewId);
        if (target == null) return;
        int[] targetPosition = new int[2], scrollPosition = new int[2];
        target.getLocationInWindow(targetPosition);
        scroll.getLocationInWindow(scrollPosition);
        scroll.smoothScrollTo(0, scroll.getScrollY() + targetPosition[1] - scrollPosition[1] - 16);
    }

    private void openEvent(Event event) {
        Intent intent = new Intent(this, EventDetailsActivity.class);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_ID, event.getEventId());
        startActivity(intent);
    }

    private void reviewBooth(BoothApplication application, boolean approve) {
        if (!"Pending".equalsIgnoreCase(application.getStatus())) {
            toast("This application has already been reviewed.");
            return;
        }
        String status = approve ? "Accepted" : "Rejected";
        if (db.setBoothStatus(application.getBoothId(), status, SessionManager.userId(this))) {
            toast(approve ? "Booth application approved." : "Booth application rejected.");
            refreshLists();
        } else toast("Could not update this booth application.");
    }
}




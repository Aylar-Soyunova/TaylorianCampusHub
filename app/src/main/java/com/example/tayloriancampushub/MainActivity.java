package com.example.tayloriancampushub;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import androidx.core.widget.NestedScrollView;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.adapters.EventAdapter;
import com.example.tayloriancampushub.adapters.JobAdapter;
import com.example.tayloriancampushub.database.DatabaseHelper;
import com.example.tayloriancampushub.features.AuthActivity;
import com.example.tayloriancampushub.features.AuthPrompt;
import com.example.tayloriancampushub.features.BoothOwnerDashboardActivity;
import com.example.tayloriancampushub.features.EventDetailsActivity;
import com.example.tayloriancampushub.features.JobDetailsActivity;
import com.example.tayloriancampushub.features.OrganizerDashboardActivity;
import com.example.tayloriancampushub.features.ProfileActivity;
import com.example.tayloriancampushub.features.PublicListingActivity;
import com.example.tayloriancampushub.features.StudentActivity;
import com.example.tayloriancampushub.features.AdminDashboardActivity;
import com.example.tayloriancampushub.models.Event;
import com.example.tayloriancampushub.models.Job;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    private DatabaseHelper db;
    private EventAdapter events, booths;
    private JobAdapter jobs;
    private List<Event> allEvents = new ArrayList<>();
    private List<Job> allJobs = new ArrayList<>();
    private TextInputEditText search;
    private NestedScrollView scroll;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state == null && Intent.ACTION_MAIN.equals(getIntent().getAction())
                && getIntent().hasCategory(Intent.CATEGORY_LAUNCHER)) SessionManager.clear(this);
        setContentView(R.layout.activity_main);
        View root = findViewById(R.id.main);
        final int baseTop = root.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            int topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            view.setPadding(view.getPaddingLeft(), baseTop + topInset, view.getPaddingRight(), view.getPaddingBottom());
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
        db = new DatabaseHelper(this);
        scroll = findViewById(R.id.mainScroll);
        search = findViewById(R.id.discoverSearch);
        RecyclerView eventList = findViewById(R.id.recyclerViewEvents);
        RecyclerView boothList = findViewById(R.id.recyclerViewBooths);
        RecyclerView jobList = findViewById(R.id.recyclerViewJobs);
        eventList.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        boothList.setLayoutManager(new LinearLayoutManager(this));
        jobList.setLayoutManager(new LinearLayoutManager(this));
        events = new EventAdapter(this::openEvent, R.layout.item_event_compact);
        booths = new EventAdapter(this::openEvent, R.layout.item_event_compact);
        jobs = new JobAdapter(this::openJob, R.layout.item_job_compact);
        eventList.setAdapter(events);
        boothList.setAdapter(booths);
        jobList.setAdapter(jobs);

        findViewById(R.id.homeAccountButton).setOnClickListener(v -> {
            startActivity(new Intent(this, SessionManager.isLoggedIn(this) ? ProfileActivity.class : AuthActivity.class));
        });
        findViewById(R.id.discoverEvents).setOnClickListener(v -> openPublicListing(PublicListingActivity.EVENTS));
        findViewById(R.id.discoverBooths).setOnClickListener(v -> openPublicListing(PublicListingActivity.BOOTHS));
        findViewById(R.id.discoverJobs).setOnClickListener(v -> openPublicListing(PublicListingActivity.JOBS));
        findViewById(R.id.seeAllEvents).setOnClickListener(v -> openPublicListing(PublicListingActivity.EVENTS));
        findViewById(R.id.seeAllBooths).setOnClickListener(v -> openPublicListing(PublicListingActivity.BOOTHS));
        findViewById(R.id.seeAllJobs).setOnClickListener(v -> openPublicListing(PublicListingActivity.JOBS));
        findViewById(R.id.navDiscover).setOnClickListener(v -> scroll.smoothScrollTo(0, 0));
        findViewById(R.id.navEvents).setOnClickListener(v -> openPublicListing(PublicListingActivity.EVENTS));
        findViewById(R.id.navActivity).setOnClickListener(v -> { if (SessionManager.isLoggedIn(this)) openRoleHome(); else AuthPrompt.showLoginRequired(this); });
        findViewById(R.id.navProfile).setOnClickListener(v -> {
            if (SessionManager.isLoggedIn(this)) startActivity(new Intent(this, ProfileActivity.class));
            else AuthPrompt.showLoginRequired(this);
        });
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int count, int after) { }
            public void onTextChanged(CharSequence s, int st, int before, int count) { render(s.toString()); }
            public void afterTextChanged(Editable e) { }
        });
        loadData();
    }

    @Override protected void onResume() {
        super.onResume();
        TextView account = findViewById(R.id.homeAccountButton);
        if (account != null) account.setText(SessionManager.isLoggedIn(this) ? "Profile" : "Sign in");
        if (db != null) loadData();
    }

    private void loadData() {
        allEvents = db.getPublishedEvents();
        if (allEvents.isEmpty() && db.getAllEvents().isEmpty()) {
            db.insertEvent(new Event(0, "Taylor's Food and Culture Fest",
                    "Campus event with student booths, activities and jobs.", "Campus Festival", "Grand Hall", 24, 1));
            allEvents = db.getPublishedEvents();
        }
        allJobs = db.getAllOpenJobs();
        render(search == null || search.getText() == null ? "" : search.getText().toString());
    }

    private void render(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        ArrayList<Event> eventRows = new ArrayList<>(), boothRows = new ArrayList<>();
        for (Event event : allEvents) {
            if (matches(q, event.getTitle(), event.getLocation(), event.getCategory())) eventRows.add(event);
            if (event.isApplicationOpen() && event.getBoothCapacity() > 0
                    && matches(q, event.getTitle(), event.getLocation(), event.getCategory())) boothRows.add(event);
        }
        ArrayList<Job> jobRows = new ArrayList<>();
        for (Job job : allJobs)
            if (matches(q, job.getJobTitle(), job.getDescription(), job.getRequirements())) jobRows.add(job);
        events.submit(eventRows);
        booths.submit(boothRows);
        jobs.submit(jobRows);
    }

    private boolean matches(String query, String... values) {
        if (query.isEmpty()) return true;
        for (String value : values)
            if (value != null && value.toLowerCase(java.util.Locale.ROOT).contains(query)) return true;
        return false;
    }

    private void scrollTo(int id) {
        View target = findViewById(id);
        if (target != null) scroll.smoothScrollTo(0, target.getTop());
    }

    private void openPublicListing(String section) {
        Intent intent = new Intent(this, PublicListingActivity.class);
        intent.putExtra(PublicListingActivity.EXTRA_SECTION, section);
        startActivity(intent);
    }
    private void openRoleHome() {
        String role = SessionManager.role(this);
        Class<?> target = SessionManager.STUDENT.equalsIgnoreCase(role) ? StudentActivity.class
                : SessionManager.OWNER.equalsIgnoreCase(role) ? BoothOwnerDashboardActivity.class
                : SessionManager.ORGANIZER.equalsIgnoreCase(role) ? OrganizerDashboardActivity.class
                : SessionManager.ADMIN.equalsIgnoreCase(role) ? AdminDashboardActivity.class : AuthActivity.class;
        startActivity(new Intent(this, target));
    }

    private void openEvent(Event event) {
        Intent intent = new Intent(this, EventDetailsActivity.class);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_ID, event.getEventId());
        startActivity(intent);
    }

    private void openJob(Job job) {
        Intent intent = new Intent(this, JobDetailsActivity.class);
        intent.putExtra(JobDetailsActivity.EXTRA_JOB_ID, job.getJobId());
        startActivity(intent);
    }
}



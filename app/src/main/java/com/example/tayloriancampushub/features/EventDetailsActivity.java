package com.example.tayloriancampushub.features;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.adapters.JobAdapter;
import com.example.tayloriancampushub.models.Event;
import com.example.tayloriancampushub.models.Job;
import com.example.tayloriancampushub.models.User;
import java.util.List;

public class EventDetailsActivity extends ScreenActivity {
    public static final String EXTRA_EVENT_ID = "event_id";
    private int eventId;
    private Event event;
    private RecyclerView jobs;
    private TextView jobsEmpty;
    private NestedScrollView pageScroll;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_event_details);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        eventId = getIntent().getIntExtra(EXTRA_EVENT_ID, -1);
        event = db.getEventById(eventId);
        if (event == null) { toast("That event is no longer available."); finish(); return; }
        pageScroll = findViewById(R.id.scroll_activity_event_details);
        setText(R.id.title_activity_event_details, event.getTitle());
        setText(R.id.eventSummaryTitle, event.getTitle());
        setText(R.id.subtitle_activity_event_details, event.getCategory());
        if (event.getBannerUri() != null && !event.getBannerUri().isEmpty()) {
            try { ((android.widget.ImageView) findViewById(R.id.eventBanner)).setImageURI(Uri.parse(event.getBannerUri())); }
            catch (Exception ignored) { }
        }
        setText(R.id.eventDateText, dateRange(event.getStartDate(), event.getEndDate()));
        setText(R.id.eventTimeText, timeRange(event.getStartTime(), event.getEndTime()));
        setText(R.id.eventLocationText, "Location: " + event.getLocation());
        setText(R.id.eventDescriptionText, event.getDescription());
        setText(R.id.eventCategoryText, "Category: " + event.getCategory());
        setText(R.id.eventBoothCapacityText, "Booth capacity: " + event.getBoothCapacity());
        setText(R.id.eventBoothRentalPriceText, event.hasBoothRentalPrice()
                ? String.format(java.util.Locale.ROOT, "Booth rental price: RM %.2f", event.getBoothRentalPrice())
                : "Booth rental price: Not specified");
        setText(R.id.eventStatus, event.isApplicationOpen() ? "Applications open" : event.getStatus());
        User organiser = db.getUserById(event.getOrganizerId());
        setText(R.id.eventOrganizerText, "Organised by " + (organiser == null ? "the event organiser" : organiser.getFullName()));
        setLeadingIcon(R.id.eventDateText, R.drawable.ic_event_date);

        jobs = findViewById(R.id.eventJobsRecycler);
        jobsEmpty = findViewById(R.id.eventJobsEmpty);
        jobs.setLayoutManager(new LinearLayoutManager(this));
        List<Job> jobRows = db.getJobsByEvent(eventId);
        jobs.setAdapter(new JobAdapter(this::openJob));
        ((JobAdapter) jobs.getAdapter()).submit(jobRows);
        jobs.setVisibility(View.GONE);
        jobsEmpty.setVisibility(View.GONE);
        jobsEmpty.setText("No job listings are available for this event yet.");

        View applyBooth = findViewById(R.id.eventApplyBooth);
        if (!event.isApplicationOpen()) {
            applyBooth.setEnabled(false);
            ((com.google.android.material.button.MaterialButton) applyBooth).setText("Booth applications closed");
        }
        applyBooth.setOnClickListener(v -> {
            if (!event.isApplicationOpen()) { UiMessages.showError(this, "Booth applications are closed for this event."); return; }
            if (!SessionManager.isLoggedIn(this)) {
                AuthPrompt.showForApplication(this, AuthActivity.CONTINUE_APPLY_BOOTH, eventId);
                return;
            }
            if (!SessionManager.sameRole(SessionManager.role(this), SessionManager.STUDENT)
                    && !SessionManager.sameRole(SessionManager.role(this), SessionManager.OWNER)) {
                UiMessages.showError(this, "Students and booth owners can apply for a booth."); return;
            }
            open(BoothApplicationActivity.class, EXTRA_EVENT_ID, eventId);
        });

        com.google.android.material.button.MaterialButtonToggleGroup tabs = findViewById(R.id.eventTabsGroup);
        tabs.check(R.id.eventTabOverview);
        tabs.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            boolean showJobs = checkedId == R.id.eventTabJobs;
            jobs.setVisibility(showJobs && !jobRows.isEmpty() ? View.VISIBLE : View.GONE);
            jobsEmpty.setVisibility(showJobs && jobRows.isEmpty() ? View.VISIBLE : View.GONE);
            View target = showJobs ? (jobRows.isEmpty() ? jobsEmpty : jobs)
                    : checkedId == R.id.eventTabBooths ? applyBooth : findViewById(R.id.eventSummaryCard);
            scrollTo(target);
        });
        findViewById(R.id.eventViewJobs).setOnClickListener(v -> tabs.check(R.id.eventTabJobs));
        findViewById(R.id.eventMapButton).setOnClickListener(v -> {
            Intent intent = new Intent(this, EventMapActivity.class);
            intent.putExtra(EXTRA_EVENT_ID, event.getEventId());
            intent.putExtra("event_title", event.getTitle());
            intent.putExtra("event_location", event.getLocation());
            startActivity(intent);
        });
        View edit = findViewById(R.id.eventEditButton);
        boolean owner = SessionManager.sameRole(SessionManager.role(this), SessionManager.ORGANIZER)
                && event.getOrganizerId() == SessionManager.userId(this);
        boolean admin = SessionManager.sameRole(SessionManager.role(this), SessionManager.ADMIN);
        edit.setVisibility(owner || admin ? View.VISIBLE : View.GONE);
        edit.setOnClickListener(v -> open(CreateEventActivity.class, EXTRA_EVENT_ID, eventId));
        View delete = findViewById(R.id.eventDeleteButton);
        delete.setVisibility(owner ? View.VISIBLE : View.GONE);
        delete.setOnClickListener(v -> {
            if (db.deleteEvent(eventId, SessionManager.userId(this))) { toast("Event deleted."); finish(); }
            else toast("Could not delete this event.");
        });
    }

    private String dateRange(String start, String end) {
        if (start == null || start.trim().isEmpty()) start = "Not specified";
        if (end == null || end.trim().isEmpty() || end.trim().equals(start.trim())) return "Date: " + start;
        return "Date: " + start + " to " + end;
    }

    private String timeRange(String start, String end) {
        if (start == null || start.trim().isEmpty()) start = "Not specified";
        if (end == null || end.trim().isEmpty() || end.trim().equals(start.trim())) return "Time: " + start;
        return "Time: " + start + " to " + end;
    }

    private void scrollTo(View target) {
        if (target == null) return;
        int[] targetPosition = new int[2], scrollPosition = new int[2];
        target.getLocationInWindow(targetPosition);
        pageScroll.getLocationInWindow(scrollPosition);
        pageScroll.smoothScrollTo(0, pageScroll.getScrollY() + targetPosition[1] - scrollPosition[1] - 12);
    }

    private void openJob(Job job) {
        Intent intent = new Intent(this, JobDetailsActivity.class);
        intent.putExtra(JobDetailsActivity.EXTRA_JOB_ID, job.getJobId());
        startActivity(intent);
    }

    private void setText(int id, String value) {
        TextView view = findViewById(id);
        if (view != null) view.setText(value == null ? "" : value);
    }

    private void setLeadingIcon(int id, int drawableId) {
        TextView view = findViewById(id);
        android.graphics.drawable.Drawable icon = getDrawable(drawableId);
        if (icon != null) {
            icon = icon.mutate(); icon.setTint(getColor(R.color.campus_blue));
            view.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null);
            view.setCompoundDrawablePadding((int) (8 * getResources().getDisplayMetrics().density));
        }
    }
}

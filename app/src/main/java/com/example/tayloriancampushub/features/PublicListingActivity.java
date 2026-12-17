package com.example.tayloriancampushub.features;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.adapters.EventAdapter;
import com.example.tayloriancampushub.adapters.JobAdapter;
import com.example.tayloriancampushub.database.DatabaseHelper;
import com.example.tayloriancampushub.models.Event;
import com.example.tayloriancampushub.models.Job;

import java.util.ArrayList;
import java.util.List;

/** Public full lists opened from Discover's See all links. */
public class PublicListingActivity extends ScreenActivity {
    public static final String EXTRA_SECTION = "public_section";
    public static final String EVENTS = "events";
    public static final String BOOTHS = "booths";
    public static final String JOBS = "jobs";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_public_listing);

        String section = getIntent().getStringExtra(EXTRA_SECTION);
        if (section == null) section = EVENTS;
        section = section.toLowerCase(java.util.Locale.ROOT);

        TextView title = findViewById(R.id.publicListingTitle);
        TextView empty = findViewById(R.id.publicListingEmpty);
        RecyclerView list = findViewById(R.id.publicListingRecycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        DatabaseHelper database = new DatabaseHelper(this);

        if (JOBS.equals(section)) {
            title.setText("Campus Jobs");
            List<Job> rows = database.getAllOpenJobs();
            JobAdapter adapter = new JobAdapter(this::openJob, R.layout.item_job_compact);
            list.setAdapter(adapter);
            adapter.submit(rows);
            showEmpty(empty, list, rows.isEmpty(), "No open job listings right now.");
        } else {
            boolean booths = BOOTHS.equals(section);
            title.setText(booths ? "Available Booths" : "Campus Events");
            List<Event> rows = database.getPublishedEvents();
            if (booths) {
                ArrayList<Event> available = new ArrayList<>();
                for (Event event : rows) {
                    if (event.isApplicationOpen() && event.getBoothCapacity() > 0) available.add(event);
                }
                rows = available;
            }
            EventAdapter adapter = new EventAdapter(this::openEvent, R.layout.item_event_compact,
                    booths ? EventAdapter.CardStyle.BOOTH : EventAdapter.CardStyle.EVENT);
            list.setAdapter(adapter);
            adapter.submit(rows);
            showEmpty(empty, list, rows.isEmpty(), booths
                    ? "No booth opportunities are open right now."
                    : "No published events right now.");
        }
        database.close();
    }

    private void showEmpty(TextView empty, RecyclerView list, boolean isEmpty, String message) {
        empty.setText(message);
        empty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        list.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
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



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
import com.example.tayloriancampushub.adapters.JobAdapter;
import com.example.tayloriancampushub.features.PublicListingActivity;
import com.example.tayloriancampushub.models.BoothApplication;
import com.example.tayloriancampushub.models.Job;
import java.util.ArrayList;

public class BoothOwnerDashboardActivity extends ScreenActivity {
    private BoothApplicationAdapter booths;
    private JobAdapter jobs;
    private NestedScrollView scroll;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.OWNER)) return;
        setContentView(R.layout.activity_booth_owner_dashboard);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        scroll = findViewById(R.id.scroll_activity_booth_owner_dashboard);
        RecyclerView boothList = findViewById(R.id.ownerBoothApplicationsRecycler);
        RecyclerView jobList = findViewById(R.id.ownerJobsRecycler);
        boothList.setLayoutManager(new LinearLayoutManager(this));
        jobList.setLayoutManager(new LinearLayoutManager(this));
        booths = new BoothApplicationAdapter(null);
        jobs = new JobAdapter(this::openApplicants);
        boothList.setAdapter(booths);
        jobList.setAdapter(jobs);

        findViewById(R.id.ownerCreateJob).setOnClickListener(v -> createJob());
        findViewById(R.id.ownerBrowseBooths).setOnClickListener(v -> browseBooths());
        findViewById(R.id.ownerViewBooth).setOnClickListener(v -> scrollTo(R.id.ownerBoothSection));
        findViewById(R.id.ownerOverviewBooths).setOnClickListener(v -> scrollTo(R.id.ownerBoothSection));
        findViewById(R.id.ownerOverviewJobs).setOnClickListener(v -> scrollTo(R.id.ownerJobSection));
        findViewById(R.id.ownerEditProfile).setOnClickListener(v -> open(ProfileActivity.class));
        findViewById(R.id.logoutButton).setOnClickListener(v -> logout());
        findViewById(R.id.navDiscover).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
        findViewById(R.id.navEvents).setOnClickListener(v -> openListing(PublicListingActivity.EVENTS));
        findViewById(R.id.navActivity).setOnClickListener(v -> scrollTo(R.id.ownerBoothSection));
        findViewById(R.id.navProfile).setOnClickListener(v -> open(ProfileActivity.class));
        refreshData();
    }

    @Override protected void onResume() {
        super.onResume();
        if (booths != null) refreshData();
    }

    private void refreshData() {
        int userId = SessionManager.userId(this);
        ArrayList<BoothApplication> boothRows = db.getBoothApplicationsForUser(userId);
        ArrayList<Job> jobRows = db.getJobsByOwner(userId);
        booths.submit(boothRows);
        jobs.submit(jobRows);
        findViewById(R.id.ownerBoothsEmpty).setVisibility(boothRows.isEmpty() ? View.VISIBLE : View.GONE);
        findViewById(R.id.ownerBoothApplicationsRecycler).setVisibility(boothRows.isEmpty() ? View.GONE : View.VISIBLE);
        findViewById(R.id.ownerJobsEmpty).setVisibility(jobRows.isEmpty() ? View.VISIBLE : View.GONE);
        findViewById(R.id.ownerJobsRecycler).setVisibility(jobRows.isEmpty() ? View.GONE : View.VISIBLE);
        int applicants = 0;
        for (Job job : jobRows) applicants += db.getJobApplicationsByJob(job.getJobId(), userId).size();
        ((TextView) findViewById(R.id.ownerNameText)).setText("Welcome, " + SessionManager.name(this) + " • Booth owner");
        ((TextView) findViewById(R.id.ownerOverviewText)).setText("Booth applications: " + boothRows.size()
                + "  •  Job listings: " + jobRows.size() + "  •  Job applicants: " + applicants);
        ((TextView) findViewById(R.id.subtitle_activity_booth_owner_dashboard))
                .setText("Manage your booth applications and job listings.");
    }

    private void createJob() {
        for (BoothApplication application : db.getBoothApplicationsForUser(SessionManager.userId(this))) {
            if ("Accepted".equalsIgnoreCase(application.getStatus())) {
                open(ManageJobListingActivity.class);
                return;
            }
        }
        UiMessages.showError(this, "You need an approved booth before creating a job listing. Browse booth opportunities to apply.");
    }

    private void browseBooths() { openListing(PublicListingActivity.BOOTHS); }

    private void openListing(String section) {
        Intent intent = new Intent(this, PublicListingActivity.class);
        intent.putExtra(PublicListingActivity.EXTRA_SECTION, section);
        startActivity(intent);
    }

    private void scrollTo(int viewId) {
        View target = findViewById(viewId);
        if (target == null) return;
        int[] targetPosition = new int[2], scrollPosition = new int[2];
        target.getLocationInWindow(targetPosition);
        scroll.getLocationInWindow(scrollPosition);
        scroll.smoothScrollTo(0, scroll.getScrollY() + targetPosition[1] - scrollPosition[1] - 12);
    }

    private void openApplicants(Job job) {
        Intent intent = new Intent(this, ManageJobApplicantsActivity.class);
        intent.putExtra(ManageJobApplicantsActivity.EXTRA_JOB_ID, job.getJobId());
        startActivity(intent);
    }
}

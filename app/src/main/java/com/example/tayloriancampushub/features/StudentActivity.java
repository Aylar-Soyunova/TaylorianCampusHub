package com.example.tayloriancampushub.features;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.MainActivity;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.adapters.BoothApplicationAdapter;
import com.example.tayloriancampushub.adapters.JobApplicationAdapter;

public class StudentActivity extends ScreenActivity {
    private JobApplicationAdapter jobs;
    private BoothApplicationAdapter booths;
    private RecyclerView jobList, boothList;
    private View jobsEmpty, boothsEmpty;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.STUDENT)) return;
        setContentView(R.layout.activity_student_activity);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        jobList = findViewById(R.id.studentApplicationsRecycler);
        boothList = findViewById(R.id.studentBoothApplicationsRecycler);
        jobsEmpty = findViewById(R.id.studentJobsEmpty);
        boothsEmpty = findViewById(R.id.studentBoothsEmpty);
        jobList.setLayoutManager(new LinearLayoutManager(this));
        boothList.setLayoutManager(new LinearLayoutManager(this));
        jobs = new JobApplicationAdapter();
        booths = new BoothApplicationAdapter(null);
        jobList.setAdapter(jobs);
        boothList.setAdapter(booths);
        findViewById(R.id.applicationFilters).setOnClickListener(this::showFilter);
        findViewById(R.id.logoutButton).setOnClickListener(v -> logout());
        findViewById(R.id.navDiscover).setOnClickListener(v -> open(MainActivity.class));
        findViewById(R.id.navProfile).setOnClickListener(v -> open(ProfileActivity.class));
        findViewById(R.id.navEvents).setOnClickListener(v -> open(MainActivity.class));
        findViewById(R.id.navActivity).setOnClickListener(v -> recreate());
        refreshApplications();
    }

    @Override protected void onResume() { super.onResume(); if (jobs != null) refreshApplications(); }

    private void refreshApplications() {
        java.util.ArrayList<com.example.tayloriancampushub.models.JobApplication> jobRows = db.getJobApplicationsByStudent(SessionManager.userId(this));
        java.util.ArrayList<com.example.tayloriancampushub.models.BoothApplication> boothRows = db.getBoothApplicationsForUser(SessionManager.userId(this));
        jobs.submit(jobRows);
        booths.submit(boothRows);
        jobsEmpty.setVisibility(jobRows.isEmpty() ? View.VISIBLE : View.GONE);
        jobList.setVisibility(jobRows.isEmpty() ? View.GONE : View.VISIBLE);
        boothsEmpty.setVisibility(boothRows.isEmpty() ? View.VISIBLE : View.GONE);
        boothList.setVisibility(boothRows.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void showFilter(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        for (String label : new String[]{"All applications", "Job applications", "Booth applications"}) menu.getMenu().add(label);
        menu.setOnMenuItemClickListener((MenuItem item) -> {
            String selection = item.getTitle().toString();
            boolean showJobs = !selection.equals("Booth applications");
            boolean showBooths = !selection.equals("Job applications");
            jobList.setVisibility(showJobs && jobs.getItemCount() > 0 ? View.VISIBLE : View.GONE);
            jobsEmpty.setVisibility(showJobs && jobs.getItemCount() == 0 ? View.VISIBLE : View.GONE);
            boothList.setVisibility(showBooths && booths.getItemCount() > 0 ? View.VISIBLE : View.GONE);
            boothsEmpty.setVisibility(showBooths && booths.getItemCount() == 0 ? View.VISIBLE : View.GONE);
            return true;
        });        menu.show();
    }
}


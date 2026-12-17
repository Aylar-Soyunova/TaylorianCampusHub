package com.example.tayloriancampushub.features;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.adapters.JobApplicantAdapter;
import com.example.tayloriancampushub.models.Job;
import com.example.tayloriancampushub.models.JobApplication;
import java.util.ArrayList;
import java.util.List;

public class ManageJobApplicantsActivity extends ScreenActivity {
    public static final String EXTRA_JOB_ID = "job_id";
    private int jobId;
    private JobApplicantAdapter adapter;
    private String filter = "All";
    private List<JobApplication> all = new ArrayList<>();
    private TextView empty;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.OWNER)) return;
        setContentView(R.layout.activity_manage_job_applicants);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        jobId = getIntent().getIntExtra(EXTRA_JOB_ID, -1);
        Job job = db.getJobById(jobId);
        if (job == null) { toast("Job listing not found."); finish(); return; }
        ((TextView) findViewById(R.id.subtitle_activity_manage_job_applicants))
                .setText(job.getJobTitle() + "  |  " + job.getVacanciesCount() + " vacancies");
        RecyclerView list = findViewById(R.id.jobApplicantsRecycler);
        empty = findViewById(R.id.jobApplicantsEmpty);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new JobApplicantAdapter(this::change);
        list.setAdapter(adapter);
        findViewById(R.id.applicantFilters).setOnClickListener(this::showFilters);
        load();
    }

    private void load() { all = db.getJobApplicationsByJob(jobId, SessionManager.userId(this)); filterRows(); }

    private void filterRows() {
        ArrayList<JobApplication> shown = new ArrayList<>();
        for (JobApplication application : all)
            if (filter.equals("All") || filter.equalsIgnoreCase(application.getStatus())) shown.add(application);
        adapter.submit(shown);
        empty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showFilters(View view) {
        PopupMenu menu = new PopupMenu(this, view);
        for (String option : new String[]{"All", "Pending", "Accepted", "Rejected"}) menu.getMenu().add(option);
        menu.setOnMenuItemClickListener((MenuItem item) -> { filter = item.getTitle().toString(); filterRows(); return true; });
        menu.show();
    }

    private void change(JobApplication application, String status) {
        if (db.setJobApplicationStatus(application.getApplicationId(), status, SessionManager.userId(this))) {
            toast("Application " + status.toLowerCase() + "."); load();
        } else toast("Could not update this application.");
    }
}

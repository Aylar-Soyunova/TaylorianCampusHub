package com.example.tayloriancampushub.features;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.models.Event;
import com.example.tayloriancampushub.models.Job;

public class JobDetailsActivity extends ScreenActivity {
    public static final String EXTRA_JOB_ID = "job_id";
    private Job job;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_job_details);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        job = db.getJobById(getIntent().getIntExtra(EXTRA_JOB_ID, -1));
        if (job == null) { toast("That job listing is no longer available."); finish(); return; }
        setText(R.id.title_activity_job_details, job.getJobTitle());
        setText(R.id.jobSummaryTitle, job.getJobTitle());
        setText(R.id.jobStatus, job.getStatus() + "  |  " + job.getVacanciesCount() + " vacancies");
        setText(R.id.jobDescriptionText, job.getDescription());
        setText(R.id.jobHoursText, "Hours: " + job.getWorkingHours() + "  " + job.getWorkingDays());
        setText(R.id.jobAllowanceText, String.format(java.util.Locale.ROOT, "Allowance: RM %.2f per hour", job.getHourlyRate()));
        setText(R.id.jobRequirementsText, "Requirements: " + job.getRequirements());
        setText(R.id.jobBoothText, "Booth ID: " + job.getBoothId());
        Event event = db.getEventById(job.getEventId());
        if (event != null) {
            setText(R.id.subtitle_activity_job_details, event.getTitle());
            setText(R.id.jobEventText, "Event: " + event.getTitle());
            setText(R.id.jobEventDateText, dateRange(event.getStartDate(), event.getEndDate()));
            setText(R.id.jobEventTimeText, timeRange(event.getStartTime(), event.getEndTime()));
            setText(R.id.jobEventLocationText, "Location: " + event.getLocation());
        }
        findViewById(R.id.jobApplyButton).setOnClickListener(v -> {
            if (!SessionManager.isLoggedIn(this)) {
                AuthPrompt.showForApplication(this, AuthActivity.CONTINUE_APPLY_JOB, job.getJobId()); return;
            }
            if (!SessionManager.sameRole(SessionManager.role(this), SessionManager.STUDENT)) {
                UiMessages.showError(this, "Only student accounts can apply for jobs."); return;
            }
            Intent intent = new Intent(this, ApplyJobActivity.class);
            intent.putExtra(EXTRA_JOB_ID, job.getJobId());
            startActivity(intent);
        });
    }

    private String dateRange(String start, String end) {
        if (end == null || end.trim().isEmpty() || end.trim().equals(start == null ? "" : start.trim())) return "Date: " + safe(start);
        return "Date: " + safe(start) + " to " + end.trim();
    }
    private String timeRange(String start, String end) {
        if (end == null || end.trim().isEmpty() || end.trim().equals(start == null ? "" : start.trim())) return "Time: " + safe(start);
        return "Time: " + safe(start) + " to " + end.trim();
    }
    private String safe(String value) { return value == null || value.trim().isEmpty() ? "Not specified" : value.trim(); }
    private void setText(int id, String value) { TextView view = findViewById(id); if (view != null) view.setText(value == null ? "" : value); }
}

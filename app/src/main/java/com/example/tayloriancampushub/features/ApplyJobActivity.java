package com.example.tayloriancampushub.features;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.models.Event;
import com.example.tayloriancampushub.models.Job;
import com.google.android.material.textfield.TextInputEditText;

public class ApplyJobActivity extends ScreenActivity {
    private ActivityResultLauncher<Intent> picker;
    private Uri resume;
    private Job job;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.STUDENT)) return;
        setContentView(R.layout.activity_apply_job);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        job = db.getJobById(getIntent().getIntExtra(JobDetailsActivity.EXTRA_JOB_ID, -1));
        if (job == null || !"Open".equalsIgnoreCase(job.getStatus())) { toast("This job is not accepting applications."); finish(); return; }
        setLabel(R.id.title_activity_apply_job, "Apply for " + job.getJobTitle());
        setLabel(R.id.subtitle_activity_apply_job, "Complete your application for this listing.");
        setLabel(R.id.applyJobTitle, job.getJobTitle());
        Event event = db.getEventById(job.getEventId());
        if (event != null) {
            setLabel(R.id.applyJobEvent, "Event: " + event.getTitle());
            setLabel(R.id.applyJobDate, dateRange(event.getStartDate(), event.getEndDate()));
            setLabel(R.id.applyJobTime, timeRange(event.getStartTime(), event.getEndTime()));
        }
        TextInputEditText name = findViewById(R.id.jobApplicantName);
        name.setText(SessionManager.name(this));
        picker = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                resume = result.getData().getData();
                try { getContentResolver().takePersistableUriPermission(resume, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
                catch (Exception ignored) { }
                ((TextView) findViewById(R.id.jobResumeUpload)).setText("Resume selected: " + fileName(resume));
            }
        });
        findViewById(R.id.jobResumeUpload).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("application/pdf"); intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            picker.launch(intent);
        });
        findViewById(R.id.jobSubmitApplication).setOnClickListener(v -> submit());
    }

    private void submit() {
        TextInputEditText name = findViewById(R.id.jobApplicantName), course = findViewById(R.id.jobApplicantCourse), phone = findViewById(R.id.jobApplicantPhone);
        String fullName = value(name), study = value(course), contact = value(phone);
        if (fullName.isEmpty()) { UiMessages.showError(this, "Enter your full name"); return; }
        if (study.isEmpty()) { UiMessages.showError(this, "Enter your course"); return; }
        if (contact.length() < 7) { UiMessages.showError(this, "Enter a valid contact number"); return; }
        RadioGroup student = findViewById(R.id.jobApplicantStudent);
        if (student.getCheckedRadioButtonId() == -1) { UiMessages.showError(this, "Choose whether you are a Taylor's University student."); return; }
        if (resume == null) { UiMessages.showError(this, "Choose your resume PDF before submitting."); return; }
        boolean isStudent = student.getCheckedRadioButtonId() == R.id.jobApplicantYes;
        long id = db.applyForJob(job.getJobId(), SessionManager.userId(this), fullName, study, contact, isStudent, resume.toString());
        if (id < 0) { UiMessages.showError(this, "You have already applied, or this listing is unavailable."); return; }
        toast("Application submitted."); finish();
    }

    private String dateRange(String start, String end) {
        if (end == null || end.trim().isEmpty() || end.trim().equals(start == null ? "" : start.trim())) return "Date: " + safe(start);
        return "Date: " + safe(start) + " to " + end.trim();
    }
    private String timeRange(String start, String end) {
        if (end == null || end.trim().isEmpty() || end.trim().equals(start == null ? "" : start.trim())) return "Time: " + safe(start);
        return "Time: " + safe(start) + " to " + end.trim();
    }
    private String safe(String s) { return s == null || s.trim().isEmpty() ? "Not specified" : s.trim(); }
    private void setLabel(int id, String text) { TextView view = findViewById(id); if (view != null) view.setText(text); }
    private String value(TextInputEditText field) { return field.getText() == null ? "" : field.getText().toString().trim(); }
    private String fileName(Uri uri) { String name = uri.getLastPathSegment(); return name == null ? "PDF attached" : name; }
}

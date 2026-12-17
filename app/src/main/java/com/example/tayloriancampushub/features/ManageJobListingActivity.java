package com.example.tayloriancampushub.features;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.models.BoothApplication;
import com.example.tayloriancampushub.models.Job;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;

public class ManageJobListingActivity extends ScreenActivity {
    public static final String EXTRA_JOB_ID = "job_id";
    private int editId = -1;
    private int selectedBoothId = -1;
    private Job current;
    private MaterialAutoCompleteTextView boothDropdown;
    private final ArrayList<BoothApplication> approvedBooths = new ArrayList<>();
    private final ArrayList<String> boothLabels = new ArrayList<>();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.OWNER)) return;
        setContentView(R.layout.activity_manage_job_listing);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        editId = getIntent().getIntExtra(EXTRA_JOB_ID, -1);
        boothDropdown = findViewById(R.id.listingBooth);
        loadApprovedBooths();
        if (editId > 0) {
            current = db.getJobById(editId);
            if (current == null) { toast("Job listing not found."); finish(); return; }
            put(R.id.listingTitle, current.getJobTitle());
            put(R.id.listingDescription, current.getDescription());
            put(R.id.listingVacancies, String.valueOf(current.getVacanciesCount()));
            put(R.id.listingAllowance, String.valueOf(current.getHourlyRate()));
            put(R.id.listingHours, current.getWorkingHours());
            put(R.id.listingDays, current.getWorkingDays());
            put(R.id.listingRequirements, current.getRequirements());
            selectBooth(current.getBoothId());
            TextView statusControl = findViewById(R.id.listingStatusControl);
            statusControl.setVisibility(View.VISIBLE);
            statusControl.setText("Listing status: " + current.getStatus() + "   •   Close listing");
            ((TextView) findViewById(R.id.title_activity_manage_job_listing)).setText("Edit job listing");
        }
        if (current == null) findViewById(R.id.listingStatusControl).setVisibility(View.GONE);
        findViewById(R.id.listingCancel).setOnClickListener(v -> finish());
        findViewById(R.id.listingPost).setOnClickListener(v -> save());
        findViewById(R.id.listingStatusControl).setOnClickListener(v -> {
            if (current != null && db.closeJob(current.getJobId(), SessionManager.userId(this))) {
                toast("Job listing closed."); finish();
            }
        });
    }

    private void loadApprovedBooths() {
        for (BoothApplication booth : db.getBoothApplicationsForUser(SessionManager.userId(this))) {
            if (!"Accepted".equalsIgnoreCase(booth.getStatus())) continue;
            approvedBooths.add(booth);
            String label = booth.getBrandName() + " — " + booth.getEventTitle() + " (Booth #" + booth.getBoothId() + ")";
            boothLabels.add(label);
        }
        boothDropdown.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, boothLabels));
        boothDropdown.setOnClickListener(v -> boothDropdown.showDropDown());
        boothDropdown.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < approvedBooths.size()) selectedBoothId = approvedBooths.get(position).getBoothId();
        });
    }

    private void selectBooth(int boothId) {
        for (int i = 0; i < approvedBooths.size(); i++) {
            if (approvedBooths.get(i).getBoothId() == boothId) {
                selectedBoothId = boothId;
                boothDropdown.setText(boothLabels.get(i), false);
                return;
            }
        }
    }

    private void save() {
        TextInputEditText title = f(R.id.listingTitle), description = f(R.id.listingDescription);
        TextInputEditText vac = f(R.id.listingVacancies), rate = f(R.id.listingAllowance);
        TextInputEditText hours = f(R.id.listingHours), days = f(R.id.listingDays), requirements = f(R.id.listingRequirements);
        if (val(title).isEmpty()) { UiMessages.showError(this, "Enter a job title"); return; }
        if (selectedBoothId < 0) {
            UiMessages.showError(this, approvedBooths.isEmpty()
                    ? "You need an approved booth before you can post a job listing."
                    : "Select one of your approved booths.");
            return;
        }
        int eventId = db.getApprovedBoothEventId(selectedBoothId, SessionManager.userId(this));
        if (eventId < 0) { UiMessages.showError(this, "The selected booth is no longer approved."); return; }
        int vacancies;
        double hourly;
        try { vacancies = Integer.parseInt(val(vac)); if (vacancies < 1) throw new Exception(); }
        catch (Exception e) { UiMessages.showError(this, "Enter at least one vacancy"); return; }
        try { hourly = Double.parseDouble(val(rate)); if (hourly < 0) throw new Exception(); }
        catch (Exception e) { UiMessages.showError(this, "Enter a valid hourly allowance"); return; }
        String status = current == null ? "Open" : current.getStatus();
        Job job = new Job(editId, selectedBoothId, eventId, val(title), vacancies, hourly, status,
                val(description), val(hours), val(days), val(requirements));
        boolean saved = editId > 0
                ? db.updateJobForOwner(editId, job, SessionManager.userId(this))
                : db.insertJobForOwner(job, SessionManager.userId(this)) > 0;
        if (saved) { toast("Job listing saved."); finish(); }
        else toast("Could not save this listing.");
    }

    private TextInputEditText f(int id) { return findViewById(id); }
    private String val(TextInputEditText input) { return input.getText() == null ? "" : input.getText().toString().trim(); }
    private void put(int id, String value) { TextInputEditText input = f(id); if (input != null) input.setText(value == null ? "" : value); }
}
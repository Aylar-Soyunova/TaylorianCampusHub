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
import com.google.android.material.textfield.TextInputEditText;

public class BoothApplicationActivity extends ScreenActivity {
    public static final String EXTRA_EVENT_ID = "event_id";
    private ActivityResultLauncher<Intent> picker;
    private Uri file;
    private Event event;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.STUDENT, SessionManager.OWNER)) return;
        setContentView(R.layout.activity_booth_application);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        event = db.getEventById(getIntent().getIntExtra(EXTRA_EVENT_ID, -1));
        if (event == null || !event.isApplicationOpen()) { toast("Booth applications are closed for this event."); finish(); return; }
        setLabel(R.id.boothEventTitle, event.getTitle());
        setLabel(R.id.boothEventDate, dateRange(event.getStartDate(), event.getEndDate()));
        setLabel(R.id.boothEventTime, timeRange(event.getStartTime(), event.getEndTime()));
        setLabel(R.id.boothEventLocation, "Location: " + event.getLocation());
        setLabel(R.id.subtitle_activity_booth_application, "Apply to " + event.getTitle());
        picker = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                file = result.getData().getData();
                try { getContentResolver().takePersistableUriPermission(file, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
                catch (Exception ignored) { }
                ((TextView) findViewById(R.id.boothFilesUpload)).setText("File selected: " + file.getLastPathSegment());
            }
        });
        findViewById(R.id.boothFilesUpload).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("*/*"); intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            picker.launch(intent);
        });
        findViewById(R.id.boothSubmitApplication).setOnClickListener(v -> submit());
    }

    private void submit() {
        RadioGroup type = findViewById(R.id.boothApplicantType);
        TextInputEditText brand = findViewById(R.id.boothBrandName), category = findViewById(R.id.boothCategory);
        TextInputEditText size = findViewById(R.id.boothSize), description = findViewById(R.id.boothDescription);
        if (type.getCheckedRadioButtonId() == -1) { UiMessages.showError(this, "Select an application type."); return; }
        String brandName = value(brand), boothCategory = value(category), boothSize = value(size), boothDescription = value(description);
        if (brandName.isEmpty()) { UiMessages.showError(this, "Enter your booth or brand name"); return; }
        if (boothCategory.isEmpty()) { UiMessages.showError(this, "Enter a category"); return; }
        if (boothSize.isEmpty()) { UiMessages.showError(this, "Choose a booth size"); return; }
        if (boothDescription.isEmpty()) { UiMessages.showError(this, "Describe your booth"); return; }
        String applicantType = type.getCheckedRadioButtonId() == R.id.boothTypeOwner ? SessionManager.OWNER : SessionManager.STUDENT;
        if (!SessionManager.sameRole(applicantType, SessionManager.role(this))) { UiMessages.showError(this, "Select the account type you registered with."); return; }
        long id = db.applyForBooth(event.getEventId(), SessionManager.userId(this), applicantType,
                brandName, boothCategory, boothSize, boothDescription, file == null ? null : file.toString());
        if (id < 0) { UiMessages.showError(this, "Could not submit this booth application. Check that the event is still accepting applications and has space available."); return; }
        toast("Booth application submitted."); finish();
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
    private void setLabel(int id, String value) { TextView view = findViewById(id); if (view != null) view.setText(value); }
    private String value(TextInputEditText input) { return input.getText() == null ? "" : input.getText().toString().trim(); }
}

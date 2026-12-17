package com.example.tayloriancampushub.features;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.database.DatabaseHelper;
import com.example.tayloriancampushub.models.Event;
import com.google.android.material.textfield.TextInputEditText;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateEventActivity extends ScreenActivity {
    public static final String EXTRA_EVENT_ID = "event_id";
    private int editId = -1;
    private Event editing;
    private String bannerUri;
    private ActivityResultLauncher<Intent> picker;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.ORGANIZER, SessionManager.ADMIN)) return;
        setContentView(R.layout.activity_create_event);
        db = new DatabaseHelper(this);
        picker = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                Uri uri = result.getData().getData();
                bannerUri = uri.toString();
                try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
                catch (Exception ignored) { }
                ((TextView) findViewById(R.id.createEventBannerUpload)).setText("Banner selected");
                updateReviewSummary();
            }
        });
        findViewById(R.id.createEventBannerUpload).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            picker.launch(intent);
        });
        editId = getIntent().getIntExtra(EXTRA_EVENT_ID, -1);
        if (editId > 0) {
            editing = db.getEventById(editId);
            if (editing == null) { toast("Event not found."); finish(); return; }
            if (SessionManager.sameRole(SessionManager.role(this), SessionManager.ORGANIZER)
                    && editing.getOrganizerId() != SessionManager.userId(this)) {
                toast("You can only edit your own events."); finish(); return;
            }
            populate(editing);
            ((TextView) findViewById(R.id.title_activity_create_event)).setText("Edit event");
        }
        int[] ids = {R.id.createEventTitle, R.id.createEventDescription, R.id.createEventCategory,
                R.id.createEventStartDate, R.id.createEventEndDate, R.id.createEventStartTime,
                R.id.createEventEndTime, R.id.createEventLocation, R.id.createEventBoothCapacity,
                R.id.createEventBoothSizes, R.id.createEventRentalSettings, R.id.createEventApplicationSettings};
        TextWatcher watcher = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { updateReviewSummary(); }
            public void afterTextChanged(Editable s) { }
        };
        for (int id : ids) field(id).addTextChangedListener(watcher);
        findViewById(R.id.createEventDraft).setOnClickListener(v -> save("Draft"));
        findViewById(R.id.createEventPublish).setOnClickListener(v -> save("Published"));
        updateReviewSummary();
    }

    private void updateReviewSummary() {
        TextView summary = findViewById(R.id.createEventReviewSummary);
        if (summary == null) return;
        String title = val(R.id.createEventTitle);
        StringBuilder text = new StringBuilder();
        text.append(title.isEmpty() ? "Untitled event" : title).append("\n");
        append(text, "Description", val(R.id.createEventDescription));
        append(text, "Category", val(R.id.createEventCategory));
        String start = val(R.id.createEventStartDate), end = val(R.id.createEventEndDate);
        String times = val(R.id.createEventStartTime), endTime = val(R.id.createEventEndTime);
        if (!start.isEmpty() || !end.isEmpty()) text.append("Dates: ").append(start.isEmpty() ? "—" : start)
                .append(" to ").append(end.isEmpty() ? "—" : end).append("\n");
        if (!times.isEmpty() || !endTime.isEmpty()) text.append("Time: ").append(times.isEmpty() ? "—" : times)
                .append(" to ").append(endTime.isEmpty() ? "—" : endTime).append("\n");
        append(text, "Location", val(R.id.createEventLocation));
        append(text, "Booth capacity", val(R.id.createEventBoothCapacity));
        append(text, "Booth rental price (RM)", val(R.id.createEventBoothRentalPrice));
        append(text, "Booth sizes", val(R.id.createEventBoothSizes));
        append(text, "Rental settings", val(R.id.createEventRentalSettings));
        append(text, "Applications", val(R.id.createEventApplicationSettings));
        if (bannerUri != null) text.append("Banner: selected\n");
        summary.setText(text.toString().trim());
    }

    private void append(StringBuilder target, String label, String value) {
        if (!value.isEmpty()) target.append(label).append(": ").append(value).append("\n");
    }

    private void save(String status) {
        if (!validate()) return;
        Event event = readEvent(status);
        boolean organizer = SessionManager.sameRole(SessionManager.role(this), SessionManager.ORGANIZER);
        boolean ok = editId > 0
                ? (organizer ? db.updateEventForOrganizer(editId, event, SessionManager.userId(this)) : db.updateEvent(editId, event))
                : db.insertEvent(event) > 0;
        if (ok) { toast(status.equals("Draft") ? "Event draft saved." : "Event published."); finish(); }
        else toast("Could not save this event.");
    }

    private boolean validate() {
        if (!required(R.id.createEventTitle, "Enter an event title")) return false;
        if (!required(R.id.createEventDescription, "Enter an event description")) return false;
        if (!required(R.id.createEventCategory, "Enter an event category")) return false;
        if (!required(R.id.createEventLocation, "Enter an event location")) return false;
        String start = val(R.id.createEventStartDate), end = val(R.id.createEventEndDate);
        if (start.isEmpty() || end.isEmpty() || !validDates(start, end)) {
            UiMessages.showError(this, "Enter valid start and end dates in YYYY-MM-DD order."); return false;
        }
        if (!required(R.id.createEventStartTime, "Enter an event start time")) return false;
        if (!required(R.id.createEventEndTime, "Enter an event end time")) return false;
        try {
            if (Integer.parseInt(val(R.id.createEventBoothCapacity)) < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            UiMessages.showError(this, "Enter a booth capacity greater than zero."); return false;
        }
        String rentalPrice = val(R.id.createEventBoothRentalPrice);
        if (rentalPrice.isEmpty() && editing == null) { UiMessages.showError(this, "Enter the booth rental price (use 0 for free). "); return false; }
        if (!rentalPrice.isEmpty()) {
            try { if (Double.parseDouble(rentalPrice) < 0) throw new NumberFormatException(); }
            catch (NumberFormatException e) { UiMessages.showError(this, "Enter a valid booth rental price or 0 for free."); return false; }
        }
        return true;
    }

    private boolean required(int id, String message) {
        if (val(id).isEmpty()) { UiMessages.showError(this, message); return false; }
        return true;
    }

    private Event readEvent(String status) {
        int capacity;
        try { capacity = Integer.parseInt(val(R.id.createEventBoothCapacity)); } catch (Exception e) { capacity = 0; }
        int organizer = editing == null ? SessionManager.userId(this) : editing.getOrganizerId();
        boolean open = editing == null || editing.isApplicationOpen();
        return new Event(editId, val(R.id.createEventTitle), val(R.id.createEventDescription),
                val(R.id.createEventCategory), val(R.id.createEventLocation), capacity, organizer,
                val(R.id.createEventStartDate), val(R.id.createEventEndDate), val(R.id.createEventStartTime),
                val(R.id.createEventEndTime), status, open, bannerUri,
                val(R.id.createEventBoothRentalPrice).isEmpty() ? Double.NaN : Double.parseDouble(val(R.id.createEventBoothRentalPrice)));
    }

    private void populate(Event event) {
        put(R.id.createEventTitle, event.getTitle()); put(R.id.createEventDescription, event.getDescription());
        put(R.id.createEventCategory, event.getCategory()); put(R.id.createEventStartDate, event.getStartDate());
        put(R.id.createEventEndDate, event.getEndDate()); put(R.id.createEventStartTime, event.getStartTime());
        put(R.id.createEventEndTime, event.getEndTime()); put(R.id.createEventLocation, event.getLocation());
        put(R.id.createEventBoothCapacity, String.valueOf(event.getBoothCapacity()));
        if (event.hasBoothRentalPrice()) put(R.id.createEventBoothRentalPrice, String.valueOf(event.getBoothRentalPrice()));
        bannerUri = event.getBannerUri();
        if (bannerUri != null && !bannerUri.isEmpty()) ((TextView) findViewById(R.id.createEventBannerUpload)).setText("Banner selected");
    }

    private boolean validDates(String start, String end) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            format.setLenient(false);
            Date first = format.parse(start), last = format.parse(end);
            return first != null && last != null && !last.before(first);
        } catch (ParseException e) { return false; }
    }

    private TextInputEditText field(int id) { return findViewById(id); }
    private String val(int id) { TextInputEditText input = field(id); return input.getText() == null ? "" : input.getText().toString().trim(); }
    private void put(int id, String value) { TextInputEditText input = field(id); if (input != null) input.setText(value == null ? "" : value); }
}



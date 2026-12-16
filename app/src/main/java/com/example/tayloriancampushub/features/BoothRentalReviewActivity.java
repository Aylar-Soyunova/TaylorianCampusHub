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
import com.example.tayloriancampushub.adapters.BoothApplicationAdapter;
import com.example.tayloriancampushub.models.BoothApplication;
import com.google.android.material.button.MaterialButton;

public class BoothRentalReviewActivity extends ScreenActivity {
    private BoothApplicationAdapter adapter;
    private MaterialButton filterButton;
    private String statusFilter = "Pending";
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.ORGANIZER, SessionManager.ADMIN)) return;
        setContentView(R.layout.activity_booth_rental_review);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        RecyclerView list = findViewById(R.id.boothApplicationsRecycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BoothApplicationAdapter(this::review);
        list.setAdapter(adapter);
        filterButton = findViewById(R.id.boothReviewFilter);
        filterButton.setOnClickListener(this::chooseFilter);
        load();
    }
    private java.util.ArrayList<BoothApplication> allRows() {
        return SessionManager.sameRole(SessionManager.role(this), SessionManager.ADMIN)
                ? db.getAllBoothApplications() : db.getBoothApplicationsForOrganizer(SessionManager.userId(this));
    }
    private void load() {
        java.util.ArrayList<BoothApplication> all = allRows();
        java.util.ArrayList<BoothApplication> visible = new java.util.ArrayList<>();
        int pending = 0, accepted = 0, rejected = 0;
        String wanted = "Approved".equals(statusFilter) ? "Accepted" : statusFilter;
        for (BoothApplication application : all) {
            String status = application.getStatus() == null ? "" : application.getStatus();
            if ("Pending".equalsIgnoreCase(status)) pending++;
            else if ("Accepted".equalsIgnoreCase(status)) accepted++;
            else if ("Rejected".equalsIgnoreCase(status)) rejected++;
            if (wanted.isEmpty() || wanted.equalsIgnoreCase(status)) visible.add(application);
        }
        adapter.submit(visible);
        findViewById(R.id.boothReviewEmpty).setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.boothReviewSummary)).setText("Pending: " + pending + "  •  Approved: " + accepted + "  •  Rejected: " + rejected);
    }
    private void chooseFilter(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        String[] labels = {"Pending", "All applications", "Approved", "Rejected"};
        for (String label : labels) menu.getMenu().add(label);
        menu.setOnMenuItemClickListener((MenuItem item) -> {
            String selected = item.getTitle().toString();
            statusFilter = "All applications".equals(selected) ? "" : selected;
            filterButton.setText(selected); load(); return true;
        });
        menu.show();
    }
    private void review(BoothApplication application, boolean approve) {
        if (!"Pending".equalsIgnoreCase(application.getStatus())) { toast("This application has already been reviewed."); return; }
        String next = approve ? "Accepted" : "Rejected";
        boolean updated = SessionManager.sameRole(SessionManager.role(this), SessionManager.ADMIN)
                ? db.setBoothStatus(application.getBoothId(), next)
                : db.setBoothStatus(application.getBoothId(), next, SessionManager.userId(this));
        if (updated) { toast(approve ? "Booth approved." : "Booth rejected."); load(); }
        else toast("Could not update the application.");
    }
}


package com.example.tayloriancampushub.features;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.adapters.OrganizerAccountAdapter;
import com.example.tayloriancampushub.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class OrganizerAccountsActivity extends ScreenActivity {
    private OrganizerAccountAdapter adapter;
    private TextInputEditText search;
    private MaterialButton filterButton;
    private View empty;
    private String status = "";
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.ADMIN)) return;
        setContentView(R.layout.activity_organizer_accounts);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        search = findViewById(R.id.orgListSearch);
        filterButton = findViewById(R.id.orgListFilters);
        empty = findViewById(R.id.orgListEmpty);
        RecyclerView list = findViewById(R.id.organizerAccountsRecycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrganizerAccountAdapter(this::openDetails);
        list.setAdapter(adapter);
        findViewById(R.id.orgListCreate).setOnClickListener(v -> open(CreateOrganizerAccountActivity.class));
        filterButton.setOnClickListener(this::chooseFilter);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { load(); }
            public void afterTextChanged(Editable e) { }
        });
        load();
    }
    @Override protected void onResume() { super.onResume(); if (adapter != null) load(); }
    private void load() {
        java.util.ArrayList<User> rows = db.getAllUsers(SessionManager.ORGANIZER, status, search.getText() == null ? "" : search.getText().toString());
        adapter.submit(rows);
        empty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
    private void chooseFilter(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        String[] labels = {"All statuses", "Active", "Inactive"};
        for (String label : labels) menu.getMenu().add(label);
        menu.setOnMenuItemClickListener((MenuItem item) -> {
            String selected = item.getTitle().toString();
            status = "All statuses".equals(selected) ? "" : selected;
            filterButton.setText(selected); load(); return true;
        });
        menu.show();
    }
    private void openDetails(User user) {
        Intent intent = new Intent(this, OrganizerAccountDetailsActivity.class);
        intent.putExtra("user_id", user.getUserId());
        startActivity(intent);
    }
}


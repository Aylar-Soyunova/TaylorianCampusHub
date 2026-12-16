package com.example.tayloriancampushub.features;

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
import com.example.tayloriancampushub.adapters.UserAdapter;
import com.example.tayloriancampushub.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ManageUserAccountsActivity extends ScreenActivity {
    private UserAdapter adapter;
    private TextInputEditText search;
    private MaterialButton roleButton, statusButton;
    private View empty;
    private String role = "", status = "";
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.ADMIN)) return;
        setContentView(R.layout.activity_manage_user_accounts);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        search = findViewById(R.id.userAccountSearch);
        roleButton = findViewById(R.id.userAccountCategories);
        statusButton = findViewById(R.id.userAccountFilters);
        empty = findViewById(R.id.userAccountsEmpty);
        RecyclerView list = findViewById(R.id.userAccountsRecycler);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter(this::change);
        list.setAdapter(adapter);
        roleButton.setOnClickListener(this::chooseRole);
        statusButton.setOnClickListener(this::chooseStatus);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { load(); }
            public void afterTextChanged(Editable e) { }
        });
        load();
    }
    private void load() {
        java.util.ArrayList<User> rows = db.getAllUsers(role, status, search.getText() == null ? "" : search.getText().toString());
        adapter.submit(rows);
        empty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }
    private void chooseRole(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        String[] labels = {"All account types", "Students", "Booth owners", "Organisers"};
        String[] roles = {"", SessionManager.STUDENT, SessionManager.OWNER, SessionManager.ORGANIZER};
        for (String label : labels) menu.getMenu().add(label);
        menu.setOnMenuItemClickListener((MenuItem item) -> {
            for (int i = 0; i < labels.length; i++) if (labels[i].contentEquals(item.getTitle())) {
                role = roles[i]; roleButton.setText(labels[i]); load(); return true;
            }
            return false;
        });
        menu.show();
    }
    private void chooseStatus(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        String[] labels = {"All statuses", "Active", "Inactive", "Frozen", "Blocked"};
        for (String label : labels) menu.getMenu().add(label);
        menu.setOnMenuItemClickListener((MenuItem item) -> {
            String selected = item.getTitle().toString();
            status = "All statuses".equals(selected) ? "" : selected;
            statusButton.setText(selected); load(); return true;
        });
        menu.show();
    }
    private void change(User user, String requested) {
        if (user.getUserId() == SessionManager.userId(this)) { toast("You cannot change your own admin account."); return; }
        if (db.updateUserStatus(user.getUserId(), requested)) { toast("Account updated to " + requested.toLowerCase() + "."); load(); }
        else toast("Could not update account status.");
    }
}


package com.example.tayloriancampushub.features;

import android.os.Bundle;
import android.util.Patterns;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.models.User;

public class ProfileActivity extends ScreenActivity {
    private User user;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.STUDENT, SessionManager.OWNER, SessionManager.ORGANIZER, SessionManager.ADMIN)) return;
        setContentView(R.layout.activity_profile);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        loadUser();
        findViewById(R.id.profileEditButton).setOnClickListener(v -> editProfile());
        findViewById(R.id.profileLogoutButton).setOnClickListener(v -> logout());
    }
    private void loadUser() {
        user = db.getUserById(SessionManager.userId(this));
        if (user == null) { logout(); return; }
        SessionManager.save(this,user);
        ((TextView)findViewById(R.id.profileName)).setText(user.getFullName());
        ((TextView)findViewById(R.id.profileEmail)).setText(user.getEmail());
        ((TextView)findViewById(R.id.profileRole)).setText(user.getRole());
    }
    private void editProfile() {
        int pad = (int)(20 * getResources().getDisplayMetrics().density);
        LinearLayout fields = new LinearLayout(this); fields.setOrientation(LinearLayout.VERTICAL); fields.setPadding(pad,pad,pad,0);
        EditText name = new EditText(this); name.setSingleLine(true); name.setHint("Full name"); name.setText(user.getFullName()); fields.addView(name,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        EditText email = new EditText(this); email.setSingleLine(true); email.setInputType(33); email.setHint("Email address"); email.setText(user.getEmail()); fields.addView(email,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this).setTitle("Edit profile").setView(fields).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
            String newName=name.getText().toString().trim(),newEmail=email.getText().toString().trim();
            if(newName.isEmpty()||!Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()){toast("Enter a name and valid email address.");return;}
            if(!db.updateUserProfile(user.getUserId(),newName,newEmail)){toast("That email is already in use. No changes were saved.");return;}
            loadUser();toast("Profile updated.");
        }).show();
    }
}



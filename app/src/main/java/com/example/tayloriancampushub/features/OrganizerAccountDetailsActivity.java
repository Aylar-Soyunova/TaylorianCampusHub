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

public class OrganizerAccountDetailsActivity extends ScreenActivity {
    private User organizer;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!allow(SessionManager.ADMIN)) return;
        setContentView(R.layout.activity_organizer_account_details);
        db = new com.example.tayloriancampushub.database.DatabaseHelper(this);
        int id = getIntent().getIntExtra("user_id", -1);
        organizer = db.getUserById(id);
        if (organizer == null || !SessionManager.sameRole(organizer.getRole(), SessionManager.ORGANIZER)) {
            toast("Organiser account not found."); finish(); return;
        }
        showOrganizer();
        findViewById(R.id.orgDetailEdit).setOnClickListener(v -> editOrganizer());
        findViewById(R.id.orgDetailDeactivate).setOnClickListener(v -> toggleStatus());
    }
    private void showOrganizer() {
        setText(R.id.title_activity_organizer_account_details, organizer.getFullName());
        setText(R.id.subtitle_activity_organizer_account_details, organizer.getEmail());
        setText(R.id.orgDetailStatus, organizer.getAccountStatus());
        TextView button = findViewById(R.id.orgDetailDeactivate);
        button.setText("Active".equalsIgnoreCase(organizer.getAccountStatus()) ? "Deactivate account" : "Reactivate account");
    }
    private void editOrganizer() {
        int pad=(int)(20*getResources().getDisplayMetrics().density);
        LinearLayout fields=new LinearLayout(this);fields.setOrientation(LinearLayout.VERTICAL);fields.setPadding(pad,pad,pad,0);
        EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Club name");name.setText(organizer.getFullName());fields.addView(name,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        EditText email=new EditText(this);email.setSingleLine(true);email.setInputType(33);email.setHint("Organiser email");email.setText(organizer.getEmail());fields.addView(email,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this).setTitle("Edit organiser account").setView(fields).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{
            String fullName=name.getText().toString().trim(),address=email.getText().toString().trim();
            if(fullName.isEmpty()||!Patterns.EMAIL_ADDRESS.matcher(address).matches()){toast("Enter a club name and valid email.");return;}
            if(!db.updateUserProfile(organizer.getUserId(),fullName,address)){toast("That email is already in use.");return;}
            organizer=db.getUserById(organizer.getUserId());showOrganizer();toast("Organiser account updated.");
        }).show();
    }
    private void toggleStatus() {
        String next="Active".equalsIgnoreCase(organizer.getAccountStatus())?"Inactive":"Active";
        if(db.updateUserStatus(organizer.getUserId(),next)){organizer=db.getUserById(organizer.getUserId());showOrganizer();toast("Account set to "+next.toLowerCase()+".");}
        else toast("Could not update account status.");
    }
    private void setText(int id,String value){TextView view=findViewById(id);if(view!=null)view.setText(value==null?"":value);}
}



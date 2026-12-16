package com.example.tayloriancampushub;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

import com.example.tayloriancampushub.models.User;
import com.example.tayloriancampushub.features.AuthActivity;
import com.example.tayloriancampushub.features.UiMessages;
import com.example.tayloriancampushub.database.DatabaseHelper;

import java.util.Locale;

public final class SessionManager {
    public static final String STUDENT="Student", OWNER="Booth Owner", ORGANIZER="Organizer", ADMIN="Admin";
    private static final String PREFS="campus_session";
    private SessionManager() { }
    private static SharedPreferences prefs(Activity a) { return a.getSharedPreferences(PREFS,Activity.MODE_PRIVATE); }
    public static void save(Activity a,User u) { prefs(a).edit().putInt("user_id",u.getUserId()).putString("name",u.getFullName()).putString("email",u.getEmail()).putString("role",u.getRole()).apply(); }
    public static int userId(Activity a) { return prefs(a).getInt("user_id",-1); }
    public static String name(Activity a) { return prefs(a).getString("name",""); }
    public static String role(Activity a) { return prefs(a).getString("role",""); }
    public static String email(Activity a) { return prefs(a).getString("email",""); }
    public static boolean isLoggedIn(Activity a) { return userId(a)>0 && !role(a).isEmpty(); }
    public static void clear(Activity a) { prefs(a).edit().clear().apply(); }
    public static boolean requireRole(Activity a,String... allowed) {
        String role=role(a);int id=userId(a);boolean active=false;
        if(id>0){DatabaseHelper db=new DatabaseHelper(a);try{User current=db.getUserById(id);active=current!=null&&"Active".equalsIgnoreCase(current.getAccountStatus())&&sameRole(current.getRole(),role);}finally{db.close();}}
        if(active)for(String r:allowed)if(sameRole(r,role))return true;
        clear(a);
        UiMessages.showError(a,isLoggedIn(a)?"This account cannot access that screen.":"Please log in to continue.");
        Intent i=new Intent(a,AuthActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_NEW_TASK);a.startActivity(i);a.finish();return false;
    }
    public static boolean sameRole(String a,String b) { return a!=null&&b!=null&&a.trim().toLowerCase(Locale.ROOT).equals(b.trim().toLowerCase(Locale.ROOT)); }
}




package com.example.tayloriancampushub.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;

import com.example.tayloriancampushub.models.Event;
import com.example.tayloriancampushub.models.Job;
import com.example.tayloriancampushub.models.User;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "TaylorianCampusHub.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Users Table
        db.execSQL("CREATE TABLE IF NOT EXISTS Users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT, email TEXT, password_hash TEXT, role TEXT, account_status TEXT)");

        // 2. Events Table
        db.execSQL("CREATE TABLE IF NOT EXISTS Events (" +
                "event_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, description TEXT, category TEXT, start_date TEXT, end_date TEXT, location TEXT, booth_capacity INTEGER, organizer_id INTEGER)");

        // 3. Booth Table
        db.execSQL("CREATE TABLE IF NOT EXISTS Booth (" +
                "booth_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "event_id INTEGER, applicant_id INTEGER, brand_name TEXT, category TEXT, booth_size TEXT, status TEXT)");

        // 4. Jobs Table
        db.execSQL("CREATE TABLE IF NOT EXISTS Jobs (" +
                "job_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "booth_id INTEGER, event_id INTEGER, job_title TEXT, vacancies_count INTEGER, hourly_rate REAL, status TEXT)");

        // 5. JobApplications Table
        db.execSQL("CREATE TABLE IF NOT EXISTS JobApplications (" +
                "application_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "job_id INTEGER, student_id INTEGER, student_name TEXT, contact_number TEXT, application_status TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Users");
        db.execSQL("DROP TABLE IF EXISTS Events");
        db.execSQL("DROP TABLE IF EXISTS Booth");
        db.execSQL("DROP TABLE IF EXISTS Jobs");
        db.execSQL("DROP TABLE IF EXISTS JobApplications");
        onCreate(db);
    }

    // --- CRUD: USERS ---
    public long insertUser(String name, String email, String password, String role) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("full_name", name);
        values.put("email", email);
        values.put("password_hash", password);
        values.put("role", role);
        values.put("account_status", "Active");
        return db.insert("Users", null, values);
    }

    // --- CRUD: EVENTS ---
    public long insertEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", event.getTitle());
        values.put("description", event.getDescription());
        values.put("category", event.getCategory());
        values.put("location", event.getLocation());
        values.put("booth_capacity", event.getBoothCapacity());
        values.put("organizer_id", event.getOrganizerId());
        return db.insert("Events", null, values);
    }

    public ArrayList<Event> getAllEvents() {
        ArrayList<Event> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Events", null);

        while (c.moveToNext()) {
            list.add(new Event(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(6),
                    c.getInt(7),
                    c.getInt(8)
            ));
        }
        c.close();
        return list;
    }

    // --- CRUD: JOBS ---
    public long insertJob(Job job) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("booth_id", job.getBoothId());
        values.put("event_id", job.getEventId());
        values.put("job_title", job.getJobTitle());
        values.put("vacancies_count", job.getVacanciesCount());
        values.put("hourly_rate", job.getHourlyRate());
        values.put("status", job.getStatus());
        return db.insert("Jobs", null, values);
    }

    public ArrayList<Job> getJobsByEvent(int eventId) {
        ArrayList<Job> jobs = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Jobs WHERE event_id = ?", new String[]{String.valueOf(eventId)});

        while (c.moveToNext()) {
            jobs.add(new Job(c.getInt(0), c.getInt(1), c.getInt(2), c.getString(3), c.getInt(4), c.getDouble(5), c.getString(6)));
        }
        c.close();
        return jobs;
    }

    // --- CRUD: JOB APPLICATIONS ---
    public long applyForJob(int jobId, int studentId, String studentName, String contact) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("job_id", jobId);
        values.put("student_id", studentId);
        values.put("student_name", studentName);
        values.put("contact_number", contact);
        values.put("application_status", "Pending");
        return db.insert("JobApplications", null, values);
    }
}
package com.example.tayloriancampushub.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.tayloriancampushub.models.BoothApplication;
import com.example.tayloriancampushub.models.Event;
import com.example.tayloriancampushub.models.Job;
import com.example.tayloriancampushub.models.JobApplication;
import com.example.tayloriancampushub.models.User;

import java.util.ArrayList;
import java.util.List;

/** Existing five-table database with additive, record-preserving schema upgrades. */
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "TaylorianCampusHub.db";
    private static final int DATABASE_VERSION = 6;

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS Users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, email TEXT NOT NULL COLLATE NOCASE, " +
                "password_hash TEXT NOT NULL, role TEXT NOT NULL, account_status TEXT NOT NULL DEFAULT 'Active')");
        db.execSQL("CREATE TABLE IF NOT EXISTS Events (" +
                "event_id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, description TEXT, category TEXT, " +
                "start_date TEXT, end_date TEXT, location TEXT, booth_capacity INTEGER, organizer_id INTEGER, " +
                "start_time TEXT, end_time TEXT, banner_uri TEXT, status TEXT NOT NULL DEFAULT 'Published', " +
                "application_open INTEGER NOT NULL DEFAULT 1, rental_price REAL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS Booth (" +
                "booth_id INTEGER PRIMARY KEY AUTOINCREMENT, event_id INTEGER, applicant_id INTEGER, brand_name TEXT, " +
                "category TEXT, booth_size TEXT, status TEXT NOT NULL DEFAULT 'Pending', applicant_type TEXT, " +
                "description TEXT, supporting_file_uri TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS Jobs (" +
                "job_id INTEGER PRIMARY KEY AUTOINCREMENT, booth_id INTEGER, event_id INTEGER, job_title TEXT, " +
                "vacancies_count INTEGER, hourly_rate REAL, status TEXT NOT NULL DEFAULT 'Open', description TEXT, " +
                "working_hours TEXT, working_days TEXT, requirements TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS JobApplications (" +
                "application_id INTEGER PRIMARY KEY AUTOINCREMENT, job_id INTEGER, student_id INTEGER, student_name TEXT, " +
                "contact_number TEXT, application_status TEXT NOT NULL DEFAULT 'Pending', course TEXT, " +
                "is_taylor_student INTEGER NOT NULL DEFAULT 0, resume_uri TEXT)");
        seedDemoAdmin(db);
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Never drop the five existing tables: preserve user, event and application records.
        if (oldVersion < 2) {
            addColumnIfMissing(db, "Events", "start_time", "TEXT");
            addColumnIfMissing(db, "Events", "end_time", "TEXT");
            addColumnIfMissing(db, "Events", "banner_uri", "TEXT");
            addColumnIfMissing(db, "Events", "status", "TEXT NOT NULL DEFAULT 'Published'");
            addColumnIfMissing(db, "Events", "application_open", "INTEGER NOT NULL DEFAULT 1");
            addColumnIfMissing(db, "Booth", "applicant_type", "TEXT");
            addColumnIfMissing(db, "Booth", "description", "TEXT");
            addColumnIfMissing(db, "Booth", "supporting_file_uri", "TEXT");
            addColumnIfMissing(db, "Jobs", "description", "TEXT");
            addColumnIfMissing(db, "Jobs", "working_hours", "TEXT");
            addColumnIfMissing(db, "Jobs", "working_days", "TEXT");
            addColumnIfMissing(db, "Jobs", "requirements", "TEXT");
            addColumnIfMissing(db, "JobApplications", "course", "TEXT");
            addColumnIfMissing(db, "JobApplications", "is_taylor_student", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(db, "JobApplications", "resume_uri", "TEXT");
        }
        if (oldVersion < 3) seedDemoAdmin(db);
        if (oldVersion < 4) removeLegacyDemoListings(db);
        if (oldVersion < 5) removeNamedDemoApplications(db);
        if (oldVersion < 6) addColumnIfMissing(db, "Events", "rental_price", "REAL");
    }

    private static void removeLegacyDemoListings(SQLiteDatabase db) {
        String title = "Taylor's Food and Culture Fest";
        String description = "Campus event with student booths, activities and jobs.";
        String category = "Campus Festival";
        String location = "Grand Hall";
        String eventMatch = "event_id IN (SELECT event_id FROM Events WHERE title=? AND description=? AND category=? AND location=? AND organizer_id=1)";
        String[] args = {title, description, category, location};
        db.delete("JobApplications", "job_id IN (SELECT job_id FROM Jobs WHERE " + eventMatch + ")", args);
        db.delete("Jobs", eventMatch, args);
        db.delete("Booth", eventMatch, args);
        db.delete("Events", "title=? AND description=? AND category=? AND location=? AND organizer_id=1", args);
    }
    private static void removeNamedDemoApplications(SQLiteDatabase db) {
        String eventMatch = "event_id IN (SELECT event_id FROM Events WHERE title=? COLLATE NOCASE OR title=? COLLATE NOCASE OR title=? COLLATE NOCASE)";
        String[] names = {"Career & Food Fest", "Campus Food Fest", "Innovation Week"};
        db.delete("JobApplications", "job_id IN (SELECT job_id FROM Jobs WHERE " + eventMatch + ")", names);
        db.delete("Jobs", eventMatch, names);
        db.delete("Booth", eventMatch, names);
        db.delete("Events", "title=? COLLATE NOCASE OR title=? COLLATE NOCASE OR title=? COLLATE NOCASE", names);
    }    private static void seedDemoAdmin(SQLiteDatabase db) {
        try (Cursor c = db.rawQuery("SELECT 1 FROM Users WHERE email = ? COLLATE NOCASE LIMIT 1", new String[]{"admin@campushub.example.com"})) {
            if (c.moveToFirst()) return;
        }
        ContentValues admin = new ContentValues();
        admin.put("full_name", "Campus Hub Admin");
        admin.put("email", "admin@campushub.example.com");
        admin.put("password_hash", PasswordHasher.hash("CampusAdmin#2026"));
        admin.put("role", "Admin");
        admin.put("account_status", "Active");
        db.insert("Users", null, admin);
    }
    private static void addColumnIfMissing(SQLiteDatabase db, String table, String column, String definition) {
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            int name = c.getColumnIndex("name");
            while (c.moveToNext()) if (column.equalsIgnoreCase(c.getString(name))) return;
        }
        db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
    }

    // USERS
    public long insertUser(String name, String email, String password, String role) {
        if (isEmailRegistered(email)) return -1;
        ContentValues v = new ContentValues();
        v.put("full_name", name.trim()); v.put("email", email.trim());
        v.put("password_hash", PasswordHasher.hash(password)); v.put("role", role); v.put("account_status", "Active");
        return getWritableDatabase().insert("Users", null, v);
    }

    public boolean isEmailRegistered(String email) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT 1 FROM Users WHERE email = ? COLLATE NOCASE LIMIT 1", new String[]{email.trim()})) {
            return c.moveToFirst();
        }
    }

    public User authenticateUser(String email, String password) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT user_id,full_name,email,password_hash,role,account_status FROM Users WHERE email = ? COLLATE NOCASE LIMIT 1", new String[]{email.trim()})) {
            if (!c.moveToFirst() || !"Active".equalsIgnoreCase(c.getString(5))) return null;
            String stored = c.getString(3);
            boolean valid = PasswordHasher.verify(password, stored);
            if (!valid && stored != null && !stored.startsWith(PasswordHasher.PREFIX)) {
                valid = stored.equals(password); // one-time upgrade for records made by the original plain-text helper
                if (valid) updatePassword(c.getInt(0), PasswordHasher.hash(password));
            }
            return valid ? new User(c.getInt(0), c.getString(1), c.getString(2), c.getString(4), c.getString(5)) : null;
        }
    }

    private void updatePassword(int id, String hash) {
        ContentValues v = new ContentValues(); v.put("password_hash", hash);
        getWritableDatabase().update("Users", v, "user_id=?", new String[]{String.valueOf(id)});
    }

    public User getUserById(int userId) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT user_id,full_name,email,role,account_status FROM Users WHERE user_id=?", new String[]{String.valueOf(userId)})) {
            return c.moveToFirst() ? userFromCursor(c) : null;
        }
    }

    public ArrayList<User> getAllUsers(String roleFilter, String statusFilter, String search) {
        ArrayList<User> out = new ArrayList<>();
        String sql = "SELECT user_id,full_name,email,role,account_status FROM Users WHERE (?='' OR role=?) AND (?='' OR account_status=?) AND (?='' OR full_name LIKE ? OR email LIKE ?) ORDER BY full_name COLLATE NOCASE";
        String q = search == null ? "" : search.trim();
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{safe(roleFilter),safe(roleFilter),safe(statusFilter),safe(statusFilter),q,"%"+q+"%","%"+q+"%"})) {
            while (c.moveToNext()) out.add(userFromCursor(c));
        }
        return out;
    }

    public boolean updateUserProfile(int userId,String fullName,String email) { ContentValues v=new ContentValues();v.put("full_name",fullName);v.put("email",email);return getWritableDatabase().update("Users",v,"user_id=? AND NOT EXISTS (SELECT 1 FROM Users existing WHERE lower(existing.email)=lower(?) AND existing.user_id<>?)",new String[]{String.valueOf(userId),email,String.valueOf(userId)})>0; }
    public boolean updateUserStatus(int userId, String status) {
        ContentValues v = new ContentValues(); v.put("account_status", status);
        return getWritableDatabase().update("Users", v, "user_id=?", new String[]{String.valueOf(userId)}) > 0;
    }

    private User userFromCursor(Cursor c) { return new User(c.getInt(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4)); }

    // EVENTS
    public long insertEvent(Event event) {
        ContentValues v = eventValues(event);
        return getWritableDatabase().insert("Events", null, v);
    }
    public boolean updateEvent(int id, Event event) { return getWritableDatabase().update("Events", eventValues(event), "event_id=?", new String[]{String.valueOf(id)}) > 0; }
    public boolean updateEventForOrganizer(int id,Event event,int organizerId) { return getWritableDatabase().update("Events",eventValues(event),"event_id=? AND organizer_id=?",new String[]{String.valueOf(id),String.valueOf(organizerId)})>0; }
    public boolean deleteEvent(int id, int organizerId) { ContentValues v=new ContentValues();v.put("status","Deleted");v.put("application_open",0);return getWritableDatabase().update("Events",v,"event_id=? AND organizer_id=?",new String[]{String.valueOf(id),String.valueOf(organizerId)})>0; }
    private ContentValues eventValues(Event e) {
        ContentValues v=new ContentValues(); v.put("title",e.getTitle());v.put("description",e.getDescription());v.put("category",e.getCategory());
        v.put("location",e.getLocation());v.put("booth_capacity",e.getBoothCapacity());v.put("organizer_id",e.getOrganizerId());
        v.put("start_date",e.getStartDate());v.put("end_date",e.getEndDate());v.put("start_time",e.getStartTime());v.put("end_time",e.getEndTime());
        v.put("status",e.getStatus());v.put("application_open",e.isApplicationOpen()?1:0);v.put("banner_uri",e.getBannerUri());if(e.hasBoothRentalPrice())v.put("rental_price",e.getBoothRentalPrice());else v.putNull("rental_price");return v;
    }
    public ArrayList<Event> getAllEvents() { return queryEvents("SELECT * FROM Events ORDER BY event_id DESC",null); }
    public ArrayList<Event> getPublishedEvents() { return queryEvents("SELECT * FROM Events WHERE status='Published' ORDER BY event_id DESC",null); }
    public ArrayList<Event> getEventsByOrganizer(int id) { return queryEvents("SELECT * FROM Events WHERE organizer_id=? AND status!='Deleted' ORDER BY event_id DESC",new String[]{String.valueOf(id)}); }
    public Event getEventById(int id) { ArrayList<Event> rows=queryEvents("SELECT * FROM Events WHERE event_id=?",new String[]{String.valueOf(id)});return rows.isEmpty()?null:rows.get(0); }
    private ArrayList<Event> queryEvents(String sql,String[] args) {
        ArrayList<Event> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery(sql,args)){while(c.moveToNext())out.add(new Event(c.getInt(c.getColumnIndexOrThrow("event_id")),c.getString(c.getColumnIndexOrThrow("title")),c.getString(c.getColumnIndexOrThrow("description")),c.getString(c.getColumnIndexOrThrow("category")),c.getString(c.getColumnIndexOrThrow("location")),c.getInt(c.getColumnIndexOrThrow("booth_capacity")),c.getInt(c.getColumnIndexOrThrow("organizer_id")),c.getString(c.getColumnIndexOrThrow("start_date")),c.getString(c.getColumnIndexOrThrow("end_date")),c.getString(c.getColumnIndexOrThrow("start_time")),c.getString(c.getColumnIndexOrThrow("end_time")),c.getString(c.getColumnIndexOrThrow("status")),c.getInt(c.getColumnIndexOrThrow("application_open"))!=0,get(c,"banner_uri"),c.isNull(c.getColumnIndexOrThrow("rental_price"))?Double.NaN:c.getDouble(c.getColumnIndexOrThrow("rental_price"))));}return out;
    }

    // BOOTHS
    public long applyForBooth(int eventId,int applicantId,String applicantType,String brand,String category,String size,String description,String fileUri) {
        try(Cursor event=getReadableDatabase().rawQuery("SELECT booth_capacity,application_open,status FROM Events WHERE event_id=?",new String[]{String.valueOf(eventId)})){
            if(!event.moveToFirst()||event.getInt(1)==0||!"Published".equalsIgnoreCase(event.getString(2)))return -1;
            try(Cursor count=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM Booth WHERE event_id=? AND status IN ('Pending','Accepted')",new String[]{String.valueOf(eventId)})){if(count.moveToFirst()&&event.getInt(0)>0&&count.getInt(0)>=event.getInt(0))return -1;}
        }
        ContentValues v=new ContentValues();v.put("event_id",eventId);v.put("applicant_id",applicantId);v.put("applicant_type",applicantType);v.put("brand_name",brand);v.put("category",category);v.put("booth_size",size);v.put("description",description);v.put("supporting_file_uri",fileUri);v.put("status","Pending");
        return getWritableDatabase().insert("Booth",null,v);
    }
    public ArrayList<BoothApplication> getBoothApplicationsForUser(int userId) { return queryBooths("SELECT b.*,e.title,u.full_name FROM Booth b LEFT JOIN Events e ON e.event_id=b.event_id LEFT JOIN Users u ON u.user_id=b.applicant_id WHERE b.applicant_id=? ORDER BY b.booth_id DESC",new String[]{String.valueOf(userId)}); }
    public ArrayList<BoothApplication> getBoothApplicationsForOrganizer(int organizerId) { return queryBooths("SELECT b.*,e.title,u.full_name FROM Booth b LEFT JOIN Events e ON e.event_id=b.event_id LEFT JOIN Users u ON u.user_id=b.applicant_id WHERE e.organizer_id=? ORDER BY b.booth_id DESC",new String[]{String.valueOf(organizerId)}); }
    public ArrayList<BoothApplication> getAllBoothApplications() { return queryBooths("SELECT b.*,e.title,u.full_name FROM Booth b LEFT JOIN Events e ON e.event_id=b.event_id LEFT JOIN Users u ON u.user_id=b.applicant_id ORDER BY b.booth_id DESC",null); }
    public boolean setBoothStatus(int boothId,String status) { ContentValues v=new ContentValues();v.put("status",status);return getWritableDatabase().update("Booth",v,"booth_id=?",new String[]{String.valueOf(boothId)})>0; }
    public boolean setBoothStatus(int boothId,String status,int organizerId) { ContentValues v=new ContentValues();v.put("status",status);return getWritableDatabase().update("Booth",v,"booth_id=? AND event_id IN (SELECT event_id FROM Events WHERE organizer_id=?)",new String[]{String.valueOf(boothId),String.valueOf(organizerId)})>0; }
    public int getApprovedBoothEventId(int boothId,int ownerId) { try(Cursor c=getReadableDatabase().rawQuery("SELECT event_id FROM Booth WHERE booth_id=? AND applicant_id=? AND status='Accepted'",new String[]{String.valueOf(boothId),String.valueOf(ownerId)})){return c.moveToFirst()?c.getInt(0):-1;} }
    private ArrayList<BoothApplication> queryBooths(String sql,String[] args) {
        ArrayList<BoothApplication> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery(sql,args)){while(c.moveToNext())out.add(new BoothApplication(c.getInt(c.getColumnIndexOrThrow("booth_id")),c.getInt(c.getColumnIndexOrThrow("event_id")),c.getInt(c.getColumnIndexOrThrow("applicant_id")),get(c,"applicant_type"),get(c,"brand_name"),get(c,"category"),get(c,"booth_size"),get(c,"description"),get(c,"supporting_file_uri"),get(c,"status"),get(c,"title"),get(c,"full_name")));}return out;
    }

    // JOBS
    public long insertJob(Job job) { ContentValues v=jobValues(job);return getWritableDatabase().insert("Jobs",null,v); }
    public boolean updateJob(int id,Job job) { return getWritableDatabase().update("Jobs",jobValues(job),"job_id=?",new String[]{String.valueOf(id)})>0; }
    public long insertJobForOwner(Job job,int ownerId) { if(!ownsApprovedBooth(job.getBoothId(),ownerId,job.getEventId()))return -1;return insertJob(job); }
    public boolean updateJobForOwner(int id,Job job,int ownerId) { if(!ownsApprovedBooth(job.getBoothId(),ownerId,job.getEventId()))return false;return getWritableDatabase().update("Jobs",jobValues(job),"job_id=? AND booth_id IN (SELECT booth_id FROM Booth WHERE applicant_id=?)",new String[]{String.valueOf(id),String.valueOf(ownerId)})>0; }
    private boolean ownsApprovedBooth(int boothId,int ownerId,int eventId) { try(Cursor c=getReadableDatabase().rawQuery("SELECT 1 FROM Booth WHERE booth_id=? AND applicant_id=? AND event_id=? AND status='Accepted'",new String[]{String.valueOf(boothId),String.valueOf(ownerId),String.valueOf(eventId)})){return c.moveToFirst();} }
    public boolean closeJob(int id,int ownerId) { ContentValues v=new ContentValues();v.put("status","Closed");return getWritableDatabase().update("Jobs",v,"job_id=? AND booth_id IN (SELECT booth_id FROM Booth WHERE applicant_id=?)",new String[]{String.valueOf(id),String.valueOf(ownerId)})>0; }
    private ContentValues jobValues(Job j) { ContentValues v=new ContentValues();v.put("booth_id",j.getBoothId());v.put("event_id",j.getEventId());v.put("job_title",j.getJobTitle());v.put("vacancies_count",j.getVacanciesCount());v.put("hourly_rate",j.getHourlyRate());v.put("status",j.getStatus());v.put("description",j.getDescription());v.put("working_hours",j.getWorkingHours());v.put("working_days",j.getWorkingDays());v.put("requirements",j.getRequirements());return v; }
    public ArrayList<Job> getAllOpenJobs() { return queryJobs("SELECT * FROM Jobs WHERE status='Open' ORDER BY job_id DESC",null); }
    public ArrayList<Job> getJobsByEvent(int eventId) { return queryJobs("SELECT * FROM Jobs WHERE event_id=? ORDER BY job_id DESC",new String[]{String.valueOf(eventId)}); }
    public ArrayList<Job> getJobsByOwner(int userId) { return queryJobs("SELECT j.* FROM Jobs j JOIN Booth b ON b.booth_id=j.booth_id WHERE b.applicant_id=? ORDER BY j.job_id DESC",new String[]{String.valueOf(userId)}); }
    public Job getJobById(int jobId) { ArrayList<Job> a=queryJobs("SELECT * FROM Jobs WHERE job_id=?",new String[]{String.valueOf(jobId)});return a.isEmpty()?null:a.get(0); }
    private ArrayList<Job> queryJobs(String sql,String[] args) { ArrayList<Job> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery(sql,args)){while(c.moveToNext())out.add(new Job(c.getInt(c.getColumnIndexOrThrow("job_id")),c.getInt(c.getColumnIndexOrThrow("booth_id")),c.getInt(c.getColumnIndexOrThrow("event_id")),get(c,"job_title"),c.getInt(c.getColumnIndexOrThrow("vacancies_count")),c.getDouble(c.getColumnIndexOrThrow("hourly_rate")),get(c,"status"),get(c,"description"),get(c,"working_hours"),get(c,"working_days"),get(c,"requirements")));}return out; }

    // JOB APPLICATIONS
    public long applyForJob(int jobId,int studentId,String studentName,String contact) { return applyForJob(jobId,studentId,studentName,"",contact,false,null); }
    public long applyForJob(int jobId,int studentId,String studentName,String course,String contact,boolean isTaylorStudent,String resumeUri) {
        Job job=getJobById(jobId);if(job==null||!"Open".equalsIgnoreCase(job.getStatus())||hasApplied(jobId,studentId))return -1;
        ContentValues v=new ContentValues();v.put("job_id",jobId);v.put("student_id",studentId);v.put("student_name",studentName);v.put("contact_number",contact);v.put("course",course);v.put("is_taylor_student",isTaylorStudent?1:0);v.put("resume_uri",resumeUri);v.put("application_status","Pending");return getWritableDatabase().insert("JobApplications",null,v);
    }
    public boolean hasApplied(int jobId,int studentId) { try(Cursor c=getReadableDatabase().rawQuery("SELECT 1 FROM JobApplications WHERE job_id=? AND student_id=?",new String[]{String.valueOf(jobId),String.valueOf(studentId)})){return c.moveToFirst();} }
    public ArrayList<JobApplication> getJobApplicationsByStudent(int studentId) { return queryJobApplications("SELECT a.*,j.job_title,e.title FROM JobApplications a LEFT JOIN Jobs j ON j.job_id=a.job_id LEFT JOIN Events e ON e.event_id=j.event_id WHERE a.student_id=? ORDER BY a.application_id DESC",new String[]{String.valueOf(studentId)}); }
    public ArrayList<JobApplication> getJobApplicationsByJob(int jobId,int ownerId) { return queryJobApplications("SELECT a.*,j.job_title,e.title FROM JobApplications a JOIN Jobs j ON j.job_id=a.job_id JOIN Booth b ON b.booth_id=j.booth_id LEFT JOIN Events e ON e.event_id=j.event_id WHERE a.job_id=? AND b.applicant_id=? ORDER BY a.application_id DESC",new String[]{String.valueOf(jobId),String.valueOf(ownerId)}); }
    public boolean setJobApplicationStatus(int applicationId,String status,int ownerId) { ContentValues v=new ContentValues();v.put("application_status",status);return getWritableDatabase().update("JobApplications",v,"application_id=? AND job_id IN (SELECT j.job_id FROM Jobs j JOIN Booth b ON b.booth_id=j.booth_id WHERE b.applicant_id=?)",new String[]{String.valueOf(applicationId),String.valueOf(ownerId)})>0; }
    private ArrayList<JobApplication> queryJobApplications(String sql,String[] args) { ArrayList<JobApplication> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery(sql,args)){while(c.moveToNext())out.add(new JobApplication(c.getInt(c.getColumnIndexOrThrow("application_id")),c.getInt(c.getColumnIndexOrThrow("job_id")),c.getInt(c.getColumnIndexOrThrow("student_id")),get(c,"student_name"),get(c,"course"),get(c,"contact_number"),c.getInt(c.getColumnIndexOrThrow("is_taylor_student"))!=0,get(c,"resume_uri"),get(c,"application_status"),get(c,"job_title"),get(c,"title")));}return out; }

    private static String get(Cursor c,String column) { int i=c.getColumnIndex(column);return i<0||c.isNull(i)?"":c.getString(i); }
    private static String safe(String s) { return s==null?"":s; }
}






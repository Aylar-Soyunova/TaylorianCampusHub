package com.example.tayloriancampushub.features;

import android.os.Bundle;import android.view.MenuItem;import android.view.View;import android.widget.PopupMenu;import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.SessionManager;import com.example.tayloriancampushub.adapters.BoothApplicationAdapter;import com.example.tayloriancampushub.adapters.JobApplicationAdapter;

public class StudentActivity extends ScreenActivity {
 private JobApplicationAdapter jobs;private BoothApplicationAdapter booths;private RecyclerView jobList,boothList;
 @Override protected void onCreate(Bundle s){super.onCreate(s);if(!allow(SessionManager.STUDENT))return;setContentView(R.layout.activity_student_activity);db=new com.example.tayloriancampushub.database.DatabaseHelper(this);jobList=findViewById(R.id.studentApplicationsRecycler);boothList=findViewById(R.id.studentBoothApplicationsRecycler);jobList.setLayoutManager(new LinearLayoutManager(this));boothList.setLayoutManager(new LinearLayoutManager(this));jobs=new JobApplicationAdapter();booths=new BoothApplicationAdapter(null);jobList.setAdapter(jobs);boothList.setAdapter(booths);findViewById(R.id.applicationFilters).setOnClickListener(this::showFilter);findViewById(R.id.logoutButton).setOnClickListener(v->logout());findViewById(R.id.navDiscover).setOnClickListener(v->open(com.example.tayloriancampushub.MainActivity.class));findViewById(R.id.navProfile).setOnClickListener(v->open(ProfileActivity.class));findViewById(R.id.navEvents).setOnClickListener(v->open(com.example.tayloriancampushub.MainActivity.class));findViewById(R.id.navActivity).setOnClickListener(v->recreate());}
 @Override protected void onResume(){super.onResume();if(jobs!=null){jobs.submit(db.getJobApplicationsByStudent(SessionManager.userId(this)));booths.submit(db.getBoothApplicationsForUser(SessionManager.userId(this)));}}
 private void showFilter(View anchor){PopupMenu p=new PopupMenu(this,anchor);p.getMenu().add("All");p.getMenu().add("Job");p.getMenu().add("Booth");p.setOnMenuItemClickListener((MenuItem i)->{boolean job=!"Booth".contentEquals(i.getTitle()),booth=!"Job".contentEquals(i.getTitle());jobList.setVisibility(job?View.VISIBLE:View.GONE);boothList.setVisibility(booth?View.VISIBLE:View.GONE);return true;});p.show();}
}



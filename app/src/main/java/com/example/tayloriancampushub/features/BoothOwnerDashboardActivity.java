package com.example.tayloriancampushub.features;

import android.content.Intent;import android.os.Bundle;import android.view.View;import androidx.recyclerview.widget.LinearLayoutManager;import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.SessionManager;import com.example.tayloriancampushub.adapters.BoothApplicationAdapter;import com.example.tayloriancampushub.adapters.JobAdapter;import com.example.tayloriancampushub.models.Job;

public class BoothOwnerDashboardActivity extends ScreenActivity {
 private BoothApplicationAdapter booths;private JobAdapter jobs;
 @Override protected void onCreate(Bundle s){super.onCreate(s);if(!allow(SessionManager.OWNER))return;setContentView(R.layout.activity_booth_owner_dashboard);db=new com.example.tayloriancampushub.database.DatabaseHelper(this);((android.widget.TextView)findViewById(R.id.subtitle_activity_booth_owner_dashboard)).setText("Welcome, "+SessionManager.name(this)+". Manage your booth rentals and listings.");
  RecyclerView boothList=findViewById(R.id.ownerBoothApplicationsRecycler),jobList=findViewById(R.id.ownerJobsRecycler);boothList.setLayoutManager(new LinearLayoutManager(this));jobList.setLayoutManager(new LinearLayoutManager(this));booths=new BoothApplicationAdapter(null);jobs=new JobAdapter(this::openApplicants);boothList.setAdapter(booths);jobList.setAdapter(jobs);
  findViewById(R.id.ownerCreateJob).setOnClickListener(v->open(ManageJobListingActivity.class));findViewById(R.id.ownerViewBooth).setOnClickListener(v->{boothList.setVisibility(boothList.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);});findViewById(R.id.ownerEditProfile).setOnClickListener(v->startActivity(new android.content.Intent(this,ProfileActivity.class)));findViewById(R.id.logoutButton).setOnClickListener(v->logout());findViewById(R.id.navProfile).setOnClickListener(v->startActivity(new android.content.Intent(this,ProfileActivity.class)));
 }
 @Override protected void onResume(){super.onResume();if(booths!=null){booths.submit(db.getBoothApplicationsForUser(SessionManager.userId(this)));jobs.submit(db.getJobsByOwner(SessionManager.userId(this)));}}
 private void openApplicants(Job j){Intent i=new Intent(this,ManageJobApplicantsActivity.class);i.putExtra(ManageJobApplicantsActivity.EXTRA_JOB_ID,j.getJobId());startActivity(i);}
}



package com.example.tayloriancampushub.features;

import android.os.Bundle;import android.view.MenuItem;import android.view.View;import android.widget.PopupMenu;import android.widget.TextView;import androidx.recyclerview.widget.LinearLayoutManager;import androidx.recyclerview.widget.RecyclerView;import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.SessionManager;import com.example.tayloriancampushub.adapters.JobApplicantAdapter;import com.example.tayloriancampushub.models.Job;import com.example.tayloriancampushub.models.JobApplication;import java.util.ArrayList;import java.util.List;
public class ManageJobApplicantsActivity extends ScreenActivity {
 public static final String EXTRA_JOB_ID="job_id";private int jobId;private JobApplicantAdapter adapter;private String filter="All";private List<JobApplication> all=new ArrayList<>();
 @Override protected void onCreate(Bundle s){super.onCreate(s);if(!allow(SessionManager.OWNER))return;setContentView(R.layout.activity_manage_job_applicants);db=new com.example.tayloriancampushub.database.DatabaseHelper(this);jobId=getIntent().getIntExtra(EXTRA_JOB_ID,-1);Job job=db.getJobById(jobId);if(job==null){toast("Job listing not found.");finish();return;}((TextView)findViewById(R.id.subtitle_activity_manage_job_applicants)).setText(job.getJobTitle()+"  |  "+job.getVacanciesCount()+" vacancies");RecyclerView list=findViewById(R.id.jobApplicantsRecycler);list.setLayoutManager(new LinearLayoutManager(this));adapter=new JobApplicantAdapter(this::change);list.setAdapter(adapter);findViewById(R.id.applicantFilters).setOnClickListener(this::showFilters);load();}
 private void load(){all=db.getJobApplicationsByJob(jobId,SessionManager.userId(this));filterRows();}
 private void filterRows(){ArrayList<JobApplication> shown=new ArrayList<>();for(JobApplication a:all)if(filter.equals("All")||filter.equalsIgnoreCase(a.getStatus()))shown.add(a);adapter.submit(shown);}
 private void showFilters(View v){PopupMenu p=new PopupMenu(this,v);for(String x:new String[]{"All","Pending","Accepted","Rejected"})p.getMenu().add(x);p.setOnMenuItemClickListener((MenuItem i)->{filter=i.getTitle().toString();filterRows();return true;});p.show();}
 private void change(JobApplication a,String status){if(db.setJobApplicationStatus(a.getApplicationId(),status,SessionManager.userId(this))){toast("Application "+status.toLowerCase()+".");load();}else toast("Could not update this application.");}
}



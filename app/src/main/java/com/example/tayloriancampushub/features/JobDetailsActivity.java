package com.example.tayloriancampushub.features;

import android.content.Intent;import android.os.Bundle;import android.widget.TextView;
import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.SessionManager;import com.example.tayloriancampushub.models.Job;

public class JobDetailsActivity extends ScreenActivity {
 public static final String EXTRA_JOB_ID="job_id";private Job job;
 @Override protected void onCreate(Bundle state){super.onCreate(state);setContentView(R.layout.activity_job_details);db=new com.example.tayloriancampushub.database.DatabaseHelper(this);int id=getIntent().getIntExtra(EXTRA_JOB_ID,-1);job=db.getJobById(id);if(job==null){toast("That job listing is no longer available.");finish();return;}
  setText(R.id.title_activity_job_details,job.getJobTitle());setText(R.id.jobSummaryTitle,job.getJobTitle());setText(R.id.jobStatus,job.getStatus()+"  |  "+job.getVacanciesCount()+" vacancies");setText(R.id.jobDescriptionText,job.getDescription());setText(R.id.jobHoursText,"Hours: "+job.getWorkingHours()+"  "+job.getWorkingDays());setText(R.id.jobAllowanceText,String.format("Allowance: RM %.2f per hour",job.getHourlyRate()));setText(R.id.jobRequirementsText,"Requirements: "+job.getRequirements());
  com.example.tayloriancampushub.models.Event e=db.getEventById(job.getEventId());if(e!=null){setText(R.id.subtitle_activity_job_details,e.getTitle());setText(R.id.jobEventText,"Event: "+e.getTitle()+"  |  "+e.getLocation());}
  findViewById(R.id.jobApplyButton).setOnClickListener(v->{if(!SessionManager.isLoggedIn(this)){AuthPrompt.showForApplication(this,AuthActivity.CONTINUE_APPLY_JOB,job.getJobId());return;}if(!SessionManager.sameRole(SessionManager.role(this),SessionManager.STUDENT)){toast("Only student accounts can apply for jobs.");return;}Intent i=new Intent(this,ApplyJobActivity.class);i.putExtra(EXTRA_JOB_ID,job.getJobId());startActivity(i);});
 }
 private void setText(int id,String s){TextView v=findViewById(id);if(v!=null)v.setText(s==null?"":s);}
}



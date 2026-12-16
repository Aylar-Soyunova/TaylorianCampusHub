package com.example.tayloriancampushub.features;


import android.content.Intent;import android.net.Uri;import android.os.Bundle;import android.widget.RadioGroup;import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;import androidx.activity.result.contract.ActivityResultContracts;
import com.google.android.material.textfield.TextInputEditText;
import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.SessionManager;import com.example.tayloriancampushub.models.Job;

public class ApplyJobActivity extends ScreenActivity {
 private ActivityResultLauncher<Intent> picker;private Uri resume;private Job job;
 @Override protected void onCreate(Bundle s){super.onCreate(s);if(!allow(SessionManager.STUDENT))return;setContentView(R.layout.activity_apply_job);db=new com.example.tayloriancampushub.database.DatabaseHelper(this);picker=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),r->{if(r.getResultCode()==RESULT_OK&&r.getData()!=null&&r.getData().getData()!=null){resume=r.getData().getData();try{getContentResolver().takePersistableUriPermission(resume,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}TextView b=findViewById(R.id.jobResumeUpload);b.setText("Resume selected: "+fileName(resume));}});
  job=db.getJobById(getIntent().getIntExtra(JobDetailsActivity.EXTRA_JOB_ID,-1));if(job==null||!"Open".equalsIgnoreCase(job.getStatus())){toast("This job is not accepting applications.");finish();return;}
  TextInputEditText name=findViewById(R.id.jobApplicantName);name.setText(SessionManager.name(this));
  findViewById(R.id.jobResumeUpload).setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/pdf");i.addCategory(Intent.CATEGORY_OPENABLE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);picker.launch(i);});
  findViewById(R.id.jobSubmitApplication).setOnClickListener(v->submit());
 }
 private void submit(){TextInputEditText name=findViewById(R.id.jobApplicantName),course=findViewById(R.id.jobApplicantCourse),phone=findViewById(R.id.jobApplicantPhone);String n=value(name),c=value(course),p=value(phone);if(n.isEmpty()){UiMessages.showError(this, "Enter your full name");return;}if(c.isEmpty()){UiMessages.showError(this, "Enter your course");return;}if(p.isEmpty()||p.length()<7){UiMessages.showError(this, "Enter a valid contact number");return;}RadioGroup g=findViewById(R.id.jobApplicantStudent);if(g.getCheckedRadioButtonId()==-1){toast("Select whether you are a Taylor's student.");return;}if(resume==null){toast("Choose your resume PDF before submitting.");return;}boolean student=g.getCheckedRadioButtonId()==R.id.jobApplicantYes;long id=db.applyForJob(job.getJobId(),SessionManager.userId(this),n,c,p,student,resume.toString());if(id<0){toast("You have already applied, or this listing is unavailable.");return;}toast("Application submitted.");finish();}
 private String value(TextInputEditText e){return e.getText()==null?"":e.getText().toString().trim();}
 private String fileName(Uri u){String last=u.getLastPathSegment();return last==null?"PDF attached":last;}
}




package com.example.tayloriancampushub.adapters;

import android.view.LayoutInflater;import android.view.View;import android.view.ViewGroup;import android.widget.TextView;import androidx.annotation.NonNull;import androidx.recyclerview.widget.RecyclerView;import com.google.android.material.button.MaterialButton;
import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.models.JobApplication;import java.util.ArrayList;import java.util.List;
public class JobApplicantAdapter extends RecyclerView.Adapter<JobApplicantAdapter.Holder>{
 public interface Listener{void change(JobApplication app,String status);}private final List<JobApplication> rows=new ArrayList<>();private final Listener listener;public JobApplicantAdapter(Listener l){listener=l;}public void submit(List<JobApplication> a){rows.clear();if(a!=null)rows.addAll(a);notifyDataSetChanged();}
 @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p,int t){return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_applicant,p,false));}
 @Override public void onBindViewHolder(@NonNull Holder h,int p){JobApplication a=rows.get(p);h.name.setText(a.getStudentName());h.meta.setText(a.getCourse()+"  |  "+a.getContact()+(a.getResumeUri().isEmpty()?"":"  |  Resume PDF attached"));StatusStyle.apply(h.status,a.getStatus());h.accept.setOnClickListener(v->listener.change(a,"Accepted"));h.reject.setOnClickListener(v->listener.change(a,"Rejected"));}
 @Override public int getItemCount(){return rows.size();}static class Holder extends RecyclerView.ViewHolder{TextView name,meta,status;MaterialButton accept,reject;Holder(View v){super(v);name=v.findViewById(R.id.applicantCardTitle);meta=v.findViewById(R.id.applicantCardMeta);status=v.findViewById(R.id.applicantCardStatus);accept=v.findViewById(R.id.applicantAccept);reject=v.findViewById(R.id.applicantReject);}}
}



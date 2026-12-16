package com.example.tayloriancampushub.adapters;

import android.view.LayoutInflater;import android.view.View;import android.view.ViewGroup;import android.widget.TextView;
import androidx.annotation.NonNull;import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.models.JobApplication;import java.util.ArrayList;import java.util.List;

public class JobApplicationAdapter extends RecyclerView.Adapter<JobApplicationAdapter.Holder>{
 private final List<JobApplication> data=new ArrayList<>();public void submit(List<JobApplication> rows){data.clear();if(rows!=null)data.addAll(rows);notifyDataSetChanged();}
 @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p,int t){return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_application,p,false));}
 @Override public void onBindViewHolder(@NonNull Holder h,int i){JobApplication a=data.get(i);h.title.setText(a.getJobTitle());h.meta.setText((a.getEventTitle()==null?"":a.getEventTitle())+(a.getResumeUri().isEmpty()?"":"  |  Resume attached"));StatusStyle.apply(h.status,a.getStatus());}
 @Override public int getItemCount(){return data.size();}
 static class Holder extends RecyclerView.ViewHolder{TextView title,meta,status;Holder(View v){super(v);title=v.findViewById(R.id.applicationCardTitle);meta=v.findViewById(R.id.applicationCardMeta);status=v.findViewById(R.id.applicationCardStatus);}}
}



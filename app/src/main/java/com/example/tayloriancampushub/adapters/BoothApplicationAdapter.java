package com.example.tayloriancampushub.adapters;

import android.view.LayoutInflater;import android.view.View;import android.view.ViewGroup;import android.widget.TextView;
import androidx.annotation.NonNull;import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.models.BoothApplication;import java.util.ArrayList;import java.util.List;

public class BoothApplicationAdapter extends RecyclerView.Adapter<BoothApplicationAdapter.Holder>{
 public interface Listener{void review(BoothApplication app,boolean approve);}private final List<BoothApplication> data=new ArrayList<>();private final Listener listener;
 public BoothApplicationAdapter(Listener l){listener=l;}public void submit(List<BoothApplication> rows){data.clear();if(rows!=null)data.addAll(rows);notifyDataSetChanged();}
 @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p,int t){return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_booth,p,false));}
 @Override public void onBindViewHolder(@NonNull Holder h,int i){BoothApplication a=data.get(i);h.title.setText(a.getBrandName());h.meta.setText("Booth #"+a.getBoothId()+"  |  "+a.getEventTitle()+"  |  "+a.getCategory()+"  |  "+a.getSize()+"  |  "+a.getApplicantName());StatusStyle.apply(h.status,a.getStatus());boolean pending=listener!=null&&"Pending".equalsIgnoreCase(a.getStatus());if(h.approve!=null){h.approve.setVisibility(pending?View.VISIBLE:View.GONE);h.approve.setOnClickListener(pending?v->listener.review(a,true):null);}if(h.reject!=null){h.reject.setVisibility(pending?View.VISIBLE:View.GONE);h.reject.setOnClickListener(pending?v->listener.review(a,false):null);}}
 @Override public int getItemCount(){return data.size();}
 static class Holder extends RecyclerView.ViewHolder{TextView title,meta,status;MaterialButton approve,reject;Holder(View v){super(v);title=v.findViewById(R.id.boothCardTitle);meta=v.findViewById(R.id.boothCardMeta);status=v.findViewById(R.id.boothCardStatus);approve=v.findViewById(R.id.boothApprove);reject=v.findViewById(R.id.boothReject);}}
}



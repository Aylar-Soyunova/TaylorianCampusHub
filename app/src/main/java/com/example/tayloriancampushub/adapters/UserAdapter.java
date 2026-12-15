package com.example.tayloriancampushub.adapters;

import android.view.LayoutInflater;import android.view.View;import android.view.ViewGroup;import android.widget.TextView;
import androidx.annotation.NonNull;import androidx.recyclerview.widget.RecyclerView;import com.google.android.material.button.MaterialButton;
import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.models.User;import java.util.ArrayList;import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.Holder>{
 public interface Listener{void action(User user,String status);}private final List<User> data=new ArrayList<>();private final Listener listener;
 public UserAdapter(Listener l){listener=l;}public void submit(List<User> rows){data.clear();if(rows!=null)data.addAll(rows);notifyDataSetChanged();}
 @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup p,int t){return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_user_account,p,false));}
 @Override public void onBindViewHolder(@NonNull Holder h,int i){User u=data.get(i);h.title.setText(u.getFullName());h.meta.setText(u.getEmail()+"  |  "+u.getRole());StatusStyle.apply(h.status,u.getAccountStatus());if(h.freeze!=null)h.freeze.setOnClickListener(v->listener.action(u,"Frozen"));if(h.block!=null)h.block.setOnClickListener(v->listener.action(u,"Blocked"));}
 @Override public int getItemCount(){return data.size();}
 static class Holder extends RecyclerView.ViewHolder{TextView title,meta,status;MaterialButton freeze,block;Holder(View v){super(v);title=v.findViewById(R.id.userCardTitle);meta=v.findViewById(R.id.userCardMeta);status=v.findViewById(R.id.userCardStatus);freeze=v.findViewById(R.id.userFreezeRow);block=v.findViewById(R.id.userBlockRow);}}
}

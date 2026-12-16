package com.example.tayloriancampushub.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.models.Job;
import java.util.ArrayList;
import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.Holder> {
    public interface Listener { void onJob(Job job); }
    private final List<Job> data = new ArrayList<>();
    private final Listener listener;
    private final int itemLayout;

    public JobAdapter(Listener listener) { this(listener, R.layout.item_job); }
    public JobAdapter(Listener listener, int itemLayout) { this.listener = listener; this.itemLayout = itemLayout; }
    public void submit(List<Job> rows) { data.clear(); if (rows != null) data.addAll(rows); notifyDataSetChanged(); }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(itemLayout, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        Job job = data.get(position);
        holder.title.setText(job.getJobTitle());
        holder.meta.setText(String.format(java.util.Locale.ROOT, "RM %.2f/hour  |  %d vacancies", job.getHourlyRate(), job.getVacanciesCount()));
        StatusStyle.apply(holder.status, job.getStatus());
        holder.itemView.setOnClickListener(v -> listener.onJob(job));
    }
    @Override public int getItemCount() { return data.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        TextView title, meta, status;
        Holder(View view) { super(view); title=view.findViewById(R.id.jobCardTitle); meta=view.findViewById(R.id.jobCardMeta); status=view.findViewById(R.id.jobCardStatus); }
    }
}



package com.example.tayloriancampushub.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.models.Event;
import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.Holder> {
    public interface Listener { void onEvent(Event event); }
    private final List<Event> data = new ArrayList<>();
    private final Listener listener;
    private final int itemLayout;

    public EventAdapter(Listener listener) { this(listener, R.layout.item_event); }
    public EventAdapter(Listener listener, int itemLayout) { this.listener = listener; this.itemLayout = itemLayout; }
    public void submit(List<Event> rows) { data.clear(); if (rows != null) data.addAll(rows); notifyDataSetChanged(); }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(itemLayout, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        Event event = data.get(position);
        holder.title.setText(event.getTitle());
        holder.meta.setText(join(event.getStartDate(), event.getLocation()));
        StatusStyle.apply(holder.status, event.isApplicationOpen() ? "Open" : event.getStatus());
        if (holder.image != null && event.getBannerUri() != null && !event.getBannerUri().isEmpty()) {
            try { holder.image.setImageURI(Uri.parse(event.getBannerUri())); } catch (Exception ignored) { }
        }
        holder.itemView.setOnClickListener(v -> listener.onEvent(event));
    }
    @Override public int getItemCount() { return data.size(); }
    private static String join(String date, String location) {
        date = date == null ? "" : date.trim(); location = location == null ? "" : location.trim();
        return date.isEmpty() ? location : location.isEmpty() ? date : date + "  |  " + location;
    }
    static class Holder extends RecyclerView.ViewHolder {
        TextView title, meta, status; ImageView image;
        Holder(View view) {
            super(view); title = view.findViewById(R.id.eventCardTitle);
            meta = view.findViewById(R.id.eventCardMeta); status = view.findViewById(R.id.eventCardStatus);
            image = view.findViewById(R.id.eventCardImage);
        }
    }
}



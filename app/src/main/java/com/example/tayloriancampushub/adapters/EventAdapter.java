package com.example.tayloriancampushub.adapters;

import android.content.res.ColorStateList;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.models.Event;
import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.Holder> {
    public interface Listener { void onEvent(Event event); }

    public enum CardStyle {
        EVENT(R.drawable.ic_event_date, R.color.campus_blue, R.drawable.bg_icon_tile_event),
        BOOTH(R.drawable.ic_booth, R.color.campus_teal, R.drawable.bg_icon_tile_booth);

        @DrawableRes final int icon;
        @ColorRes final int tint;
        @DrawableRes final int tile;

        CardStyle(@DrawableRes int icon, @ColorRes int tint, @DrawableRes int tile) {
            this.icon = icon; this.tint = tint; this.tile = tile;
        }
    }

    private final List<Event> data = new ArrayList<>();
    private final Listener listener;
    private final int itemLayout;
    private final CardStyle style;

    public EventAdapter(Listener listener) { this(listener, R.layout.item_event, CardStyle.EVENT); }
    public EventAdapter(Listener listener, int itemLayout) { this(listener, itemLayout, CardStyle.EVENT); }
    public EventAdapter(Listener listener, int itemLayout, CardStyle style) {
        this.listener = listener; this.itemLayout = itemLayout; this.style = style;
    }

    public void submit(List<Event> rows) { data.clear(); if (rows != null) data.addAll(rows); notifyDataSetChanged(); }

    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(itemLayout, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        Event event = data.get(position);
        holder.title.setText(event.getTitle());
        holder.meta.setText(join(event.getStartDate(), event.getLocation()));
        StatusStyle.apply(holder.status, event.isApplicationOpen() ? "Open" : event.getStatus());
        if (holder.image != null) bindImage(holder.image, event);
        holder.itemView.setOnClickListener(v -> listener.onEvent(event));
    }

    private void bindImage(ImageView image, Event event) {
        String banner = event.getBannerUri();
        if (banner != null && !banner.trim().isEmpty()) {
            try {
                ImageViewCompat.setImageTintList(image, null);
                image.setPadding(0, 0, 0, 0);
                image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                image.setImageURI(Uri.parse(banner));
                image.setContentDescription(event.getTitle() + " banner");
                image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
                if (image.getDrawable() != null) return; // banner loaded
            } catch (Exception ignored) { /* fall through to the placeholder icon */ }
        }
        int pad = Math.round(18 * image.getResources().getDisplayMetrics().density);
        image.setPadding(pad, pad, pad, pad);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setBackgroundResource(style.tile);
        image.setImageResource(style.icon);
        ImageViewCompat.setImageTintList(image,
                ColorStateList.valueOf(ContextCompat.getColor(image.getContext(), style.tint)));
        image.setContentDescription(null);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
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
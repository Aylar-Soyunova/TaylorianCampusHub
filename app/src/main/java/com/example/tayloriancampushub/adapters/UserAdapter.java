package com.example.tayloriancampushub.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.models.User;
import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.Holder> {
    public interface Listener { void action(User user, String status); }
    private final List<User> data = new ArrayList<>();
    private final Listener listener;
    public UserAdapter(Listener listener) { this.listener = listener; }
    public void submit(List<User> rows) { data.clear(); if (rows != null) data.addAll(rows); notifyDataSetChanged(); }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_account, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder h, int position) {
        User user = data.get(position);
        h.title.setText(user.getFullName());
        h.meta.setText(user.getEmail() + "  •  " + user.getRole());
        StatusStyle.apply(h.status, user.getAccountStatus());
        boolean active = "Active".equalsIgnoreCase(user.getAccountStatus());
        boolean blocked = "Blocked".equalsIgnoreCase(user.getAccountStatus());
        boolean frozen = "Frozen".equalsIgnoreCase(user.getAccountStatus());
        h.freeze.setText(blocked ? "Blocked" : active ? "Freeze" : frozen ? "Unfreeze" : "Activate");
        h.freeze.setEnabled(!blocked);
        h.block.setText(blocked ? "Unblock" : "Block");
        h.freeze.setOnClickListener(v -> listener.action(user, active ? "Frozen" : "Active"));
        h.block.setOnClickListener(v -> listener.action(user, blocked ? "Active" : "Blocked"));
    }
    @Override public int getItemCount() { return data.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        TextView title, meta, status;
        MaterialButton freeze, block;
        Holder(View view) {
            super(view);
            title = view.findViewById(R.id.userCardTitle);
            meta = view.findViewById(R.id.userCardMeta);
            status = view.findViewById(R.id.userCardStatus);
            freeze = view.findViewById(R.id.userFreezeRow);
            block = view.findViewById(R.id.userBlockRow);
        }
    }
}





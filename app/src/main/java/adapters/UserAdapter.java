package com.example.shoppinglist.activities;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.shoppinglist.R;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
    private List<UserListActivity.UserItem> userList;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onSelectUser(int userId, String userName);
        void onDeleteUser(int userId);
    }

    public UserAdapter(List<UserListActivity.UserItem> userList, OnUserActionListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        UserListActivity.UserItem user = userList.get(position);

        holder.tvUserName.setText(user.name);

        if (user.isCurrent) {
            holder.cardView.setCardBackgroundColor(holder.itemView.getContext().getColor(R.color.purple_200));
            holder.tvCurrent.setVisibility(View.VISIBLE);
        } else {
            holder.cardView.setCardBackgroundColor(holder.itemView.getContext().getColor(android.R.color.white));
            holder.tvCurrent.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSelectUser(user.id, user.name);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteUser(user.id);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvUserName;
        TextView tvCurrent;
        ImageButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvCurrent = itemView.findViewById(R.id.tvCurrent);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
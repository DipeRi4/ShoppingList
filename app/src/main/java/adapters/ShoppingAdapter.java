package com.example.shoppinglist.adapters;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.shoppinglist.R;
import com.example.shoppinglist.data.DatabaseHelper;

public class ShoppingAdapter extends RecyclerView.Adapter<ShoppingAdapter.ViewHolder> {
    private Context context;
    private Cursor cursor;
    private OnItemActionListener listener;

    public interface OnItemActionListener {
        void onToggleBought(int itemId, boolean isBought);
        void onDelete(int itemId);
    }

    public ShoppingAdapter(Context context, Cursor cursor, OnItemActionListener listener) {
        this.context = context;
        this.cursor = cursor;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shopping, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        if (cursor.moveToPosition(position)) {
            final int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_ID));
            final String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_NAME));
            final String category = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
            final int isBought = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_IS_BOUGHT));

            holder.tvItemName.setText(name);
            holder.tvCategory.setText(category);

            holder.checkBought.setOnCheckedChangeListener(null);
            holder.checkBought.setChecked(isBought == 1);

            if (isBought == 1) {
                holder.cardView.setCardBackgroundColor(context.getColor(android.R.color.darker_gray));
                holder.cardView.setAlpha(0.6f);
                holder.tvItemName.setPaintFlags(holder.tvItemName.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                holder.tvCategory.setAlpha(0.6f);
            } else {
                holder.cardView.setCardBackgroundColor(context.getColor(android.R.color.white));
                holder.cardView.setAlpha(1f);
                holder.tvItemName.setPaintFlags(holder.tvItemName.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                holder.tvCategory.setAlpha(1f);
            }

            holder.checkBought.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onToggleBought(id, isChecked);
                }
            });

            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(id);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    public void changeCursor(Cursor newCursor) {
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
        cursor = newCursor;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        CheckBox checkBought;
        TextView tvItemName;
        TextView tvCategory;
        ImageButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            checkBought = itemView.findViewById(R.id.checkBought);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
package com.itemregister.app.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.itemregister.app.R;
import com.itemregister.app.model.ItemModel;
import com.itemregister.app.util.ImageUtil;

import java.util.ArrayList;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    public interface OnItemClickListener {
        void onSingleClick(ItemModel item);
        void onDoubleClick(ItemModel item);
    }

    private List<ItemModel> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public ItemAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ItemModel> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        ItemModel item = items.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivImage;
        private final TextView tvName;
        private final TextView tvDescription;
        private final TextView tvCategoryBadge;
        private final ChipGroup chipGroupTags;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivItemImage);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvDescription = itemView.findViewById(R.id.tvItemDescription);
            tvCategoryBadge = itemView.findViewById(R.id.tvCategoryBadge);
            chipGroupTags = itemView.findViewById(R.id.chipGroupTags);
        }

        void bind(ItemModel item, OnItemClickListener listener) {
            tvName.setText(item.name);
            tvDescription.setText(item.description != null ? item.description : "");

            // Category badge
            if (item.categoryName != null && !item.categoryName.equalsIgnoreCase("None")) {
                tvCategoryBadge.setVisibility(View.VISIBLE);
                tvCategoryBadge.setText(item.categoryName);
            } else {
                tvCategoryBadge.setVisibility(View.GONE);
            }

            // Image
            if (item.imageData != null && !item.imageData.isEmpty()) {
                Bitmap bmp = ImageUtil.decodeBase64(item.imageData);
                if (bmp != null) {
                    ivImage.setImageBitmap(bmp);
                } else {
                    ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            // Tags
            chipGroupTags.removeAllViews();
            Context ctx = chipGroupTags.getContext();
            if (item.tags != null) {
                int max = Math.min(item.tags.size(), 3);
                for (int i = 0; i < max; i++) {
                    Chip chip = new Chip(ctx);
                    chip.setText(item.tags.get(i));
                    chip.setTextSize(10f);
                    chip.setChipMinHeight(24f);
                    chip.setClickable(false);
                    chip.setFocusable(false);
                    chip.setEnsureMinTouchTargetSize(false);
                    chipGroupTags.addView(chip);
                }
            }

            // Double-tap detection
            GestureDetector detector = new GestureDetector(
                    itemView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onSingleTapConfirmed(MotionEvent e) {
                            listener.onSingleClick(item);
                            return true;
                        }
                        @Override
                        public boolean onDoubleTap(MotionEvent e) {
                            listener.onDoubleClick(item);
                            return true;
                        }
                    }
            );
            itemView.setOnTouchListener((v, event) -> {
                detector.onTouchEvent(event);
                return true;
            });
        }
    }
}

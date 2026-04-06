package com.xhx.travel.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.xhx.travel.bean.TravelItem;
import com.xhx.travel.R;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.ViewHolder> {
    private List<TravelItem> mList;
    private Context mContext;
    private OnItemClickListener mListener;

    public NewsAdapter(List<TravelItem> list) {
        mList = list;
    }

    public TravelItem getItem(int position) {
        return mList != null && position >= 0 && position < mList.size() ? mList.get(position) : null;
    }

    public void updateData(List<TravelItem> newList) {
        mList.clear();
        if (newList != null) {
            mList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        mContext = parent.getContext();
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_news, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TravelItem item = mList.get(position);
        
        holder.tvTitle.setText(item.getTitle());
        holder.tvDescription.setText(item.getDescription());
        holder.tvLocation.setText(item.getLocation());

        // Format view count with commas
        Long viewCount = item.getViewCount() != null ? item.getViewCount() : 0L;
        String formattedCount = NumberFormat.getNumberInstance(Locale.US).format(viewCount);
        holder.tvViewCount.setText(formattedCount);

        // Format price
        if (item.getPrice() != null && item.getPrice() > 0) {
            String formattedPrice = "¥" + NumberFormat.getNumberInstance(Locale.CHINA).format(item.getPrice());
            holder.tvPrice.setText(formattedPrice);
            holder.tvPrice.setVisibility(View.VISIBLE);
        } else {
            holder.tvPrice.setText("免费");
            holder.tvPrice.setVisibility(View.VISIBLE);
        }

        // Load image using Glide
        Glide.with(mContext)
                .load(item.getImageUrl())
                .centerCrop()
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.ivImage);

        // Add tags as chips
        holder.chipGroup.removeAllViews();
        if (item.getTags() != null) {
            for (String tag : item.getTags()) {
                Chip chip = new Chip(mContext);
                chip.setText(tag);
                chip.setClickable(false);
                chip.setCheckable(false);
                holder.chipGroup.addView(chip);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mList == null ? 0 : mList.size();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        mListener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(TravelItem item);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle;
        TextView tvDescription;
        TextView tvLocation;
        TextView tvViewCount;
        TextView tvPrice;
        ChipGroup chipGroup;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_image);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvLocation = itemView.findViewById(R.id.tv_location);
            tvViewCount = itemView.findViewById(R.id.tv_view_count);
            tvPrice = itemView.findViewById(R.id.tv_price);
            chipGroup = itemView.findViewById(R.id.chip_group);
        }
    }
}

package com.xhx.travel.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.xhx.travel.R;
import com.xhx.travel.bean.Reservation;

import java.util.ArrayList;
import java.util.List;

/**
 * 预约列表适配器
 */
public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ViewHolder> {
    private List<Reservation> mList;
    private Context mContext;
    private OnCancelClickListener mCancelListener;
    private OnItemClickListener mItemClickListener;

    public ReservationAdapter(List<Reservation> list) {
        mList = list != null ? list : new ArrayList<>();
    }

    public interface OnCancelClickListener {
        void onCancelClick(Reservation reservation, int position);
    }

    public interface OnItemClickListener {
        void onItemClick(Reservation reservation);
    }

    public void setOnCancelClickListener(OnCancelClickListener listener) {
        this.mCancelListener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.mItemClickListener = listener;
    }

    public void updateData(List<Reservation> newList) {
        mList.clear();
        if (newList != null) {
            mList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (mContext == null) {
            mContext = parent.getContext();
        }
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_reservation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation reservation = mList.get(position);
        
        if (reservation.getTravelItem() != null) {
            holder.tvTitle.setText(reservation.getTravelItem().getTitle());
            holder.tvLocation.setText(reservation.getTravelItem().getLocation());
            
            // 加载图片
            Glide.with(mContext)
                    .load(reservation.getTravelItem().getImageUrl())
                    .centerCrop()
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.ivImage);
        }
        
        holder.tvDate.setText("预约日期: " + reservation.getReservationDate());

        // 根据预约状态控制取消按钮的显示和文本
        String status = reservation.getStatus();
        if ("CANCELLED".equals(status)) {
            holder.btnCancel.setText("已取消");
            holder.btnCancel.setEnabled(false);
            holder.btnCancel.setAlpha(0.5f);
        } else if ("COMPLETED".equals(status)) {
            holder.btnCancel.setText("已完成");
            holder.btnCancel.setEnabled(false);
            holder.btnCancel.setAlpha(0.5f);
        } else {
            holder.btnCancel.setText("取消预约");
            holder.btnCancel.setEnabled(true);
            holder.btnCancel.setAlpha(1.0f);

            // 设置取消按钮点击事件
            holder.btnCancel.setOnClickListener(v -> {
                if (mCancelListener != null) {
                    mCancelListener.onCancelClick(reservation, position);
                }
            });
        }
        
        // 设置整个项目的点击事件
        holder.itemView.setOnClickListener(v -> {
            if (mItemClickListener != null) {
                mItemClickListener.onItemClick(reservation);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle;
        TextView tvLocation;
        TextView tvDate;
        Button btnCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_image);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvLocation = itemView.findViewById(R.id.tv_location);
            tvDate = itemView.findViewById(R.id.tv_date);
            btnCancel = itemView.findViewById(R.id.btn_cancel);
        }
    }
}

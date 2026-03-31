package com.example.aitravelplanner.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aitravelplanner.R;
import com.example.aitravelplanner.model.RouteItem;

import java.util.ArrayList;
import java.util.List;

public class RouteListAdapter extends RecyclerView.Adapter<RouteListAdapter.RouteViewHolder> {

    private Context context;
    private List<RouteItem> routeItems;
    private OnRouteItemClickListener onRouteItemClickListener;

    /**
     * 景点点击事件回调接口
     */
    public interface OnRouteItemClickListener {
        void onRouteItemClick(RouteItem item, int position);
    }

    public RouteListAdapter(Context context, List<RouteItem> routeItems) {
        this.context = context;
        this.routeItems = routeItems != null ? routeItems : new ArrayList<>();
    }

    /**
     * 设置景点点击事件监听器
     */
    public void setOnRouteItemClickListener(OnRouteItemClickListener listener) {
        this.onRouteItemClickListener = listener;
    }

    @NonNull
    @Override
    public RouteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_route_item, parent, false);
        return new RouteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RouteViewHolder holder, int position) {
        RouteItem item = routeItems.get(position);
        holder.tvNumber.setText(String.valueOf(position + 1));
        holder.tvName.setText(item.getName());
        holder.tvTime.setText(item.getTime());

        // 隐藏时长显示，只显示通勤时间
        holder.tvDuration.setVisibility(View.GONE);

        // 显示推荐理由
        String description = item.getDescription();
        if (description != null && !description.isEmpty()) {
            holder.tvDescription.setText(description);
            holder.tvDescription.setVisibility(View.VISIBLE);
        } else {
            holder.tvDescription.setVisibility(View.GONE);
        }

        // 显示通勤时间
        String commuteTimeStr = item.getFormattedCommuteTime();
        if (!commuteTimeStr.isEmpty() && !"起点".equals(commuteTimeStr)) {
            holder.tvCommuteTime.setText("距上站 " + commuteTimeStr);
            holder.tvCommuteTime.setVisibility(View.VISIBLE);
        } else if ("起点".equals(commuteTimeStr)) {
            holder.tvCommuteTime.setText("起点");
            holder.tvCommuteTime.setVisibility(View.VISIBLE);
        } else {
            holder.tvCommuteTime.setVisibility(View.GONE);
        }

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (onRouteItemClickListener != null) {
                onRouteItemClickListener.onRouteItemClick(item, position);
            }
        });

        // 设置点击效果
        holder.itemView.setClickable(true);
        holder.itemView.setFocusable(true);
    }

    @Override
    public int getItemCount() {
        return routeItems.size();
    }

    public void updateData(List<RouteItem> newItems) {
        routeItems.clear();
        if (newItems != null) {
            routeItems.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public static class RouteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber;
        TextView tvName;
        TextView tvTime;
        TextView tvDuration;
        TextView tvCommuteTime;
        TextView tvDescription;

        public RouteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tv_number);
            tvName = itemView.findViewById(R.id.tv_name);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvDuration = itemView.findViewById(R.id.tv_duration);
            tvCommuteTime = itemView.findViewById(R.id.tv_commute_time);
            tvDescription = itemView.findViewById(R.id.tv_description);
        }
    }
}

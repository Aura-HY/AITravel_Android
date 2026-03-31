package com.example.aitravelplanner.adapter;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aitravelplanner.R;
import com.example.aitravelplanner.model.ClockHistoryItem;

import java.util.ArrayList;
import java.util.List;

/**
 * 历史记录列表适配器
 */
public class HistoryRecordAdapter extends RecyclerView.Adapter<HistoryRecordAdapter.ViewHolder> {

    private Context context;
    private List<ClockHistoryItem> records = new ArrayList<>();
    private OnRecordClickListener recordClickListener;

    public interface OnRecordClickListener {
        void onRecordClick(ClockHistoryItem record, int position);
    }

    public HistoryRecordAdapter(Context context) {
        this.context = context;
    }

    public void setRecords(List<ClockHistoryItem> records) {
        this.records.clear();
        if (records != null) {
            this.records.addAll(records);
        }
        notifyDataSetChanged();
    }

    public void setOnRecordClickListener(OnRecordClickListener listener) {
        this.recordClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ClockHistoryItem record = records.get(position);

        // 设置时间和日期
        holder.tvTime.setText(record.getFormattedTime());
        holder.tvDate.setText(record.getFormattedDate());

        // 设置问题和回答
        holder.tvQuestion.setText(record.getQuestion());
        if (record.getAnswer() != null && !record.getAnswer().isEmpty()) {
            String answer = record.getAnswer();
            if (answer.length() > 50) {
                answer = answer.substring(0, 50) + "...";
            }
            holder.tvAnswer.setText(answer);
            holder.tvAnswer.setVisibility(View.VISIBLE);
        } else {
            holder.tvAnswer.setVisibility(View.GONE);
        }

        // 设置类型指示器和文字
        int typeColor;
        String typeText;
        switch (record.getType()) {
            case TRAVEL_PLAN:
                typeColor = context.getResources().getColor(R.color.primary);
                typeText = "旅游规划";
                break;
            case WEATHER_QUERY:
                typeColor = context.getResources().getColor(R.color.info);
                typeText = "天气查询";
                break;
            default:
                typeColor = context.getResources().getColor(R.color.secondary);
                typeText = "其他";
        }

        // 设置类型指示器颜色
        GradientDrawable indicator = (GradientDrawable) holder.viewTypeIndicator.getBackground();
        if (indicator != null) {
            indicator.setColor(typeColor);
        } else {
            holder.viewTypeIndicator.setBackgroundColor(typeColor);
        }
        holder.tvType.setText(typeText);

        // 设置目的地和天数标签
        if (record.getDestination() != null && !record.getDestination().isEmpty()) {
            holder.tvDestination.setText(record.getDestination());
            holder.tvDestination.setVisibility(View.VISIBLE);
        } else {
            holder.tvDestination.setVisibility(View.GONE);
        }

        // 从问题中提取天数（如果有）
        holder.tvDays.setVisibility(View.GONE);

        // 点击事件
        holder.cardView.setOnClickListener(v -> {
            if (recordClickListener != null) {
                recordClickListener.onRecordClick(record, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvTime;
        TextView tvDate;
        View viewTypeIndicator;
        TextView tvType;
        TextView tvQuestion;
        TextView tvAnswer;
        TextView tvDestination;
        TextView tvDays;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            tvTime = itemView.findViewById(R.id.tv_time);
            tvDate = itemView.findViewById(R.id.tv_date);
            viewTypeIndicator = itemView.findViewById(R.id.view_type_indicator);
            tvType = itemView.findViewById(R.id.tv_type);
            tvQuestion = itemView.findViewById(R.id.tv_question);
            tvAnswer = itemView.findViewById(R.id.tv_answer);
            tvDestination = itemView.findViewById(R.id.tv_destination);
            tvDays = itemView.findViewById(R.id.tv_days);
        }
    }
}

package com.example.aitravelplanner.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aitravelplanner.R;
import com.example.aitravelplanner.model.BusTicket;
import com.example.aitravelplanner.model.FlightTicket;
import com.example.aitravelplanner.model.Hotel;
import com.example.aitravelplanner.model.TrainTicket;

import java.util.ArrayList;
import java.util.List;

/**
 * 旅行服务搜索结果适配器
 */
public class ServiceResultAdapter extends RecyclerView.Adapter<ServiceResultAdapter.ResultViewHolder> {

    private List<?> items;
    private String itemType;

    public ServiceResultAdapter(List<?> items, String itemType) {
        this.items = items != null ? items : new ArrayList<>();
        this.itemType = itemType;
    }

    public static class ResultViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle, tvInfo, tvPrice;

        public ResultViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvSubtitle = itemView.findViewById(R.id.tv_subtitle);
            tvInfo = itemView.findViewById(R.id.tv_info);
            tvPrice = itemView.findViewById(R.id.tv_price);
        }
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_result, parent, false);
        return new ResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        Object item = items.get(position);

        if (item instanceof Hotel) {
            bindHotelViewHolder(holder, (Hotel) item);
        } else if (item instanceof TrainTicket) {
            bindTrainViewHolder(holder, (TrainTicket) item);
        } else if (item instanceof FlightTicket) {
            bindFlightViewHolder(holder, (FlightTicket) item);
        } else if (item instanceof BusTicket) {
            bindBusViewHolder(holder, (BusTicket) item);
        }
    }

    private void bindHotelViewHolder(ResultViewHolder holder, Hotel hotel) {
        holder.tvTitle.setText(hotel.getHotelName());
        holder.tvSubtitle.setText(hotel.getAddress());
        holder.tvInfo.setText(hotel.getStarRatingText() + " | 评分: " + hotel.getRating());
        holder.tvPrice.setText(hotel.getFormattedPriceRange());
    }

    private void bindTrainViewHolder(ResultViewHolder holder, TrainTicket ticket) {
        holder.tvTitle.setText(ticket.getTrainNo() + " " + ticket.getTrainTypeName());
        holder.tvSubtitle.setText(ticket.getDepartStation() + " -> " + ticket.getArriveStation());
        holder.tvInfo.setText(ticket.getDepartTime() + " - " + ticket.getArriveTime() +
                " | " + ticket.getFormattedDuration());
        holder.tvPrice.setText(ticket.getFormattedMinPrice());
    }

    private void bindFlightViewHolder(ResultViewHolder holder, FlightTicket ticket) {
        holder.tvTitle.setText(ticket.getFlightNo() + " " + ticket.getAirline());
        holder.tvSubtitle.setText(ticket.getDepartAirport() + " -> " + ticket.getArriveAirport());
        holder.tvInfo.setText(ticket.getDepartTime() + " - " + ticket.getArriveTime() +
                " | " + ticket.getFormattedDuration());
        holder.tvPrice.setText(ticket.getFormattedMinPrice());
    }

    private void bindBusViewHolder(ResultViewHolder holder, BusTicket ticket) {
        holder.tvTitle.setText(ticket.getBusNo() + " " + ticket.getBusTypeText());
        holder.tvSubtitle.setText(ticket.getDepartStation() + " -> " + ticket.getArriveStation());
        holder.tvInfo.setText(ticket.getDepartTime() + " | " + ticket.getFormattedDuration());
        holder.tvPrice.setText(ticket.getFormattedPrice());
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }
}

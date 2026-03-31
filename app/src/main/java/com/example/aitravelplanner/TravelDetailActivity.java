package com.example.aitravelplanner;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aitravelplanner.model.TravelPlan;
import com.example.aitravelplanner.model.WeatherData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TravelDetailActivity extends AppCompatActivity {

    private TextView tvDestination;
    private TextView tvWeatherInfo;
    private TextView tvLocalActivities;
    private TextView tvLocalCulture;
    private TextView tvWeatherAdvice;
    private TextView tvDailySchedule;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_travel_detail);

        initViews();
        loadData();
    }

    private void initViews() {
        tvDestination = findViewById(R.id.tv_destination);
        tvWeatherInfo = findViewById(R.id.tv_weather_info);
        tvLocalActivities = findViewById(R.id.tv_local_activities);
        tvLocalCulture = findViewById(R.id.tv_local_culture);
        tvWeatherAdvice = findViewById(R.id.tv_weather_advice);
        tvDailySchedule = findViewById(R.id.tv_daily_schedule);

        // 返回按钮
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void loadData() {
        // 从 Intent 获取数据
        String destination = getIntent().getStringExtra("destination");
        int days = getIntent().getIntExtra("days", 3);
        String localActivities = getIntent().getStringExtra("localActivities");
        String localCulture = getIntent().getStringExtra("localCulture");
        String weatherSummary = getIntent().getStringExtra("weatherSummary");
        String dailySchedule = getIntent().getStringExtra("dailySchedule");
        String weatherDetail = getIntent().getStringExtra("weatherDetail");

        // 设置目的地标题
        tvDestination.setText(destination + days + "日游攻略");

        // 设置天气信息
        if (weatherDetail != null && !weatherDetail.isEmpty()) {
            tvWeatherInfo.setText(weatherDetail);
            tvWeatherInfo.setVisibility(View.VISIBLE);
        } else {
            tvWeatherInfo.setVisibility(View.GONE);
        }

        // 设置当地活动
        if (localActivities != null && !localActivities.isEmpty()) {
            tvLocalActivities.setText(localActivities);
            findViewById(R.id.section_activities).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.section_activities).setVisibility(View.GONE);
        }

        // 设置风土人情
        if (localCulture != null && !localCulture.isEmpty()) {
            tvLocalCulture.setText(localCulture);
            findViewById(R.id.section_culture).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.section_culture).setVisibility(View.GONE);
        }

        // 设置天气建议
        if (weatherSummary != null && !weatherSummary.isEmpty()) {
            tvWeatherAdvice.setText(weatherSummary);
            findViewById(R.id.section_weather_advice).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.section_weather_advice).setVisibility(View.GONE);
        }

        // 设置每日行程
        if (dailySchedule != null && !dailySchedule.isEmpty()) {
            tvDailySchedule.setText(dailySchedule);
            findViewById(R.id.section_schedule).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.section_schedule).setVisibility(View.GONE);
        }
    }
}

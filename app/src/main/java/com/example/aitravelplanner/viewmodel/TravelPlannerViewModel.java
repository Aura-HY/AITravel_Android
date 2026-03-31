package com.example.aitravelplanner.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;

import com.example.aitravelplanner.api.LLMApiService;
import com.example.aitravelplanner.api.WeatherApiService;
import com.example.aitravelplanner.api.AMapApiService;
import com.example.aitravelplanner.model.TravelMode;
import com.example.aitravelplanner.model.WeatherData;
import com.example.aitravelplanner.model.RouteData;
import com.example.aitravelplanner.model.TravelPlan;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TravelPlannerViewModel extends AndroidViewModel {

    private LLMApiService llmApiService;
    private WeatherApiService weatherApiService;
    private AMapApiService aMapApiService;
    private ExecutorService executorService;

    public TravelPlannerViewModel(Application application) {
        super(application);
        llmApiService = new LLMApiService();
        weatherApiService = new WeatherApiService();
        weatherApiService.setContext(application.getApplicationContext());
        aMapApiService = new AMapApiService();
        executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * 生成旅游规划（默认驾车模式）
     * @param query 用户查询
     */
    public void generateTravelPlan(String query) {
        generateTravelPlan(query, TravelMode.DRIVING);
    }

    /**
     * 生成旅游规划
     * @param query 用户查询
     * @param travelMode 出行方式
     */
    public void generateTravelPlan(String query, TravelMode travelMode) {
        executorService.execute(() -> {
            try {
                // 1. 让大模型解析目的地
                String destination = llmApiService.parseDestination(query);

                // 2. 获取天气信息
                WeatherData weatherData = weatherApiService.getWeather(destination);

                // 3. 获取景点信息（传入用户原始输入）
                String attractions = llmApiService.getAttractions(query);

                // 4. 生成旅游规划（传入用户原始输入和出行方式）
                TravelPlan plan = llmApiService.generateTravelPlan(query, attractions, weatherData, travelMode);

                // 5. 规划路线
                RouteData routeData = aMapApiService.planRoute(plan.getAttractions());

                // 6. 保存规划结果
                saveTravelPlan(plan, routeData);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 保存旅游规划
     * @param plan 旅游规划
     * @param routeData 路线数据
     */
    private void saveTravelPlan(TravelPlan plan, RouteData routeData) {
        // 实际应用中应保存到本地数据库
        // 这里仅做模拟
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}

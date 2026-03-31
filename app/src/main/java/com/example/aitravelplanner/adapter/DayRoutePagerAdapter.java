package com.example.aitravelplanner.adapter;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.aitravelplanner.fragment.DayRouteFragment;
import com.example.aitravelplanner.model.RouteItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ViewPager2适配器 - 用于显示多日行程
 * 支持动态天数，根据用户输入的天数生成对应数量的页面
 */
public class DayRoutePagerAdapter extends FragmentStateAdapter {

    private int totalDays;
    private Map<Integer, List<RouteItem>> routeDataMap;
    private DayRouteFragment.OnRouteItemClickListener onRouteItemClickListener;

    /**
     * 构造函数
     * @param fragmentActivity FragmentActivity
     * @param totalDays 总天数
     * @param routeDataMap 路线数据映射 (day -> routeItems)
     */
    public DayRoutePagerAdapter(@NonNull FragmentActivity fragmentActivity, int totalDays, Map<Integer, List<RouteItem>> routeDataMap) {
        super(fragmentActivity);
        this.totalDays = totalDays;
        this.routeDataMap = routeDataMap;
    }

    /**
     * 设置总天数
     */
    public void setTotalDays(int totalDays) {
        this.totalDays = totalDays;
        notifyDataSetChanged();
    }

    /**
     * 设置路线数据
     */
    public void setRouteDataMap(Map<Integer, List<RouteItem>> routeDataMap) {
        this.routeDataMap = routeDataMap;
        notifyDataSetChanged();
    }

    /**
     * 更新指定天的路线数据
     */
    public void updateDayRoute(int day, List<RouteItem> routeItems) {
        if (routeDataMap != null) {
            routeDataMap.put(day, routeItems);
            // 通知更新
            notifyDataSetChanged();
        }
    }

    /**
     * 设置景点点击事件监听器
     */
    public void setOnRouteItemClickListener(DayRouteFragment.OnRouteItemClickListener listener) {
        this.onRouteItemClickListener = listener;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        int day = position + 1; // 位置0对应第1天
        List<RouteItem> routeItems = null;
        if (routeDataMap != null) {
            routeItems = routeDataMap.get(day);
        }
        if (routeItems == null) {
            routeItems = new ArrayList<>();
        }

        DayRouteFragment fragment = DayRouteFragment.newInstance(day, new ArrayList<>(routeItems));
        fragment.setOnRouteItemClickListener(onRouteItemClickListener);
        return fragment;
    }

    @Override
    public int getItemCount() {
        return Math.max(totalDays, 1); // 至少显示1页
    }

    /**
     * 获取指定位置的标题（用于TabLayout）
     */
    public String getPageTitle(int position) {
        return "第" + (position + 1) + "天";
    }
}

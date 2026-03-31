package com.example.aitravelplanner.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aitravelplanner.R;
import com.example.aitravelplanner.adapter.RouteListAdapter;
import com.example.aitravelplanner.model.RouteItem;

import java.util.ArrayList;
import java.util.List;

/**
 * 单日行程Fragment
 * 用于ViewPager2中显示每一天的行程路线
 */
public class DayRouteFragment extends Fragment {

    private static final String ARG_DAY = "day";
    private static final String ARG_ROUTE_ITEMS = "route_items";

    private RecyclerView rvRouteList;
    private TextView tvEmptyHint;
    private RouteListAdapter routeListAdapter;

    private int day;
    private List<RouteItem> routeItems;

    private OnRouteItemClickListener onRouteItemClickListener;

    /**
     * 景点点击事件回调接口
     */
    public interface OnRouteItemClickListener {
        void onRouteItemClick(RouteItem item, int position);
    }

    /**
     * 创建Fragment实例
     * @param day 天数
     * @param routeItems 路线数据
     * @return Fragment实例
     */
    public static DayRouteFragment newInstance(int day, ArrayList<RouteItem> routeItems) {
        DayRouteFragment fragment = new DayRouteFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_DAY, day);
        args.putSerializable(ARG_ROUTE_ITEMS, routeItems);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            day = getArguments().getInt(ARG_DAY, 1);
            routeItems = (List<RouteItem>) getArguments().getSerializable(ARG_ROUTE_ITEMS);
            if (routeItems == null) {
                routeItems = new ArrayList<>();
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_day_route, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvRouteList = view.findViewById(R.id.rv_route_list);
        tvEmptyHint = view.findViewById(R.id.tv_empty_hint);

        // 初始化适配器
        routeListAdapter = new RouteListAdapter(getContext(), routeItems);
        rvRouteList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvRouteList.setAdapter(routeListAdapter);

        // 设置点击事件
        routeListAdapter.setOnRouteItemClickListener((item, position) -> {
            if (onRouteItemClickListener != null) {
                onRouteItemClickListener.onRouteItemClick(item, position);
            }
        });

        // 显示空状态提示
        updateEmptyState();
    }

    /**
     * 设置景点点击事件监听器
     */
    public void setOnRouteItemClickListener(OnRouteItemClickListener listener) {
        this.onRouteItemClickListener = listener;
    }

    /**
     * 更新路线数据
     * @param newItems 新的路线数据
     */
    public void updateRouteItems(List<RouteItem> newItems) {
        if (routeItems == null) {
            routeItems = new ArrayList<>();
        } else {
            routeItems.clear();
        }
        if (newItems != null) {
            routeItems.addAll(newItems);
        }
        if (routeListAdapter != null) {
            routeListAdapter.updateData(routeItems);
        }
        updateEmptyState();
    }

    /**
     * 更新空状态显示
     */
    private void updateEmptyState() {
        if (tvEmptyHint != null && rvRouteList != null) {
            boolean isEmpty = routeItems == null || routeItems.isEmpty();
            tvEmptyHint.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvRouteList.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }

    /**
     * 获取当前天数
     */
    public int getDay() {
        return day;
    }

    /**
     * 获取当前路线数据
     */
    public List<RouteItem> getRouteItems() {
        return routeItems;
    }
}

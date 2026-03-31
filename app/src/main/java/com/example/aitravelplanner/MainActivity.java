package com.example.aitravelplanner;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.LocationSource;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.LatLngBounds;
import com.amap.api.maps.model.MarkerOptions;
import com.amap.api.maps.model.PolylineOptions;
import com.amap.api.maps.model.MyLocationStyle;
import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;
import com.example.aitravelplanner.adapter.DayRoutePagerAdapter;
import com.example.aitravelplanner.adapter.RouteListAdapter;
import com.example.aitravelplanner.api.AMapApiService;
import com.example.aitravelplanner.api.LLMApiService;
import com.example.aitravelplanner.api.WeatherApiService;
import com.example.aitravelplanner.data.local.entity.ConversationSession;
import com.example.aitravelplanner.fragment.DayRouteFragment;
import com.example.aitravelplanner.model.RouteItem;
import com.example.aitravelplanner.model.TravelMode;
import com.example.aitravelplanner.model.TravelPlan;
import com.example.aitravelplanner.model.WeatherData;
import com.example.aitravelplanner.service.DialogueService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity implements AMapLocationListener {

    private static final int REQUEST_LOCATION_PERMISSION = 1001;
    private static final LatLng DEFAULT_LOCATION = new LatLng(31.230416, 121.473701); // 上海（备用位置）
    private static final float DEFAULT_ZOOM = 12f;

    // UI 组件
    private ViewPager2 viewpagerRoutes;
    private TabLayout tabLayoutDays;
    private TextView tvRouteTitle;
    private TextView tvRouteDistance;
    private ImageButton btnWalking;
    private ImageButton btnBus;
    private ImageButton btnDriving;
    private Button btnDetail;
    private EditText etInput;
    private ImageButton btnSend;
    private ImageButton btnHistory;
    private ImageButton btnTravelService;
    private MapView mapView;
    private AMap aMap;

    // 适配器
    private DayRoutePagerAdapter dayRoutePagerAdapter;

    // 路线数据 - 使用Map支持动态天数
    private Map<Integer, List<RouteItem>> routeDataMap;
    private int currentSelectedDay = 1;
    
    // API 服务
    private LLMApiService llmApiService;
    private WeatherApiService weatherApiService;
    private AMapApiService aMapApiService;

    // 对话服务（多轮对话支持）
    private DialogueService dialogueService;
    
    // 当前出行方式
    private int currentTransportMode = 1; // 1: 步行, 2: 公交, 3: 驾车

    // 当前旅游规划
    private TravelPlan currentTravelPlan;

    // 记录上次的总天数，避免不必要的UI更新
    private int lastTotalDays = 0;

    // 后台线程池
    private ExecutorService executorService;

    // 是否正在计算通勤时间
    private boolean isCalculatingCommuteTime = false;
    
    // 是否已定位到用户位置
    private boolean hasLocatedToUser = false;

    // 用户当前城市（用于天气查询）
    private String currentCity = "上海"; // 默认上海

    // 高德定位客户端
    private AMapLocationClient locationClient;
    private AMapLocationClientOption locationOption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化 UI 组件
        initViews();

        // 初始化适配器
        initAdapters();

        // 初始化地图
        mapView.onCreate(savedInstanceState);
        initMap();

        // 初始化 API 服务
        initApiServices();

        // 初始化数据
        initData();

        // 初始化事件监听
        initListeners();

        // 检查权限
        checkLocationPermission();
    }

    private void initViews() {
        viewpagerRoutes = findViewById(R.id.viewpager_routes);
        tabLayoutDays = findViewById(R.id.tab_layout_days);
        tvRouteTitle = findViewById(R.id.tv_route_title);
        tvRouteDistance = findViewById(R.id.tv_route_distance);
        btnWalking = findViewById(R.id.btn_walking);
        btnBus = findViewById(R.id.btn_bus);
        btnDriving = findViewById(R.id.btn_driving);
        btnDetail = findViewById(R.id.btn_detail);
        etInput = findViewById(R.id.et_input);
        btnSend = findViewById(R.id.btn_send);
        btnHistory = findViewById(R.id.btn_history);
        btnTravelService = findViewById(R.id.btn_travel_service);
        mapView = findViewById(R.id.map_view);
    }

    private void initMap() {
        // 设置隐私合规（地图SDK）
        com.amap.api.maps.MapsInitializer.updatePrivacyShow(this, true, true);
        com.amap.api.maps.MapsInitializer.updatePrivacyAgree(this, true);
        
        if (aMap == null) {
            aMap = mapView.getMap();
            
            // 配置定位蓝点样式
            MyLocationStyle myLocationStyle = new MyLocationStyle();
            // 设置定位蓝点的图标样式（不自动移动地图中心）
            myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATION_ROTATE_NO_CENTER);
            // 设置定位蓝点图标
            myLocationStyle.strokeColor(android.graphics.Color.argb(100, 0, 150, 255));
            myLocationStyle.radiusFillColor(android.graphics.Color.argb(50, 0, 150, 255));
            myLocationStyle.strokeWidth(2);
            // 设置定位蓝点的样式
            aMap.setMyLocationStyle(myLocationStyle);
            
            // 开启定位功能（显示蓝点）
            aMap.setMyLocationEnabled(true);
            
            // 设置地图缩放级别
            aMap.getUiSettings().setZoomControlsEnabled(true);
            // 设置地图旋转手势
            aMap.getUiSettings().setRotateGesturesEnabled(true);
            // 设置地图倾斜手势
            aMap.getUiSettings().setTiltGesturesEnabled(true);
            
            // 初始显示默认位置（上海），等待定位成功后移动到用户位置
            aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_LOCATION, DEFAULT_ZOOM));
            
            Log.d("MainActivity", "地图初始化成功，正在启动定位服务...");
        }
        
        // 初始化高德定位客户端
        initLocationClient();
    }
    
    /**
     * 初始化高德定位客户端
     */
    private void initLocationClient() {
        try {
            // 设置定位参数
            locationOption = new AMapLocationClientOption();
            // 设置定位模式为高精度模式（GPS + 网络）
            locationOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
            // 设置定位间隔（仅单次定位）
            locationOption.setOnceLocation(true);
            // 设置是否返回地址信息
            locationOption.setNeedAddress(true);
            // 设置定位超时时间
            locationOption.setHttpTimeOut(20000);
            // 设置定位超时返回默认位置
            locationOption.setLocationCacheEnable(false);
            
            // 初始化定位客户端
            locationClient = new AMapLocationClient(getApplicationContext());
            locationClient.setLocationOption(locationOption);
            locationClient.setLocationListener(this);
            
            // 开始定位
            locationClient.startLocation();
            Log.d("MainActivity", "定位服务已启动");
            
            // 设置超时回调：如果3秒内没有定位成功，使用模拟定位
            new android.os.Handler().postDelayed(() -> {
                if (!hasLocatedToUser) {
                    Log.w("MainActivity", "定位超时，使用模拟定位");
                    useMockLocation();
                }
            }, 3000);
            
        } catch (Exception e) {
            Log.e("MainActivity", "定位服务初始化失败: " + e.getMessage(), e);
            // 初始化失败时使用模拟定位
            useMockLocation();
        }
    }

    private void initData() {
        // 初始化路线数据Map
        routeDataMap = new HashMap<>();

        // 初始化适配器（默认显示3天）
        dayRoutePagerAdapter = new DayRoutePagerAdapter(this, 3, routeDataMap);
        viewpagerRoutes.setAdapter(dayRoutePagerAdapter);

        // 设置TabLayout与ViewPager2联动
        new TabLayoutMediator(tabLayoutDays, viewpagerRoutes,
                (tab, position) -> tab.setText("第" + (position + 1) + "天")
        ).attach();

        // 设置页面切换监听
        viewpagerRoutes.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                currentSelectedDay = position + 1;
                // 更新地图显示
                List<RouteItem> routeItems = getRouteItemsForDay(currentSelectedDay);
                drawRouteOnMap(routeItems);
                updateRouteTitle(currentSelectedDay);
                Log.d("MainActivity", "切换到第" + currentSelectedDay + "天");
            }
        });

        // 设置景点点击事件
        dayRoutePagerAdapter.setOnRouteItemClickListener((item, position) -> {
            Log.d("MainActivity", "景点被点击: " + item.getName() + ", 位置: (" + item.getLatitude() + ", " + item.getLongitude() + ")");
            animateToAttraction(item);
        });

        // 显示提示信息
        showRouteHint("请输入旅游需求", "例如：上海三日游");
    }

    private void initAdapters() {
        // ViewPager2适配器已在initData()中初始化
        // 景点点击事件已在initData()中设置
    }
    
    private void initApiServices() {
        // 初始化智谱 AI API 服务
        llmApiService = new LLMApiService();
        // 初始化高德地图 API 服务
        aMapApiService = new AMapApiService();
        // 设置地理编码服务
        llmApiService.setAMapApiService(aMapApiService);
        // 初始化天气 API 服务
        weatherApiService = new WeatherApiService();
        weatherApiService.setContext(getApplicationContext());
        // 初始化对话服务（多轮对话支持）
        dialogueService = new DialogueService(getApplicationContext(), llmApiService, weatherApiService);
        // 初始化线程池
        executorService = Executors.newSingleThreadExecutor();
    }

    private void initListeners() {
        // 出行方式按钮
        btnWalking.setOnClickListener(v -> {
            currentTransportMode = 1;
            updateTransportButtons(1);
            Log.d("MainActivity", "步行路线");
            // 根据当前选中的天数更新路线
            updateRouteByTransportMode();
        });

        btnBus.setOnClickListener(v -> {
            currentTransportMode = 2;
            updateTransportButtons(2);
            Log.d("MainActivity", "公交路线");
            // 根据当前选中的天数更新路线
            updateRouteByTransportMode();
        });

        btnDriving.setOnClickListener(v -> {
            currentTransportMode = 3;
            updateTransportButtons(3);
            Log.d("MainActivity", "驾车路线");
            // 根据当前选中的天数更新路线
            updateRouteByTransportMode();
        });

        // 查看详情按钮
        btnDetail.setOnClickListener(v -> {
            Log.d("MainActivity", "查看详情");
            openTravelDetail();
        });

        // 发送按钮
        btnSend.setOnClickListener(v -> {
            String query = etInput.getText().toString().trim();
            if (!query.isEmpty()) {
                Log.d("MainActivity", "发送查询: " + query);
                processUserQuery(query);
                etInput.setText("");
            }
        });

        // 历史记录按钮
        btnHistory.setOnClickListener(v -> {
            Log.d("MainActivity", "打开历史记录");
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // 旅行服务按钮
        btnTravelService.setOnClickListener(v -> {
            Log.d("MainActivity", "打开旅行服务");
            Intent intent = new Intent(MainActivity.this, TravelServiceActivity.class);
            startActivity(intent);
        });
    }

    /**
     * 处理用户查询（根据意图分发）
     * 支持多轮对话和信息补全追问
     * @param query 用户输入
     */
    private void processUserQuery(String query) {
        // 显示加载状态
        tvRouteTitle.setText("正在处理...");
        tvRouteDistance.setText("请稍候");

        // 使用对话服务处理（支持多轮对话）
        new Thread(() -> {
            try {
                dialogueService.processUserInput(query, new DialogueService.DialogueCallback() {
                    @Override
                    public void onQuestion(String question) {
                        // 需要追问缺失信息
                        runOnUiThread(() -> {
                            tvRouteTitle.setText("需要更多信息");
                            tvRouteDistance.setText(question);
                            Log.d("MainActivity", "追问: " + question);
                        });
                    }

                    @Override
                    public void onWeatherResult(String city, String result) {
                        // 天气查询结果
                        runOnUiThread(() -> {
                            // 清空路线数据
                            routeDataMap.clear();
                            updateViewPagerData(1);

                            // 显示天气信息
                            tvRouteTitle.setText(city + "天气");
                            tvRouteDistance.setText(result);

                            // 清空地图
                            if (aMap != null) {
                                aMap.clear();
                            }

                            Log.d("MainActivity", "天气查询完成: " + result);
                        });
                    }

                    @Override
                    public void onTravelPlanStart(String destination) {
                        // 【安全校验】确保目的地有效
                        if (destination == null || destination.trim().isEmpty() || "null".equalsIgnoreCase(destination)) {
                            Log.w("MainActivity", "onTravelPlanStart: 目的地无效，不应触发规划");
                            runOnUiThread(() -> {
                                tvRouteTitle.setText("需要更多信息");
                                tvRouteDistance.setText("请告诉我您想去哪里旅游？");
                            });
                            return;
                        }

                        // 信息已完整，开始生成旅游规划
                        runOnUiThread(() -> {
                            tvRouteTitle.setText("开始规划行程");
                            tvRouteDistance.setText("目的地: " + destination);
                        });

                        // 获取当前会话中的所有信息
                        ConversationSession session = dialogueService.getCurrentSession();
                        if (session != null) {
                            // 构建完整的查询（包含预算信息）
                            StringBuilder fullQuery = new StringBuilder();
                            fullQuery.append(destination);
                            if (session.getDays() != null && session.getDays() > 0) {
                                fullQuery.append(session.getDays()).append("日游");
                            }
                            // 添加预算信息到查询中
                            if (session.getBudget() != null && session.getBudget() > 0) {
                                fullQuery.append(" 预算").append(session.getBudget());
                            }
                            generateTravelPlan(fullQuery.toString());
                        } else {
                            generateTravelPlan(destination);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            tvRouteTitle.setText("处理失败");
                            tvRouteDistance.setText(error);
                        });
                    }
                });

            } catch (Exception e) {
                Log.e("MainActivity", "对话处理失败: " + e.getMessage());
                runOnUiThread(() -> {
                    tvRouteTitle.setText("处理失败");
                    tvRouteDistance.setText("请重试");
                });
            }
        }).start();
    }

    /**
     * 处理天气查询
     * @param query 用户查询
     */
    private void handleWeatherQuery(String query) {
        new Thread(() -> {
            try {
                // 解析用户想查询的城市（如果用户没有指定城市，则使用当前位置）
                String targetCity = parseCityFromQuery(query);
                if (targetCity == null || targetCity.isEmpty()) {
                    targetCity = currentCity;
                }

                Log.d("MainActivity", "查询城市天气: " + targetCity);
                final String city = targetCity;

                // 获取实时天气数据
                WeatherData weatherData = weatherApiService.getCurrentWeather(targetCity);

                // 生成自然语言回复
                String response = llmApiService.generateWeatherResponse(city, weatherData);

                // 更新UI
                runOnUiThread(() -> {
                    // 清空路线数据
                    routeDataMap.clear();
                    updateViewPagerData(1);

                    // 显示天气信息
                    tvRouteTitle.setText(city + "天气");
                    tvRouteDistance.setText(response);

                    // 清空地图
                    if (aMap != null) {
                        aMap.clear();
                    }

                    Log.d("MainActivity", "天气查询完成: " + response);
                });

            } catch (Exception e) {
                Log.e("MainActivity", "天气查询失败: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    tvRouteTitle.setText("天气查询失败");
                    tvRouteDistance.setText("错误: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * 从用户查询中解析城市名称
     * @param query 用户查询
     * @return 城市名称，如果未指定则返回null
     */
    private String parseCityFromQuery(String query) {
        // 扩展城市/地区列表（包含热门旅游目的地和景点所在城市）
        String[] cities = {
            // 直辖市
            "北京", "上海", "天津", "重庆",
            // 省会及重点城市
            "广州", "深圳", "成都", "杭州", "武汉", "西安", "南京", "苏州",
            "长沙", "青岛", "大连", "厦门", "昆明", "三亚", "海口", "福州", "济南",
            "哈尔滨", "长春", "沈阳", "石家庄", "太原", "呼和浩特", "郑州", "合肥",
            "南昌", "南宁", "贵阳", "兰州", "西宁", "银川", "乌鲁木齐", "拉萨",
            // 热门旅游目的地
            "九寨沟", "张家界", "桂林", "丽江", "大理", "香格里拉", "西双版纳",
            "黄山", "泰山", "峨眉山", "庐山", "华山", "武夷山", "千岛湖",
            "三亚", "亚龙湾", "天涯海角", "博鳌", "文昌", "琼海", "万宁",
            "敦煌", "嘉峪关", "吐鲁番", "喀什", "伊犁", "阿勒泰",
            "延安", "咸阳", "宝鸡", "渭南", "汉中",
            "洛阳", "开封", "安阳", "南阳", "信阳",
            "苏州", "无锡", "常州", "扬州", "镇江", "徐州", "连云港", "南通", "盐城",
            "绍兴", "宁波", "温州", "台州", "金华", "嘉兴", "湖州", "舟山",
            "泉州", "漳州", "宁德", "莆田", "龙岩", "三明", "南平",
            "珠海", "汕头", "佛山", "东莞", "惠州", "中山", "江门", "肇庆",
            "茂名", "湛江", "阳江", "清远", "韶关", "梅州", "潮州", "揭阳", "河源", "云浮",
            "烟台", "威海", "日照", "潍坊", "淄博", "临沂", "济宁", "泰安", "德州",
            "鞍山", "抚顺", "丹东", "锦州", "营口", "盘锦", "葫芦岛",
            "吉林", "延吉", "通化", "白山", "松原", "白城",
            "齐齐哈尔", "牡丹江", "佳木斯", "大庆", "伊春", "鸡西", "鹤岗",
            "包头", "赤峰", "鄂尔多斯", "呼伦贝尔",
            "大同", "临汾", "运城", "晋中", "长治", "晋城", "朔州",
            "承德", "秦皇岛", "唐山", "廊坊", "保定", "邯郸", "邢台", "张家口", "沧州", "衡水",
            "宜昌", "襄阳", "荆州", "十堰", "恩施", "神农架", "黄冈", "孝感", "咸宁",
            "株洲", "湘潭", "衡阳", "岳阳", "常德", "邵阳", "郴州", "永州", "怀化", "娄底", "湘西",
            "九江", "赣州", "景德镇", "上饶", "宜春", "吉安", "抚州", "萍乡", "新余", "鹰潭",
            "绵阳", "德阳", "乐山", "宜宾", "泸州", "南充", "自贡", "达州", "广元", "遂宁", "眉山", "雅安", "资阳", "攀枝花", "广安", "内江",
            "遵义", "六盘水", "安顺", "毕节", "铜仁", "黔东南", "黔南", "黔西南",
            "柳州", "北海", "梧州", "钦州", "防城港", "玉林", "百色", "贺州", "河池", "来宾", "崇左",
            "大理州", "红河", "曲靖", "玉溪", "保山", "昭通", "普洱", "临沧", "怒江", "迪庆", "德宏", "楚雄", "文山"
        };

        for (String city : cities) {
            if (query.contains(city)) {
                return city;
            }
        }

        // 如果用户说"当地"、"这里"、"本地"，返回当前城市
        if (query.contains("当地") || query.contains("这里") || query.contains("本地")) {
            return null; // 返回null表示使用当前城市
        }

        // 如果没有匹配到任何城市，尝试使用LLM解析
        try {
            String result = llmApiService.parseDestination(query);
            // 检查结果是否有效（不是默认值）
            if (result != null && !result.isEmpty() && 
                !result.equals("上海") && !result.equals("未知")) {
                Log.d("MainActivity", "LLM解析城市: " + result);
                return result;
            }
        } catch (Exception e) {
            Log.e("MainActivity", "LLM解析城市失败: " + e.getMessage());
        }

        return null;
    }

    private void showRouteHint(String title, String subtitle) {
        tvRouteTitle.setText(title);
        tvRouteDistance.setText(subtitle);
    }

    /**
     * 更新路线标题
     */
    private void updateRouteTitle(int day) {
        List<RouteItem> items = getRouteItemsForDay(day);
        String title = "第" + day + "天路线规划 - " + getTransportModeName();
        String subtitle = "共" + items.size() + "个景点";
        tvRouteTitle.setText(title);
        tvRouteDistance.setText(subtitle);
    }

    private void updateTransportButtons(int activeTransport) {
        // 重置所有按钮样式
        btnWalking.setBackgroundResource(R.drawable.bg_transport_button);
        btnWalking.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
        btnBus.setBackgroundResource(R.drawable.bg_transport_button);
        btnBus.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
        btnDriving.setBackgroundResource(R.drawable.bg_transport_button);
        btnDriving.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));

        // 设置激活按钮样式
        switch (activeTransport) {
            case 1:
                btnWalking.setBackgroundResource(R.drawable.bg_transport_button_active);
                btnWalking.setColorFilter(ContextCompat.getColor(this, R.color.primary));
                break;
            case 2:
                btnBus.setBackgroundResource(R.drawable.bg_transport_button_active);
                btnBus.setColorFilter(ContextCompat.getColor(this, R.color.primary));
                break;
            case 3:
                btnDriving.setBackgroundResource(R.drawable.bg_transport_button_active);
                btnDriving.setColorFilter(ContextCompat.getColor(this, R.color.primary));
                break;
        }
    }

    private void drawRouteOnMap(List<RouteItem> routeItems) {
        if (aMap == null) return;

        // 清空地图上的标记和路线
        aMap.clear();

        if (routeItems.isEmpty()) return;

        // 添加标记
        List<LatLng> routePoints = new ArrayList<>();
        for (int i = 0; i < routeItems.size(); i++) {
            RouteItem item = routeItems.get(i);
            
            // 使用 RouteItem 中的真实坐标
            if (item.hasValidLocation()) {
                LatLng location = new LatLng(item.getLatitude(), item.getLongitude());
                routePoints.add(location);
                
                // 根据出行方式设置不同的标记颜色
                float markerHue = com.amap.api.maps.model.BitmapDescriptorFactory.HUE_BLUE;
                switch (currentTransportMode) {
                    case 1: // 步行
                        markerHue = com.amap.api.maps.model.BitmapDescriptorFactory.HUE_GREEN;
                        break;
                    case 2: // 公交
                        markerHue = com.amap.api.maps.model.BitmapDescriptorFactory.HUE_BLUE;
                        break;
                    case 3: // 驾车
                        markerHue = com.amap.api.maps.model.BitmapDescriptorFactory.HUE_YELLOW;
                        break;
                }
                
                aMap.addMarker(new MarkerOptions()
                        .position(location)
                        .title(item.getName())
                        .snippet(item.getTime())
                        .icon(com.amap.api.maps.model.BitmapDescriptorFactory.defaultMarker(markerHue)));
            }
        }

        // 绘制路线
        if (routePoints.size() > 1) {
            PolylineOptions polylineOptions = new PolylineOptions();
            polylineOptions.width(8);
            
            // 根据出行方式设置不同的路线颜色
            int lineColor = ContextCompat.getColor(this, R.color.primary);
            switch (currentTransportMode) {
                case 1: // 步行
                    lineColor = ContextCompat.getColor(this, R.color.map_route_walking);
                    break;
                case 2: // 公交
                    lineColor = ContextCompat.getColor(this, R.color.map_route_bus);
                    break;
                case 3: // 驾车
                    lineColor = ContextCompat.getColor(this, R.color.map_route_driving);
                    break;
            }
            
            polylineOptions.color(lineColor);
            polylineOptions.addAll(routePoints);
            
            aMap.addPolyline(polylineOptions);
            
            // 调整地图视角，显示整个路线
            LatLngBounds.Builder builder = new LatLngBounds.Builder();
            for (LatLng point : routePoints) {
                builder.include(point);
            }
            aMap.moveCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));
        } else if (routePoints.size() == 1) {
            // 只有一个景点时，移动到该景点
            aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(routePoints.get(0), 15));
        }
    }

    /**
     * 动画移动到选中的景点
     * @param item 景点项
     */
    private void animateToAttraction(RouteItem item) {
        if (aMap == null) {
            Log.w("MainActivity", "地图对象为空，无法定位");
            return;
        }
        
        if (!item.hasValidLocation()) {
            Log.w("MainActivity", "景点坐标无效，无法定位: " + item.getName());
            return;
        }
        
        LatLng location = new LatLng(item.getLatitude(), item.getLongitude());
        Log.d("MainActivity", "移动地图到景点: " + item.getName() + " (" + item.getLatitude() + ", " + item.getLongitude() + ")");
        
        // 使用动画平滑移动到景点位置
        aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 16), 800, null);
        
        // 显示景点信息窗口
        // 查找并显示该景点的 Marker
        java.util.List<com.amap.api.maps.model.Marker> markers = aMap.getMapScreenMarkers();
        for (com.amap.api.maps.model.Marker marker : markers) {
            if (item.getName().equals(marker.getTitle())) {
                marker.showInfoWindow();
                break;
            }
        }
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION);
        }
    }
    
    /**
     * 生成旅游规划
     * @param query 用户查询
     */
    private void generateTravelPlan(String query) {
        // 显示加载状态
        tvRouteTitle.setText("正在生成旅游规划...");
        tvRouteDistance.setText("请稍候");

        // 异步生成旅游规划
        new Thread(() -> {
            try {
                Log.d("MainActivity", "开始生成旅游规划: " + query);

                // 让大模型解析目的地
                String destination = llmApiService.parseDestination(query);
                Log.d("MainActivity", "解析目的地: " + destination);

                // 【关键校验】如果目的地为空，停止执行并追问用户
                if (destination == null || destination.trim().isEmpty() || "null".equalsIgnoreCase(destination)) {
                    Log.w("MainActivity", "目的地解析失败，触发追问机制");
                    runOnUiThread(() -> {
                        tvRouteTitle.setText("需要更多信息");
                        tvRouteDistance.setText("请告诉我您想去哪里旅游？比如：北京、上海、九寨沟...");
                        // 清空路线数据
                        routeDataMap.clear();
                        updateViewPagerData(1);
                        // 清空地图
                        if (aMap != null) {
                            aMap.clear();
                        }
                    });
                    return; // 终止执行，不继续后续流程
                }

                // 获取天气数据
                WeatherData weatherData = weatherApiService.getWeather(destination);
                Log.d("MainActivity", "获取天气数据完成");

                // 获取景点推荐（传入用户原始输入和预算）
                Log.d("MainActivity", "开始获取景点推荐");
                int budget = llmApiService.extractBudget(query);
                Log.d("MainActivity", "用户预算: " + (budget > 0 ? budget + "元" : "未指定"));
                String attractions = llmApiService.getAttractions(query, budget);
                Log.d("MainActivity", "获取景点推荐成功: " + attractions);

                // 生成旅游规划（传入用户原始输入）
                Log.d("MainActivity", "开始生成旅游规划");
                TravelPlan plan = llmApiService.generateTravelPlan(query, attractions, weatherData);
                currentTravelPlan = plan;
                Log.d("MainActivity", "生成旅游规划成功");

                // 更新UI - 使用单一runOnUiThread并添加延迟，避免缓冲区溢出
                runOnUiThread(() -> {
                    try {
                        // 步骤1: 更新路线数据
                        updateRouteDataFromPlan(plan);
                        Log.d("MainActivity", "更新路线数据完成");

                        // 步骤2: 更新ViewPager数据
                        int totalDays = plan.getDays();
                        updateViewPagerData(totalDays);

                        // 步骤3: 设置标题信息
                        StringBuilder infoBuilder = new StringBuilder();
                        infoBuilder.append(plan.getDestination()).append(totalDays).append("日游规划");
                        if (plan.getWeatherSummary() != null && !plan.getWeatherSummary().isEmpty()) {
                            infoBuilder.append(" | 天气: ").append(plan.getWeatherSummary().split("\n")[0]);
                        }
                        tvRouteTitle.setText(infoBuilder.toString());

                        // 步骤4: 设置详细信息
                        StringBuilder detailBuilder = new StringBuilder();

                        // 显示预算和费用信息
                        int planBudget = plan.getBudget();
                        int estimatedCost = plan.getEstimatedTotalCost();
                        if (planBudget > 0) {
                            detailBuilder.append("【预算】").append(planBudget).append("元");
                            if (estimatedCost > 0) {
                                detailBuilder.append(" 预估门票: ").append(estimatedCost).append("元");
                            }
                            detailBuilder.append(" | ");
                        }

                        if (plan.getLocalActivities() != null && !plan.getLocalActivities().isEmpty()) {
                            detailBuilder.append("【活动】").append(plan.getLocalActivities().split("\n")[0]);
                        }
                        if (plan.getLocalCulture() != null && !plan.getLocalCulture().isEmpty()) {
                            String culture = plan.getLocalCulture().split("\n")[0];
                            if (detailBuilder.length() > 0 && !detailBuilder.toString().endsWith(" | ")) {
                                detailBuilder.append(" ");
                            }
                            detailBuilder.append("【风土】").append(culture);
                        }
                        tvRouteDistance.setText(detailBuilder.toString());

                        Log.d("MainActivity", "旅游规划生成成功 - 预算: " + planBudget + "元, 预估门票: " + estimatedCost + "元");

                        // 步骤5: 延迟执行地图绘制，让UI线程有时间处理
                        viewpagerRoutes.postDelayed(() -> {
                            try {
                                // 显示第一天路线
                                viewpagerRoutes.setCurrentItem(0, false);
                                updateRouteTitle(1);
                                Log.d("MainActivity", "显示第一天路线完成");

                                // 绘制地图路线
                                drawRouteOnMap(getRouteItemsForDay(1));
                                Log.d("MainActivity", "地图路线绘制完成");
                            } catch (Exception e) {
                                Log.e("MainActivity", "地图绘制失败: " + e.getMessage());
                            }
                        }, 100); // 延迟100ms
                    } catch (Exception e) {
                        Log.e("MainActivity", "更新UI失败: " + e.getMessage());
                        e.printStackTrace();
                        tvRouteTitle.setText("更新UI失败");
                        tvRouteDistance.setText("请重试");
                    }
                });
            } catch (Exception e) {
                Log.e("MainActivity", "生成旅游规划失败: " + e.getMessage());
                e.printStackTrace();
                runOnUiThread(() -> {
                    tvRouteTitle.setText("生成旅游规划失败");
                    tvRouteDistance.setText("错误: " + e.getMessage());
                });
            }
        }).start();
    }
    
    /**
     * 打开旅游攻略详情页
     */
    private void openTravelDetail() {
        if (currentTravelPlan == null) {
            Log.w("MainActivity", "当前没有旅游规划数据");
            return;
        }
        
        Intent intent = new Intent(this, TravelDetailActivity.class);
        intent.putExtra("destination", currentTravelPlan.getDestination());
        intent.putExtra("days", currentTravelPlan.getDays());
        intent.putExtra("localActivities", currentTravelPlan.getLocalActivities());
        intent.putExtra("localCulture", currentTravelPlan.getLocalCulture());
        intent.putExtra("weatherSummary", currentTravelPlan.getWeatherSummary());
        intent.putExtra("dailySchedule", currentTravelPlan.getDailyScheduleText());
        intent.putExtra("weatherDetail", currentTravelPlan.getWeatherDetailText());
        
        startActivity(intent);
        Log.d("MainActivity", "打开详情页");
    }
    
    /**
     * 从旅游规划更新路线数据
     * @param plan 旅游规划
     */
    private void updateRouteDataFromPlan(TravelPlan plan) {
        // 清空旧数据
        routeDataMap.clear();

        for (TravelPlan.DayPlan dayPlan : plan.getDayPlans()) {
            int day = dayPlan.getDay();
            List<TravelPlan.Attraction> attractions = dayPlan.getAttractions();
            List<RouteItem> dayRouteItems = new ArrayList<>();

            // 每天的起始时间为 9:00
            int currentMinutes = 9 * 60; // 转换为分钟，9:00 = 540分钟
            final int PLAY_DURATION = 120; // 游玩时长固定2小时

            for (int i = 0; i < attractions.size(); i++) {
                TravelPlan.Attraction attraction = attractions.get(i);

                // 根据通勤时间和游玩时长计算时间范围
                String time;
                int commuteTime = attraction.getCommuteTime();

                if (i == 0) {
                    // 第一个景点从 9:00 开始
                    currentMinutes = 9 * 60;
                } else if (commuteTime > 0) {
                    // 加上通勤时间
                    currentMinutes += commuteTime;
                }

                // 计算结束时间
                int startMinutes = currentMinutes;
                int endMinutes = startMinutes + PLAY_DURATION;

                // 格式化时间字符串
                time = formatTimeRange(startMinutes, endMinutes);

                // 更新当前时间点为结束时间，供下一个景点使用
                currentMinutes = endMinutes;

                // 创建 RouteItem 并传递真实坐标、通勤时间和门票价格
                RouteItem routeItem = new RouteItem(
                        day,
                        attraction.getName(),
                        time,
                        2.0, // 固定游玩时长2小时
                        attraction.getLatitude(),
                        attraction.getLongitude(),
                        attraction.getCommuteTime(),
                        attraction.getDescription(), // 传递推荐理由
                        attraction.getTicketPrice() // 传递门票价格
                );

                dayRouteItems.add(routeItem);
            }

            // 存储到Map中
            routeDataMap.put(day, dayRouteItems);
        }
    }

    /**
     * 更新ViewPager数据
     * @param totalDays 总天数
     */
    private void updateViewPagerData(int totalDays) {
        // 更新适配器数据
        if (dayRoutePagerAdapter != null) {
            dayRoutePagerAdapter.setTotalDays(totalDays);
            dayRoutePagerAdapter.setRouteDataMap(routeDataMap);
        }

        // 只在天数变化时才更新TabLayout，避免不必要的UI操作
        if (totalDays == lastTotalDays && tabLayoutDays.getTabCount() == totalDays) {
            // 天数未变化，只需刷新数据，无需重建tabs
            return;
        }
        lastTotalDays = totalDays;

        // 先移除TabLayoutMediator关联（避免重复attach）
        TabLayoutMediator oldMediator = (TabLayoutMediator) tabLayoutDays.getTag();
        if (oldMediator != null) {
            oldMediator.detach();
            tabLayoutDays.setTag(null);
        }

        // 暂停TabLayout的布局更新，批量操作完成后再恢复
        tabLayoutDays.removeAllTabs();

        // 批量添加标签（使用setSelected(false)避免触发选择事件）
        for (int i = 0; i < totalDays; i++) {
            TabLayout.Tab tab = tabLayoutDays.newTab();
            tab.setText("第" + (i + 1) + "天");
            tabLayoutDays.addTab(tab, i == 0); // 只有第一个设为选中
        }

        // 关联TabLayout和ViewPager2，并保存mediator引用
        TabLayoutMediator mediator = new TabLayoutMediator(tabLayoutDays, viewpagerRoutes,
                (tab, position) -> tab.setText("第" + (position + 1) + "天")
        );
        mediator.attach();
        tabLayoutDays.setTag(mediator); // 保存引用以便后续detach
    }

    /**
     * 格式化时间范围
     * @param startMinutes 开始时间（分钟数）
     * @param endMinutes 结束时间（分钟数）
     * @return 格式化后的时间字符串，如 "9:00-11:00"
     */
    private String formatTimeRange(int startMinutes, int endMinutes) {
        int startHour = startMinutes / 60;
        int startMin = startMinutes % 60;
        int endHour = endMinutes / 60;
        int endMin = endMinutes % 60;

        // 处理跨天情况（超过24小时则减去24小时）
        if (startHour >= 24) startHour -= 24;
        if (endHour >= 24) endHour -= 24;

        return String.format("%d:%02d-%d:%02d", startHour, startMin, endHour, endMin);
    }

    /**
     * 更新 RouteItem 的时间范围（当通勤时间变化时调用）
     */
    private void updateRouteItemsTimeRange() {
        if (currentTravelPlan == null) return;

        for (TravelPlan.DayPlan dayPlan : currentTravelPlan.getDayPlans()) {
            int day = dayPlan.getDay();
            List<RouteItem> routeItems = getRouteItemsForDay(day);

            // 每天的起始时间为 9:00
            int currentMinutes = 9 * 60;
            final int PLAY_DURATION = 120; // 游玩时长固定2小时

            for (int i = 0; i < routeItems.size(); i++) {
                RouteItem item = routeItems.get(i);
                int commuteTime = item.getCommuteTime();

                if (i > 0 && commuteTime > 0) {
                    // 加上通勤时间
                    currentMinutes += commuteTime;
                }

                // 计算结束时间
                int startMinutes = currentMinutes;
                int endMinutes = startMinutes + PLAY_DURATION;

                // 格式化时间字符串并更新
                item.setTime(formatTimeRange(startMinutes, endMinutes));

                // 更新当前时间点为结束时间
                currentMinutes = endMinutes;
            }
        }
    }
    
    /**
     * 根据出行方式更新路线（异步计算通勤时间）
     */
    private void updateRouteByTransportMode() {
        // 防止重复点击
        if (isCalculatingCommuteTime) {
            Log.d("MainActivity", "正在计算通勤时间，请稍候...");
            return;
        }

        // 如果没有旅游规划数据，只更新显示
        if (currentTravelPlan == null) {
            int activeDay = getActiveDay();
            updateRouteDisplay(activeDay);
            return;
        }

        // 显示加载状态
        isCalculatingCommuteTime = true;
        tvRouteTitle.setText("正在计算" + getTransportModeName() + "时间...");

        // 异步计算通勤时间
        executorService.execute(() -> {
            try {
                TravelMode travelMode = getTravelModeFromInt(currentTransportMode);
                String city = currentTravelPlan.getDestination();

                // 计算所有景点的通勤时间
                List<TravelPlan.Attraction> allAttractions = currentTravelPlan.getAttractions();
                aMapApiService.calculateCommuteTimes(allAttractions, travelMode, city);

                // 更新 RouteItem 的通勤时间
                updateRouteItemsCommuteTime();

                // 回到主线程更新 UI
                runOnUiThread(() -> {
                    isCalculatingCommuteTime = false;
                    int activeDay = getActiveDay();
                    updateRouteDisplay(activeDay);
                    drawRouteOnMap(getRouteItemsForDay(activeDay));
                    Log.d("MainActivity", getTransportModeName() + "通勤时间计算完成");
                });
            } catch (Exception e) {
                Log.e("MainActivity", "计算通勤时间失败: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    isCalculatingCommuteTime = false;
                    Toast.makeText(MainActivity.this, "计算通勤时间失败，请重试", Toast.LENGTH_SHORT).show();
                    int activeDay = getActiveDay();
                    updateRouteDisplay(activeDay);
                });
            }
        });
    }

    /**
     * 更新 RouteItem 的通勤时间（从 Attraction 同步到 RouteItem）
     */
    private void updateRouteItemsCommuteTime() {
        if (currentTravelPlan == null) return;

        List<TravelPlan.Attraction> attractions = currentTravelPlan.getAttractions();
        int attractionIndex = 0;

        // 更新每一天的 RouteItem
        for (TravelPlan.DayPlan dayPlan : currentTravelPlan.getDayPlans()) {
            List<TravelPlan.Attraction> dayAttractions = dayPlan.getAttractions();
            List<RouteItem> routeItems = getRouteItemsForDay(dayPlan.getDay());

            for (int i = 0; i < routeItems.size() && attractionIndex < attractions.size(); i++) {
                RouteItem item = routeItems.get(i);
                TravelPlan.Attraction attraction = attractions.get(attractionIndex);
                item.setCommuteTime(attraction.getCommuteTime());
                attractionIndex++;
            }
        }

        // 通勤时间更新后，重新计算时间范围
        updateRouteItemsTimeRange();
    }

    /**
     * 获取指定天数的 RouteItem 列表
     */
    private List<RouteItem> getRouteItemsForDay(int day) {
        List<RouteItem> items = routeDataMap.get(day);
        return items != null ? items : new ArrayList<>();
    }

    /**
     * 更新路线显示
     */
    private void updateRouteDisplay(int day) {
        List<RouteItem> items = getRouteItemsForDay(day);
        updateRouteTitle(day);

        // 更新ViewPager中当前页面的数据
        if (dayRoutePagerAdapter != null) {
            dayRoutePagerAdapter.updateDayRoute(day, items);
        }
    }

    /**
     * 将整数出行方式转换为 TravelMode 枚举
     */
    private TravelMode getTravelModeFromInt(int mode) {
        switch (mode) {
            case 1:
                return TravelMode.WALKING;
            case 2:
                return TravelMode.TRANSIT;
            case 3:
                return TravelMode.DRIVING;
            default:
                return TravelMode.DRIVING;
        }
    }
    
    /**
     * 获取当前选中的天数
     * @return 当前选中的天数
     */
    private int getActiveDay() {
        return currentSelectedDay;
    }
    
    /**
     * 获取出行方式名称
     * @return 出行方式名称
     */
    private String getTransportModeName() {
        switch (currentTransportMode) {
            case 1:
                return "步行";
            case 2:
                return "公交";
            case 3:
                return "驾车";
            default:
                return "步行";
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 权限 granted，定位会自动开始
                Log.d("MainActivity", "定位权限已授权");
            } else {
                // 权限 denied，保持默认位置
                Log.w("MainActivity", "定位权限被拒绝，使用默认位置");
            }
        }
    }

    /**
     * 定位结果回调
     * 实现自 AMapLocationListener 接口
     */
    @Override
    public void onLocationChanged(AMapLocation location) {
        if (location == null) {
            Log.w("MainActivity", "定位结果为空，使用模拟定位");
            useMockLocation();
            return;
        }

        if (location.getErrorCode() != 0) {
            Log.e("MainActivity", "定位失败: " + location.getErrorCode() + " - " + location.getErrorInfo());
            // 定位失败时使用模拟定位
            useMockLocation();
            return;
        }

        double latitude = location.getLatitude();
        double longitude = location.getLongitude();
        String city = location.getCity();
        String address = location.getAddress();

        Log.d("MainActivity", "定位成功: (" + latitude + ", " + longitude + ") 城市: " + city);
        Log.d("MainActivity", "地址: " + address);

        // 保存当前城市（用于天气查询）
        if (city != null && !city.isEmpty()) {
            currentCity = city.replace("市", ""); // 去掉"市"后缀
            Log.d("MainActivity", "当前城市: " + currentCity);
        }

        // 只在首次定位成功时移动地图到用户位置
        if (!hasLocatedToUser && latitude != 0 && longitude != 0) {
            hasLocatedToUser = true;

            LatLng userLocation = new LatLng(latitude, longitude);
            // 使用动画平滑移动到用户位置
            aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLocation, DEFAULT_ZOOM), 1000, new AMap.CancelableCallback() {
                @Override
                public void onFinish() {
                    Log.d("MainActivity", "地图已移动到用户当前位置");
                }

                @Override
                public void onCancel() {
                    Log.d("MainActivity", "地图移动被取消");
                }
            });
        }
    }
    
    /**
     * 使用模拟定位（当真实定位失败时）
     */
    private void useMockLocation() {
        if (hasLocatedToUser) {
            return; // 已经定位过，不再重复
        }
        
        // 使用默认位置（上海）作为模拟定位
        double latitude = DEFAULT_LOCATION.latitude;
        double longitude = DEFAULT_LOCATION.longitude;
        
        Log.d("MainActivity", "使用模拟定位: (" + latitude + ", " + longitude + ")");
        hasLocatedToUser = true;
        
        LatLng location = new LatLng(latitude, longitude);
        aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, DEFAULT_ZOOM), 1000, new AMap.CancelableCallback() {
            @Override
            public void onFinish() {
                Log.d("MainActivity", "地图已移动到模拟位置");
            }
            
            @Override
            public void onCancel() {
                Log.d("MainActivity", "地图移动被取消");
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
        
        // 销毁定位客户端
        if (locationClient != null) {
            locationClient.stopLocation();
            locationClient.onDestroy();
            locationClient = null;
        }

        // 关闭线程池
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
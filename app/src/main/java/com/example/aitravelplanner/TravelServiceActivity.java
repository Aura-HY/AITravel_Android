package com.example.aitravelplanner;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aitravelplanner.adapter.ServiceResultAdapter;
import com.example.aitravelplanner.api.TongchengApiService;
import com.example.aitravelplanner.model.BusTicket;
import com.example.aitravelplanner.model.FlightTicket;
import com.example.aitravelplanner.model.Hotel;
import com.example.aitravelplanner.model.TrainTicket;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 旅行服务页面
 * 提供酒店预订、火车票、机票、汽车票查询服务
 */
public class TravelServiceActivity extends AppCompatActivity {

    private static final String TAG = "TravelServiceActivity";

    // 服务类型常量
    public static final String SERVICE_HOTEL = "hotel";
    public static final String SERVICE_TRAIN = "train";
    public static final String SERVICE_FLIGHT = "flight";
    public static final String SERVICE_BUS = "bus";

    // UI组件
    private Toolbar toolbar;
    private LinearLayout btnHotel, btnTrain, btnFlight, btnBus;
    private TextView tvSearchTitle;
    private TextInputLayout tilDepart, tilCity, tilKeyword, tilArrive, tilDateStart, tilDateEnd;
    private TextInputEditText etDepart, etCity, etKeyword, etArrive, etDateStart, etDateEnd;
    private MaterialButton btnSearch;
    private RecyclerView rvResults;
    private LinearLayout emptyState;
    private ProgressBar progressBar;

    // 服务
    private TongchengApiService apiService;
    private ExecutorService executorService;
    private Handler mainHandler;

    // 当前选中的服务类型
    private String currentServiceType = SERVICE_HOTEL;

    // 选中的日期
    private Calendar startDate = Calendar.getInstance();
    private Calendar endDate = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_travel_service);

        initViews();
        initServices();
        initListeners();
        setupDatePicker();
        setDefaultDates();
        updateSearchForm();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        btnHotel = findViewById(R.id.btn_hotel);
        btnTrain = findViewById(R.id.btn_train);
        btnFlight = findViewById(R.id.btn_flight);
        btnBus = findViewById(R.id.btn_bus);
        tvSearchTitle = findViewById(R.id.tv_search_title);
        tilDepart = findViewById(R.id.til_depart);
        tilCity = findViewById(R.id.til_city);
        tilKeyword = findViewById(R.id.til_keyword);
        tilArrive = findViewById(R.id.til_arrive);
        tilDateStart = findViewById(R.id.til_date_start);
        tilDateEnd = findViewById(R.id.til_date_end);
        etDepart = findViewById(R.id.et_depart);
        etCity = findViewById(R.id.et_city);
        etKeyword = findViewById(R.id.et_keyword);
        etArrive = findViewById(R.id.et_arrive);
        etDateStart = findViewById(R.id.et_date_start);
        etDateEnd = findViewById(R.id.et_date_end);
        btnSearch = findViewById(R.id.btn_search);
        rvResults = findViewById(R.id.rv_results);
        emptyState = findViewById(R.id.empty_state);
        progressBar = findViewById(R.id.progress_bar);

        // 设置Toolbar
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        // 设置RecyclerView
        rvResults.setLayoutManager(new LinearLayoutManager(this));
    }

    private void initServices() {
        apiService = new TongchengApiService();
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    private void initListeners() {
        // 服务类型选择
        btnHotel.setOnClickListener(v -> {
            currentServiceType = SERVICE_HOTEL;
            updateSearchForm();
            clearResults();
        });

        btnTrain.setOnClickListener(v -> {
            currentServiceType = SERVICE_TRAIN;
            updateSearchForm();
            clearResults();
        });

        btnFlight.setOnClickListener(v -> {
            currentServiceType = SERVICE_FLIGHT;
            updateSearchForm();
            clearResults();
        });

        btnBus.setOnClickListener(v -> {
            currentServiceType = SERVICE_BUS;
            updateSearchForm();
            clearResults();
        });

        // 搜索按钮
        btnSearch.setOnClickListener(v -> performSearch());
    }

    /**
     * 设置日期选择器
     */
    private void setupDatePicker() {
        etDateStart.setOnClickListener(v -> showDatePicker(true));
        etDateEnd.setOnClickListener(v -> showDatePicker(false));
    }

    /**
     * 设置默认日期
     */
    private void setDefaultDates() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // 入住/出发日期：今天
        etDateStart.setText(sdf.format(new Date()));

        // 离店/返程日期：明天
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        etDateEnd.setText(sdf.format(tomorrow.getTime()));
    }

    /**
     * 显示日期选择器
     */
    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = isStartDate ? startDate : endDate;

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);

                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    String dateStr = sdf.format(selected.getTime());

                    if (isStartDate) {
                        startDate = selected;
                        etDateStart.setText(dateStr);
                        // 确保结束日期不早于开始日期
                        if (endDate.before(startDate)) {
                            endDate = (Calendar) startDate.clone();
                            endDate.add(Calendar.DAY_OF_MONTH, 1);
                            etDateEnd.setText(sdf.format(endDate.getTime()));
                        }
                    } else {
                        endDate = selected;
                        etDateEnd.setText(dateStr);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // 设置最小日期为今天
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    /**
     * 更新搜索表单
     */
    private void updateSearchForm() {
        // 重置所有字段可见性
        tilDepart.setVisibility(View.GONE);
        tilCity.setVisibility(View.GONE);
        tilKeyword.setVisibility(View.GONE);
        tilArrive.setVisibility(View.GONE);

        // 根据服务类型显示对应字段
        switch (currentServiceType) {
            case SERVICE_HOTEL:
                tvSearchTitle.setText("酒店搜索");
                tilCity.setVisibility(View.VISIBLE);
                tilKeyword.setVisibility(View.VISIBLE);
                tilDateStart.setHint("入住日期");
                tilDateEnd.setHint("离店日期");
                tilDateEnd.setVisibility(View.VISIBLE);
                break;

            case SERVICE_TRAIN:
                tvSearchTitle.setText("火车票查询");
                tilDepart.setVisibility(View.VISIBLE);
                tilArrive.setVisibility(View.VISIBLE);
                tilDateStart.setHint("出发日期");
                tilDateEnd.setVisibility(View.GONE);
                break;

            case SERVICE_FLIGHT:
                tvSearchTitle.setText("机票查询");
                tilDepart.setVisibility(View.VISIBLE);
                tilArrive.setVisibility(View.VISIBLE);
                tilDateStart.setHint("出发日期");
                tilDateEnd.setVisibility(View.GONE);
                break;

            case SERVICE_BUS:
                tvSearchTitle.setText("汽车票查询");
                tilDepart.setVisibility(View.VISIBLE);
                tilArrive.setVisibility(View.VISIBLE);
                tilDateStart.setHint("出发日期");
                tilDateEnd.setVisibility(View.GONE);
                break;
        }

        // 更新服务类型图标高亮
        updateServiceButtonHighlight();
    }

    /**
     * 更新服务按钮高亮状态
     */
    private void updateServiceButtonHighlight() {
        // 重置所有按钮背景
        btnHotel.setSelected(SERVICE_HOTEL.equals(currentServiceType));
        btnTrain.setSelected(SERVICE_TRAIN.equals(currentServiceType));
        btnFlight.setSelected(SERVICE_FLIGHT.equals(currentServiceType));
        btnBus.setSelected(SERVICE_BUS.equals(currentServiceType));
    }

    /**
     * 执行搜索
     */
    private void performSearch() {
        String dateStart = etDateStart.getText().toString().trim();
        String dateEnd = etDateEnd.getText().toString().trim();

        if (dateStart.isEmpty()) {
            Toast.makeText(this, "请选择日期", Toast.LENGTH_SHORT).show();
            return;
        }

        // 显示加载状态
        showLoading();

        executorService.execute(() -> {
            try {
                switch (currentServiceType) {
                    case SERVICE_HOTEL:
                        searchHotels(dateStart, dateEnd);
                        break;
                    case SERVICE_TRAIN:
                        searchTrains(dateStart);
                        break;
                    case SERVICE_FLIGHT:
                        searchFlights(dateStart);
                        break;
                    case SERVICE_BUS:
                        searchBus(dateStart);
                        break;
                }
            } catch (IOException e) {
                Log.e(TAG, "搜索失败: " + e.getMessage());
                mainHandler.post(() -> {
                    hideLoading();
                    Toast.makeText(this, "搜索失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void searchHotels(String checkIn, String checkOut) throws IOException {
        String city = etCity.getText().toString().trim();
        String keyword = etKeyword.getText().toString().trim();

        if (city.isEmpty()) {
            mainHandler.post(() -> {
                hideLoading();
                Toast.makeText(this, "请输入城市", Toast.LENGTH_SHORT).show();
            });
            return;
        }

        List<Hotel> hotels = apiService.searchHotels(city, keyword, checkIn, checkOut, 1, 20);

        mainHandler.post(() -> {
            hideLoading();
            displayHotelResults(hotels);
        });
    }

    private void searchTrains(String date) throws IOException {
        String depart = etDepart.getText().toString().trim();
        String arrive = etArrive.getText().toString().trim();

        if (depart.isEmpty() || arrive.isEmpty()) {
            mainHandler.post(() -> {
                hideLoading();
                Toast.makeText(this, "请输入出发和到达城市", Toast.LENGTH_SHORT).show();
            });
            return;
        }

        List<TrainTicket> tickets = apiService.searchTrainTickets(depart, arrive, date);

        mainHandler.post(() -> {
            hideLoading();
            displayTrainResults(tickets);
        });
    }

    private void searchFlights(String date) throws IOException {
        String depart = etDepart.getText().toString().trim();
        String arrive = etArrive.getText().toString().trim();

        if (depart.isEmpty() || arrive.isEmpty()) {
            mainHandler.post(() -> {
                hideLoading();
                Toast.makeText(this, "请输入出发和到达城市", Toast.LENGTH_SHORT).show();
            });
            return;
        }

        List<FlightTicket> tickets = apiService.searchFlights(depart, arrive, date);

        mainHandler.post(() -> {
            hideLoading();
            displayFlightResults(tickets);
        });
    }

    private void searchBus(String date) throws IOException {
        String depart = etDepart.getText().toString().trim();
        String arrive = etArrive.getText().toString().trim();

        if (depart.isEmpty() || arrive.isEmpty()) {
            mainHandler.post(() -> {
                hideLoading();
                Toast.makeText(this, "请输入出发和到达城市", Toast.LENGTH_SHORT).show();
            });
            return;
        }

        List<BusTicket> tickets = apiService.searchBusTickets(depart, arrive, date);

        mainHandler.post(() -> {
            hideLoading();
            displayBusResults(tickets);
        });
    }

    private void displayHotelResults(List<Hotel> hotels) {
        if (hotels == null || hotels.isEmpty()) {
            showEmptyState();
            return;
        }

        emptyState.setVisibility(View.GONE);
        rvResults.setVisibility(View.VISIBLE);

        ServiceResultAdapter adapter = new ServiceResultAdapter(hotels, "hotel");
        rvResults.setAdapter(adapter);
    }

    private void displayTrainResults(List<TrainTicket> tickets) {
        if (tickets == null || tickets.isEmpty()) {
            showEmptyState();
            return;
        }

        emptyState.setVisibility(View.GONE);
        rvResults.setVisibility(View.VISIBLE);

        ServiceResultAdapter adapter = new ServiceResultAdapter(tickets, "train");
        rvResults.setAdapter(adapter);
    }

    private void displayFlightResults(List<FlightTicket> tickets) {
        if (tickets == null || tickets.isEmpty()) {
            showEmptyState();
            return;
        }

        emptyState.setVisibility(View.GONE);
        rvResults.setVisibility(View.VISIBLE);

        ServiceResultAdapter adapter = new ServiceResultAdapter(tickets, "flight");
        rvResults.setAdapter(adapter);
    }

    private void displayBusResults(List<BusTicket> tickets) {
        if (tickets == null || tickets.isEmpty()) {
            showEmptyState();
            return;
        }

        emptyState.setVisibility(View.GONE);
        rvResults.setVisibility(View.VISIBLE);

        ServiceResultAdapter adapter = new ServiceResultAdapter(tickets, "bus");
        rvResults.setAdapter(adapter);
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        rvResults.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
    }

    private void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }

    private void showEmptyState() {
        emptyState.setVisibility(View.VISIBLE);
        rvResults.setVisibility(View.GONE);
    }

    private void clearResults() {
        rvResults.setAdapter(null);
        emptyState.setVisibility(View.VISIBLE);
        rvResults.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}

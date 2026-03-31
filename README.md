# AI旅游规划助手

一款基于人工智能的 Android 智能旅游规划应用，支持自然语言交互、智能行程规划、天气查询、酒店预订及票务服务。

## 项目简介

AI旅游规划助手是一款集成了多种大语言模型（LLM）和地图服务的智能旅游应用。用户可以通过自然语言对话的方式进行旅游规划，系统会自动识别用户意图、提取关键信息，并生成详细的行程安排。同时集成了天气查询、酒店预订、火车票/机票/汽车票查询等实用功能。

## 技术栈

### 移动端技术

| 类别 | 技术/框架 | 版本 | 说明 |
|------|-----------|------|------|
| **开发语言** | Java | 11 | 主要开发语言 |
| **最低 SDK** | Android SDK | 26 (Android 8.0) | 最低支持版本 |
| **目标 SDK** | Android SDK | 34 (Android 14) | 目标版本 |
| **构建工具** | Gradle | 8.11.0 | 项目构建管理 |
| **UI 组件库** | AndroidX AppCompat | 1.6.1 | 兼容性组件库 |
| **Material Design** | Google Material | 1.11.0 | Material Design 组件 |
| **布局管理** | ConstraintLayout | 2.1.4 | 约束布局 |
| **列表组件** | RecyclerView | 1.3.2 | 高效列表展示 |
| **卡片组件** | CardView | 1.0.0 | 卡片式布局 |

### 架构组件

| 类别 | 技术/框架 | 版本 | 说明 |
|------|-----------|------|------|
| **生命周期管理** | Lifecycle ViewModel | 2.7.0 | MVVM 架构支持 |
| **数据观察** | LiveData | 2.7.0 | 响应式数据更新 |
| **分页组件** | ViewPager2 | [To be confirmed] | 日程分页展示 |

### 网络与数据

| 类别 | 技术/框架 | 版本 | 说明 |
|------|-----------|------|------|
| **网络请求** | OkHttp | 4.10.0 | HTTP 客户端 |
| **JSON 解析** | Gson | 2.10.1 | JSON 序列化/反序列化 |
| **本地数据库** | Room | 2.6.1 | SQLite ORM 框架 |
| **加密算法** | BouncyCastle | 1.77 | Ed25519 签名支持 |

### 第三方服务 SDK

| 服务类别 | SDK | 版本 | 说明 |
|----------|-----|------|------|
| **地图服务** | 高德地图 3D SDK | 9.2.0 | 地图展示与交互 |
| **定位服务** | 高德定位 SDK | 5.5.1 | GPS/网络定位 |
| **搜索服务** | 高德搜索 SDK | 9.2.0 | POI 搜索、地理编码 |

### AI 大模型服务

| 服务商 | API | 模型 | 说明 |
|--------|-----|------|------|
| **讯飞星火** | WebSocket API | Spark Ultra-32K | 主力大语言模型，支持 32K 上下文 |
| **智谱 AI** | OpenAI 兼容 API | GLM-4-Flash | 备用大语言模型 |

### 天气服务

| 服务商 | API | 认证方式 | 说明 |
|--------|-----|----------|------|
| **和风天气** | REST API | API Key / JWT | 主力天气数据源 |
| **OpenWeather** | REST API | API Key | 备用天气数据源 |

### 旅行服务

| 服务商 | API | 说明 |
|--------|-----|------|
| **同程旅行** | REST API | 酒店预订、火车票、机票、汽车票 |

## 功能列表

### 核心功能

#### 1. 智能对话交互
- **自然语言理解**：支持中文自然语言输入，自动识别用户意图
- **多轮对话**：支持上下文关联的多轮对话，逐步收集规划所需信息
- **意图识别**：自动区分天气查询、旅游规划等不同意图类型
- **信息提取**：从用户输入中自动提取目的地、天数、预算、出行日期等关键信息
- **节假日识别**：支持识别"劳动节"、"国庆节"等节假日，自动推断假期天数

#### 2. 智能行程规划
- **AI 生成行程**：基于大语言模型生成每日详细行程安排
- **景点推荐**：根据目的地和天数智能推荐热门景点
- **路线规划**：自动计算景点之间的通勤时间和路线
- **预算估算**：根据用户预算智能推荐景点，估算门票费用和总花费
- **多日行程**：支持任意天数的多日行程规划
- **交通方式支持**：支持自驾、步行、公交等多种出行方式

#### 3. 地图服务
- **景点定位**：在地图上展示所有规划景点位置
- **路线可视化**：绘制景点之间的推荐路线
- **实时定位**：支持 GPS 和网络定位
- **地理编码**：地址名称与经纬度坐标互转
- **POI 搜索**：搜索周边兴趣点

#### 4. 天气查询
- **实时天气**：查询指定城市的实时天气状况
- **天气预报**：获取未来几天的天气预报
- **穿衣建议**：根据气温和天气状况提供穿衣建议
- **出行建议**：提供是否适合出行的建议

#### 5. 旅行预订服务（同程旅行 API）
- **酒店预订**
  - 按城市、关键词搜索酒店
  - 查看酒店详情、评分、价格
  - 支持按星级、价格筛选
- **火车票查询**
  - 查询普通火车票（T/K/Z 次列车）
  - 查询高铁/动车票（G/D/C 次）
  - 显示余票信息和票价
- **机票查询**
  - 查询国内航班信息
  - 支持经济舱、商务舱、头等舱选择
  - 显示航班时刻和价格
- **汽车票查询**
  - 查询长途汽车票
  - 显示发车时间和站点信息

### 数据管理

#### 6. 会话历史
- **对话记录持久化**：使用 Room 数据库存储对话历史
- **会话管理**：支持创建、恢复、删除会话
- **历史记录查看**：查看历史规划记录

#### 7. 状态管理
- **对话状态机**：类似 LangGraph 的状态流转机制
- **信息收集确认**：逐步确认用户输入的关键信息
- **上下文保持**：多轮对话中保持上下文一致性

## 项目结构

```
app/src/main/java/com/example/aitravelplanner/
├── adapter/                    # 适配器层
│   ├── ChatHistoryAdapter.java       # 聊天消息适配器
│   ├── DayRoutePagerAdapter.java     # 日程分页适配器
│   ├── HistoryRecordAdapter.java     # 历史记录适配器
│   ├── RouteListAdapter.java         # 路线列表适配器
│   └── ServiceResultAdapter.java     # 服务结果适配器
├── api/                        # API 服务层
│   ├── AMapApiService.java           # 高德地图 API 服务
│   ├── LLMApiService.java            # 大语言模型 API 服务
│   ├── SparkApiService.java          # 讯飞星火 API 服务
│   ├── TongchengApiService.java      # 同程旅行 API 服务
│   └── WeatherApiService.java        # 天气 API 服务
├── config/                     # 配置层
│   ├── ApiConfig.java                # API 配置管理
│   └── secrets/                      # 密钥文件目录
├── data/                       # 数据层
│   ├── local/
│   │   ├── dao/                      # 数据访问对象
│   │   │   ├── ConversationMessageDao.java
│   │   │   └── ConversationSessionDao.java
│   │   └── entity/                   # 数据实体
│   │       ├── ConversationMessage.java
│   │       └── ConversationSession.java
│   ├── local/
│   │   └── AppDatabase.java          # Room 数据库
│   └── repository/
│       └── ConversationRepository.java # 数据仓库
├── fragment/                   # Fragment 层
│   └── DayRouteFragment.java         # 日程路线 Fragment
├── model/                      # 数据模型层
│   ├── BusTicket.java                # 汽车票模型
│   ├── ChatMessage.java              # 聊天消息模型
│   ├── ClockHistoryItem.java         # 历史记录项模型
│   ├── FlightTicket.java             # 机票模型
│   ├── Hotel.java                    # 酒店模型
│   ├── RouteData.java                # 路线数据模型
│   ├── RouteItem.java                # 路线项模型
│   ├── TrainTicket.java              # 火车票模型
│   ├── TravelMode.java               # 出行方式枚举
│   ├── TravelPlan.java               # 旅游计划模型
│   └── WeatherData.java              # 天气数据模型
├── service/                    # 服务层
│   ├── DialogueService.java          # 对话服务
│   ├── LocationService.java          # 定位服务
│   └── SessionStateManager.java      # 会话状态管理
├── viewmodel/                  # ViewModel 层
│   └── TravelPlannerViewModel.java   # 旅游规划 ViewModel
├── widget/                     # 自定义控件
│   └── ClockHistoryView.java         # 历史记录视图
├── HistoryActivity.java              # 历史记录页面
├── MainActivity.java                 # 主页面
├── TravelDetailActivity.java         # 行程详情页面
└── TravelServiceActivity.java        # 旅行服务页面
```

## 安装与运行指南

### 环境要求
- Android Studio Hedgehog 或更高版本
- JDK 11 或更高版本
- Android SDK 34
- Gradle 8.x

### 配置步骤

1. **克隆项目**
   ```bash
   git clone [项目地址]
   cd aitravelplanner
   ```

2. **配置 API 密钥**
   
   编辑 `app/src/main/java/com/example/aitravelplanner/config/ApiConfig.java`，填入以下 API 密钥：
   
   - 讯飞星火 API：`SPARK_APP_ID`、`SPARK_API_KEY`、`SPARK_API_SECRET`
   - 智谱 AI API：`OPENAI_API_KEY`
   - 和风天气 API：`QWEATHER_API_KEY`
   - 高德地图 API：`AMAP_API_KEY`（已在 AndroidManifest.xml 中配置）
   - 同程旅行 API：`TONGCHENG_APP_ID`、`TONGCHENG_APP_SECRET`

3. **配置高德地图 Key**
   
   在 `app/src/main/AndroidManifest.xml` 中已配置，如需更换：
   ```xml
   <meta-data
       android:name="com.amap.api.v2.apikey"
       android:value="您的高德地图Key" />
   ```

4. **编译运行**
   ```bash
   ./gradlew assembleDebug
   ```
   
   或在 Android Studio 中直接运行项目。

### 权限说明

应用需要以下权限：
- `INTERNET` - 网络访问
- `ACCESS_NETWORK_STATE` - 网络状态
- `ACCESS_FINE_LOCATION` - 精确定位
- `ACCESS_COARSE_LOCATION` - 粗略定位
- `ACCESS_BACKGROUND_LOCATION` - 后台定位
- `READ_EXTERNAL_STORAGE` - 读取存储
- `WRITE_EXTERNAL_STORAGE` - 写入存储
- `ACCESS_WIFI_STATE` - WiFi 状态
- `CHANGE_WIFI_STATE` - 修改 WiFi 状态

## API 接口概览

### LLMApiService
- `detectIntent(userInput)` - 检测用户意图
- `extractStructuredInfo(userInput, history)` - 提取结构化信息
- `generateTravelPlan(destination, days, ...)` - 生成旅游规划
- `generateWeatherResponse(city, weatherData)` - 生成天气回复

### WeatherApiService
- `getWeather(city)` - 获取天气信息
- `getCurrentWeather(city)` - 获取实时天气

### AMapApiService
- `geocode(address, city)` - 地理编码
- `getRoute(origin, destination, mode)` - 路线规划

### TongchengApiService
- `searchHotels(city, keyword, ...)` - 搜索酒店
- `searchTrainTickets(from, to, date)` - 搜索火车票
- `searchHighSpeedTrains(from, to, date)` - 搜索高铁票
- `searchFlights(from, to, date)` - 搜索机票
- `searchBusTickets(from, to, date)` - 搜索汽车票

## 数据模型

### TravelPlan
- `destination` - 目的地
- `days` - 天数
- `dayPlans` - 每日行程列表
- `budget` - 用户预算
- `estimatedTotalCost` - 预估总花费
- `weatherData` - 天气数据

### ConversationSession
- `sessionId` - 会话 ID
- `destination` - 目的地
- `days` - 天数
- `travelMode` - 出行方式
- `startDate` - 开始日期
- `budget` - 预算
- `currentStage` - 当前阶段

## 注意事项

1. **API 配额限制**：各 API 服务均有调用频率限制，请注意合理使用
2. **密钥安全**：生产环境请将敏感密钥存储在安全位置，如使用 BuildConfig 或 secure properties
3. **网络依赖**：大部分功能需要网络连接才能正常使用
4. **定位权限**：Android 10+ 需要在运行时请求后台定位权限

## 版本历史

### v1.0
- 初始版本发布
- 支持智能对话规划
- 集成地图和天气服务
- 支持酒店和票务查询

## 许可证

- 仅作为学习使用，请勿用于商业用途，产生任何法律纠纷概不负责，一切后果自负。

## 贡献指南

- 作者本人为该项目的全部贡献者，项目接受各位开发则的接力完善。

## 联系方式

- 邮箱：3152431970@qq.com
- 微信：13725805293
- 欢迎各位开发者加入我们的开源项目，共同完善和优化旅行规划助手，一起探讨技术和设计。

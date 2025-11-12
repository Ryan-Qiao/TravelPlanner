# AI旅行规划师 (AI Travel Planner)

一个基于AI的智能旅行规划Web应用，通过语音或文字输入旅行需求，自动生成详细的旅行路线和建议。

## 功能特性

### 核心功能

1. **智能行程规划**
   - 支持语音和文字输入旅行需求
   - AI自动生成个性化旅行路线
   - 包含交通、住宿、景点、餐厅等详细信息

2. **费用预算与管理**
   - AI预算分析和建议
   - 实时费用记录（支持语音输入）
   - 费用统计和分类管理

3. **用户管理与数据存储**
   - 用户注册登录系统
   - 云端行程同步
   - 多设备数据同步

4. **地图导航**
   - 基于高德地图的地理位置服务
   - POI搜索和路径规划
   - 行程地点可视化

## 技术栈

### 后端
- **框架**: Spring Boot 3.2.0
- **AI框架**: LangChain4j 0.25.0
- **数据库**: MySQL 8.x
- **认证**: JWT
- **语音识别**: 科大讯飞API
- **地图服务**: 高德地图API
- **大语言模型**: OpenAI API (可替换为其他LLM)

### 前端
- **框架**: React 18 + Vite
- **UI组件**: Ant Design 5
- **地图**: 高德地图JS API
- **路由**: React Router 6
- **HTTP客户端**: Axios

## 项目结构

```
AiTravelPlanner/
├── backend/                 # Spring Boot后端
│   ├── src/main/java/
│   │   └── com/aitravelplanner/
│   │       ├── config/      # 配置类
│   │       ├── controller/  # REST控制器
│   │       ├── dto/         # 数据传输对象
│   │       ├── entity/      # 实体类
│   │       ├── repository/  # 数据访问层
│   │       ├── service/     # 业务逻辑层
│   │       └── util/        # 工具类
│   └── src/main/resources/
│       └── application.yml  # 配置文件
├── frontend/                # React前端
│   ├── src/
│   │   ├── components/     # React组件
│   │   ├── pages/          # 页面组件
│   │   └── utils/          # 工具函数
│   └── package.json
└── README.md
```

## 环境配置

### 后端配置

在 `backend/src/main/resources/application.yml` 中配置以下环境变量：

```yaml
# 数据库配置
DATABASE_URL: jdbc:mysql://localhost:3306/travel_planner?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
DATABASE_USERNAME: root
DATABASE_PASSWORD: root

# OpenAI配置
OPENAI_API_KEY: your-openai-api-key
OPENAI_BASE_URL: https://api.openai.com/v1
OPENAI_MODEL: gpt-4o-mini

# 科大讯飞配置
XUNFEI_APP_ID: your-app-id
XUNFEI_API_KEY: your-api-key
XUNFEI_API_SECRET: your-api-secret

# 高德地图配置
AMAP_KEY: your-amap-key

# JWT配置
JWT_SECRET: your-secret-key-change-in-production
```

### 前端配置

前端通过代理访问后端API，默认配置在 `frontend/vite.config.js` 中。

## 快速开始

### 1. 数据库设置

创建MySQL数据库：

```sql
CREATE DATABASE travel_planner DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 启动后端

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端应用将在 `http://localhost:3000` 启动。

## API接口

### 认证接口
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录

### 旅行计划接口
- `GET /api/travel-plans` - 获取用户所有旅行计划
- `POST /api/travel-plans` - 创建新的旅行计划
- `GET /api/travel-plans/{id}` - 获取旅行计划详情
- `PUT /api/travel-plans/{id}` - 更新旅行计划
- `DELETE /api/travel-plans/{id}` - 删除旅行计划

### 费用管理接口
- `GET /api/expenses/{planId}` - 获取费用列表
- `POST /api/expenses/{planId}` - 添加费用记录
- `GET /api/expenses/{planId}/statistics` - 获取费用统计
- `DELETE /api/expenses/{id}` - 删除费用记录

### 地图服务接口
- `GET /api/map/config` - 获取地图配置
- `GET /api/map/geocode` - 地理编码
- `GET /api/map/poi` - POI搜索
- `GET /api/map/route` - 路径规划

### 语音识别接口
- `GET /api/speech/config` - 获取语音识别配置

## 使用说明

### 创建旅行计划

1. 登录系统后，点击"新建计划"
2. 填写目的地、天数、预算、同行人数等信息
3. 可以输入旅行偏好（例如："喜欢美食和动漫，带孩子"）
4. 点击"生成AI行程计划"，系统将自动生成详细行程

### 语音输入

1. 在旅行计划详情页面，点击"语音输入"按钮
2. 开始说话，系统将自动识别并转换为文字
3. 如果检测到费用信息，会自动填充到费用表单

### 费用管理

1. 在旅行计划详情页面的"费用管理"标签页
2. 点击"添加费用记录"或使用语音输入
3. 系统会自动统计费用并按类别分类

### 地图导航

1. 旅行计划详情页面左侧显示地图
2. 目的地和行程中的地点会自动标记在地图上
3. 可以查看地点位置和进行路径规划

## 开发说明

### 添加新的LLM支持

在 `AITravelPlanningService` 中，可以替换为其他LangChain4j支持的LLM：

```java
// 例如使用本地模型
chatModel = LocalAiChatModel.builder()
    .baseUrl("http://localhost:8080")
    .modelName("your-model")
    .build();
```

### 自定义语音识别

`XunfeiSpeechService` 实现了科大讯飞的语音识别接口。如需使用其他服务，可以实现相同的接口。

### 数据库迁移

项目使用JPA自动建表。如需手动管理，可以使用Flyway或Liquibase。

## 注意事项

1. **API密钥安全**: 请勿将API密钥提交到版本控制系统
2. **生产环境**: 部署到生产环境前，请修改JWT密钥和数据库配置
3. **CORS配置**: 根据实际部署情况调整CORS配置
4. **语音识别**: 科大讯飞WebSocket协议需要按照官方文档实现完整协议

## 许可证

MIT License

## 贡献

欢迎提交Issue和Pull Request！


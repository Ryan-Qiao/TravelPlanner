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
- **大语言模型**: 阿里云百炼 DashScope（可按需替换）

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

# DashScope配置
DASHSCOPE_API_KEY: your-dashscope-api-key
DASHSCOPE_MODEL: qwen-plus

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

后端服务将在 `http://localhost:8081` 启动。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```
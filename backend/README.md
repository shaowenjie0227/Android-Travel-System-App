# Travel App Backend

一个使用 Spring Boot 和 SQLite 数据库的简单旅行管理应用后端。

## 技术栈

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **SQLite 数据库**
- **Maven**

## 功能特性

- ✅ 旅行记录的 CRUD 操作（创建、读取、更新、删除）
- ✅ 根据目的地搜索旅行
- ✅ 查看即将开始的旅行
- ✅ 查看正在进行的旅行
- ✅ 根据预算范围筛选旅行
- ✅ RESTful API 接口
- ✅ 跨域支持（CORS）
- ✅ 自动数据库初始化

## 项目结构

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/travel/
│   │   │   ├── TravelAppApplication.java      # 主启动类
│   │   │   ├── entity/Travel.java             # 旅行实体类
│   │   │   ├── repository/TravelRepository.java # 数据访问层
│   │   │   ├── service/TravelService.java     # 业务逻辑层
│   │   │   ├── controller/TravelController.java # REST控制器
│   │   │   └── config/DatabaseInitializer.java # 数据库初始化
│   │   └── resources/
│   │       └── application.properties         # 应用配置
│   └── test/
│       └── java/com/travel/
│           └── TravelAppApplicationTests.java # 测试类
├── pom.xml                                    # Maven配置
├── start-backend.bat                          # 启动脚本
└── README.md                                  # 项目文档
```

## 快速开始

### 前提条件

- Java 17 或更高版本
- Maven 3.6 或更高版本

### 启动应用

1. **使用启动脚本（推荐）**：
   ```bash
   ./start-backend.bat
   ```

2. **使用 Maven 命令**：
   ```bash
   cd backend
   mvn clean spring-boot:run
   ```

3. **打包运行**：
   ```bash
   mvn clean package
   java -jar target/travel-app-backend-1.0.0.jar
   ```

应用启动后，后端服务将在 `http://localhost:8080/api` 运行。

## API 接口

### 基础 URL
```
http://localhost:8080/api
```

### 旅行管理接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/travels` | 获取所有旅行记录 |
| GET | `/travels/{id}` | 根据ID获取旅行记录 |
| POST | `/travels` | 创建新的旅行记录 |
| PUT | `/travels/{id}` | 更新旅行记录 |
| DELETE | `/travels/{id}` | 删除旅行记录 |
| GET | `/travels/search?destination={destination}` | 根据目的地搜索 |
| GET | `/travels/upcoming` | 获取即将开始的旅行 |
| GET | `/travels/current` | 获取正在进行的旅行 |
| GET | `/travels/budget?minBudget={min}&maxBudget={max}` | 根据预算范围筛选 |

### 请求示例

**创建旅行记录**：
```json
POST /api/travels
Content-Type: application/json

{
  "destination": "巴黎",
  "startDate": "2024-06-15",
  "endDate": "2024-06-22",
  "description": "浪漫的巴黎之旅",
  "budget": 5000.0
}
```

**响应示例**：
```json
{
  "id": 1,
  "destination": "巴黎",
  "startDate": "2024-06-15",
  "endDate": "2024-06-22",
  "description": "浪漫的巴黎之旅",
  "budget": 5000.0,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

## 数据库

应用使用 SQLite 数据库，数据库文件 `travel_app.db` 会自动在项目根目录创建。

### 数据表结构

**travels 表**：
- `id` (BIGINT, PRIMARY KEY) - 旅行记录ID
- `destination` (VARCHAR, NOT NULL) - 目的地
- `start_date` (DATE, NOT NULL) - 开始日期
- `end_date` (DATE, NOT NULL) - 结束日期
- `description` (TEXT) - 描述
- `budget` (DECIMAL) - 预算
- `created_at` (TIMESTAMP) - 创建时间
- `updated_at` (TIMESTAMP) - 更新时间

## 开发说明

- 应用启动时会自动创建数据库表
- 如果数据库为空，会自动初始化一些示例数据
- 支持跨域请求，前端可以从 `localhost:5173` 或 `localhost:3000` 访问
- 所有API都有详细的日志输出，便于调试

## 测试

运行测试：
```bash
mvn test
```

## 配置

主要配置在 `src/main/resources/application.properties` 文件中：

- 服务器端口：8080
- 数据库路径：`travel_app.db`
- 日志级别：DEBUG（开发环境）

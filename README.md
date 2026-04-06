# 安卓 App 旅游系统

这是一个前后端分离的旅游系统项目，包含：

- `news-app`：Android 客户端，提供景点浏览、搜索、登录注册、收藏点赞、预约、地图定位与导航等功能
- `backend`：Spring Boot 后端服务，负责用户、景点、预约、推荐、文件上传等接口
- `frontend`：Vue 3 + Vite 管理后台，用于管理员维护用户、景点、预约和推荐数据

项目当前已经内置 SQLite 数据库文件与部分示例资源，适合本地运行、课程设计演示和二次开发。

## 技术栈

### Android 客户端

- Java
- Android SDK 34
- Retrofit + OkHttp
- Glide
- 百度地图 SDK / 定位 / 导航

### 后端

- Java 21
- Spring Boot 3.2.0
- Spring Web
- Spring Data JPA
- SQLite
- Maven

### Web 管理后台

- Vue 3
- Vite 4
- Vue Router
- Axios
- Element Plus

## 目录结构

```text
project/
├─ backend/                 # Spring Boot 后端
│  ├─ src/main/java/com/travel
│  ├─ src/main/resources/application.properties
│  ├─ travel_app.db         # SQLite 数据库
│  ├─ uploads/              # 上传图片目录
│  └─ pom.xml
├─ frontend/                # Vue 管理后台
│  ├─ src/api
│  ├─ src/views
│  ├─ package.json
│  └─ vite.config.js
├─ news-app/                # Android 客户端
│  ├─ app/src/main/java/com/xhx/travel
│  ├─ app/src/main/res
│  ├─ gradlew.bat
│  └─ app-debug.apk
└─ 配置说明.txt
```

## 核心功能

- 用户登录、注册、用户管理
- 景点信息增删改查
- 景点搜索、热门景点、附近景点、价格排序
- 收藏、点赞、推荐
- 预约创建、查询、状态管理、取消预约
- 图片上传与访问
- Android 地图定位与百度导航
- Web 后台数据管理

## 运行环境

建议使用以下环境：

- JDK 21
- Maven 3.9+
- Node.js 18+ 与 npm
- Android Studio（用于运行 `news-app`）

## 快速启动

建议按“后端 -> Web 后台 / Android 客户端”的顺序启动。

### 1. 启动后端

进入后端目录：

```powershell
cd backend
```

方式一：使用 Maven 运行

```powershell
mvn spring-boot:run
```

方式二：使用项目自带脚本

```powershell
.\start-backend.bat
```

后端默认地址：

```text
http://localhost:8080/api
```

健康检查接口：

```text
GET http://localhost:8080/api/health
```

### 2. 启动 Web 管理后台

进入前端目录：

```powershell
cd frontend
```

首次运行安装依赖：

```powershell
npm install
```

启动开发服务器：

```powershell
npm run dev
```

默认访问地址通常为：

```text
http://localhost:5173
```

前端当前通过 `/api` 访问后端接口，开发时通常依赖 Vite 代理配置或同域转发。如果前端无法请求后端，请优先检查 `frontend/vite.config.js` 与本地代理配置。

### 3. 运行 Android 客户端

使用 Android Studio 打开：

```text
news-app
```

也可以在命令行构建调试包：

```powershell
cd news-app
.\gradlew.bat assembleDebug
```

生成后的 APK 一般位于：

```text
news-app/app/build/outputs/apk/debug/
```

项目中已经存在一个调试包：

```text
news-app/app-debug.apk
```

## 关键配置

### 1. 后端端口与数据库

后端配置文件：

```text
backend/src/main/resources/application.properties
```

默认配置包括：

- 服务端口：`8080`
- 上下文路径：`/api`
- SQLite 数据库：`backend/travel_app.db`
- 上传目录：`backend/uploads`

### 2. Android 客户端后端地址

Android 接口基础地址位于：

```text
news-app/app/src/main/java/com/xhx/travel/api/ApiClient.java
```

当前代码中配置为：

```java
public static final String BASE_URL = "http://192.168.0.5:8080/";
```

如果你使用真机调试，需要改成你电脑当前局域网 IP，例如：

```java
public static final String BASE_URL = "http://192.168.1.100:8080/";
```

注意：

- 模拟器和真机访问地址通常不同
- 后端接口带有 `/api` 前缀，客户端如有请求异常，需要同时检查 Retrofit 接口定义是否已拼接该路径

### 3. 百度地图 Key

Android 项目使用了百度地图、定位和导航能力，需要在以下文件中配置你自己的百度地图 AK：

```text
news-app/app/src/main/AndroidManifest.xml
```

替换：

```xml
<meta-data
    android:name="com.baidu.lbsapi.API_KEY"
    android:value="你的百度地图AK" />
```

申请地址：

[百度地图开放平台](https://lbsyun.baidu.com/apiconsole/key)

## 默认账号

根据项目内 `配置说明.txt`，Web 管理后台默认账号为：

- 用户名：`admin`
- 密码：`123456`

如果登录失败，请检查数据库中的用户数据是否被修改。

## 主要接口模块

后端主要接口分组如下：

- `/api/auth`：登录
- `/api/users`：用户管理
- `/api/travels`：景点管理、搜索、附近景点、价格排序、热度查询
- `/api/reservations`：预约管理
- `/api/recommendations`：推荐管理
- `/api/user-actions`：收藏、点赞、状态查询
- `/api/upload`：图片上传与删除
- `/api/files`：图片访问
- `/api/health`：服务健康检查

## 已有页面与模块

### Web 管理后台页面

- 登录页
- 管理主页
- 用户管理
- 景点管理
- 预约管理
- 推荐管理

### Android 客户端页面

- 首页
- 搜索页
- 详情页
- 地图页
- 收藏页
- 点赞页
- 我的预约
- 登录 / 注册
- 修改密码
- 历史记录

## 数据与资源说明

- 项目后端默认使用 SQLite，本地运行无需额外安装 MySQL
- `backend/uploads/images` 下包含已上传的示例图片
- `news-app/app/src/main/assets/travel_data.json` 中包含客户端静态旅游数据资源

## 常见问题

### 1. Android 无法请求后端

优先检查：

- 后端是否已成功启动
- `ApiClient.java` 中的 IP 是否为当前电脑局域网地址
- 手机和电脑是否在同一网络下
- 是否被防火墙拦截

### 2. Web 后台接口请求失败

优先检查：

- 后端是否运行在 `8080` 端口
- `frontend` 是否配置了开发代理
- 浏览器控制台是否出现跨域或 404 报错

### 3. 百度地图无法使用

优先检查：

- 是否替换成自己的百度地图 AK
- AK 是否开通了 Android 地图、定位、导航相关能力
- 包名和 SHA1 是否与平台配置一致

## 测试与打包

### 后端测试

```powershell
cd backend
mvn test
```

### 后端打包

```powershell
cd backend
mvn clean package
```

### 前端打包

```powershell
cd frontend
npm run build
```

### Android 打包

```powershell
cd news-app
.\gradlew.bat assembleDebug
```

## 说明

- `backend/target`、`frontend/node_modules`、`.gradle` 等目录属于构建产物或依赖目录，不建议提交大体积变更
- 根目录中的 `backend/README.md` 存在编码异常，建议以后统一维护当前这份根目录 `README.md`
- 如果你准备把这个项目用于答辩或展示，建议补充系统截图、用例说明和部署拓扑图

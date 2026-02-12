# 项目重启指南

## 快速启动

### 1. 启动后端服务

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

后端服务地址：http://localhost:8080

### 2. 启动前端服务

```bash
cd frontend
npm install  # 首次运行需要安装依赖
npm run dev
```

前端界面地址：http://localhost:5173

## 验证服务

### 后端健康检查

```bash
curl http://localhost:8080/actuator/health
```

### 前端访问

浏览器打开：http://localhost:5173

## 数据库配置

### 默认配置（H2 内存数据库）

项目默认使用 H2 内存数据库，无需额外配置。

配置文件：`src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=update
```

### 切换到 MySQL

1. 修改 `application.properties`：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/crud_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

2. 创建数据库：

```sql
CREATE DATABASE crud_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## 功能测试

### 1. 测试一键生成

```bash
# 使用测试脚本
test-h2-generation.bat
```

### 2. 测试快照功能

```bash
# 使用测试脚本
test-snapshot-api.bat
```

### 3. 测试前端 API

浏览器打开：`test-frontend-api.html`

## 常见问题

### 端口被占用

如果 8080 端口被占用，修改 `application.properties`：

```properties
server.port=8081
```

同时修改前端 API 地址 `frontend/src/api/crud.ts`：

```typescript
const API_BASE_URL = 'http://localhost:8081/api'
```

### 前端无法连接后端

1. 确认后端服务已启动
2. 检查浏览器控制台错误信息
3. 确认 CORS 配置正确

### H2 数据库重置

重启后端服务即可重置 H2 内存数据库。

## 项目结构

```
CRUD/
├── src/main/java/          # 后端 Java 代码
├── src/main/resources/     # 配置文件
├── frontend/               # 前端 Vue 项目
├── api-docs/              # API 文档
├── README.md              # 项目概览
├── USER_GUIDE.md          # 用户指南
├── SNAPSHOT_FEATURE.md    # 快照功能说明
└── RESTART_GUIDE.md       # 本文件
```

## 新功能：元数据快照

每次一键生成时，系统会自动保存元数据快照。

详细说明请查看：`SNAPSHOT_FEATURE.md`

## 技术栈

- 后端：Spring Boot 2.7.x + JPA + H2/MySQL
- 前端：Vue 3 + TypeScript + Element Plus
- 构建：Maven + Vite

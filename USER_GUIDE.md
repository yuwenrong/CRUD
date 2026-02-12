# CRUD 代码生成系统 - 用户使用指南

## 目录

- [快速开始](#快速开始)
- [前端界面使用](#前端界面使用)
- [一键生成功能](#一键生成功能)
- [SQL 生成功能](#sql-生成功能)
- [API 文档生成](#api-文档生成)
- [元数据快照功能](#元数据快照功能)
- [API 接口参考](#api-接口参考)
- [常见问题](#常见问题)

---

## 快速开始

### 环境要求

- JDK 11+
- Maven 3.6+
- Node.js 16+
- MySQL 5.7+ 或 H2（默认）

### 5 分钟快速体验

#### 1. 启动后端

```bash
./mvnw spring-boot:run
```

后端服务：http://localhost:8080

#### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端界面：http://localhost:5173

#### 3. 使用界面

1. 点击"加载示例"按钮
2. 查看自动填充的用户表配置
3. 点击"一键生成"按钮
4. 等待 2-5 秒
5. 查看生成结果

✅ 完成！表已创建，文档已生成。

---

## 前端界面使用

### 界面布局

#### 1. 顶部导航栏
- **标题**：CRUD 代码生成器
- **加载示例**：快速加载示例数据

#### 2. 元数据配置区域

**表信息**
- 表名：数据库表名（例如：user）
- 表注释：表说明（例如：用户表）

**字段配置**
- 点击"添加字段"添加新字段
- 配置字段属性：
  - 字段名（snake_case）
  - 数据库类型（VARCHAR、INT、BIGINT 等）
  - Java 类型（String、Integer、Long 等）
  - 长度（VARCHAR 需要）
  - 主键（勾选）
  - 可空（勾选）
  - 注释

**CRUD 操作配置**
- 创建（Create）
- 查询（Read）
  - 单条查询
  - 列表查询
  - 分页查询
- 更新（Update）
- 删除（Delete）

**框架配置**
- 模板引擎：Freemarker / Thymeleaf
- 基础包名：com.example.crud
- 输出目录：./generated-code

#### 3. 操作面板

**🚀 一键生成（代码 + 表 + 文档）**
- 验证元数据
- 创建数据库表
- 生成后端代码（待实现）
- 生成前端页面（待实现）
- 生成 API 文档
- 返回测试 URL

**📄 生成 API 文档**
- 生成 Markdown 文档
- 生成 OpenAPI 规范（待完善）
- 生成 Postman Collection（待完善）
- 生成 HTML 文档（待完善）
- 弹出预览对话框

**📊 生成 SQL**
- 生成 CREATE TABLE 语句
- 包含 DROP TABLE IF EXISTS
- 弹出 SQL 预览对话框
- 可复制 SQL 脚本

#### 4. 结果展示区域

**成功状态**
- ✅ 绿色标签
- 测试 URL（可点击）
- 代码输出路径
- API 文档路径
- SQL 脚本（可查看）

**失败状态**
- ❌ 红色标签
- 错误消息
- 详细错误信息

### 使用流程示例

#### 示例 1：创建商品表

**步骤 1：配置表信息**
```
表名：product
表注释：商品表
```

**步骤 2：添加字段**

| 字段名 | 类型 | Java类型 | 长度 | 主键 | 可空 | 注释 |
|--------|------|----------|------|------|------|------|
| id | BIGINT | Long | - | ✅ | ❌ | 商品ID |
| product_name | VARCHAR | String | 100 | ❌ | ❌ | 商品名称 |
| price | DECIMAL | BigDecimal | - | ❌ | ❌ | 价格 |
| stock | INT | Integer | - | ❌ | ❌ | 库存 |
| created_at | DATETIME | LocalDateTime | - | ❌ | ❌ | 创建时间 |

**步骤 3：配置 CRUD**
- ✅ 所有操作
- ✅ 所有查询选项

**步骤 4：生成**
- 点击"一键生成"
- 等待完成
- 查看结果

---

## 一键生成功能

### 功能概述

一键生成自动完成：
1. ✅ 验证元数据
2. ✅ 测试数据库连接
3. ✅ 检查表是否存在
4. ✅ 生成 SQL DDL 脚本
5. ✅ 在数据库中创建表
6. ✅ 生成后端代码（待实现）
7. ✅ 生成前端页面（待实现）
8. ✅ 生成 API 文档
9. ✅ 返回测试 URL

### 前置条件

#### 配置目标数据库

编辑 `src/main/resources/application.properties`：

```properties
# MySQL 配置
spring.datasource.url=jdbc:mysql://localhost:3306/your_database
spring.datasource.username=root
spring.datasource.password=your_password

# 或使用 H2（默认）
spring.datasource.url=jdbc:h2:mem:crudgen
```

#### 创建数据库

```sql
CREATE DATABASE your_database CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 使用方式

#### 方式一：前端界面

1. 配置元数据
2. 点击"一键生成"按钮
3. 等待完成
4. 查看结果

#### 方式二：API 接口

```bash
# 准备元数据文件
cat > user.json << 'EOF'
{
  "tableName": "user",
  "tableComment": "用户表",
  "fields": [
    {
      "fieldName": "id",
      "dbType": "BIGINT",
      "javaType": "Long",
      "isPrimaryKey": true,
      "isNullable": false,
      "comment": "用户ID"
    },
    {
      "fieldName": "username",
      "dbType": "VARCHAR",
      "javaType": "String",
      "length": 50,
      "isNullable": false,
      "comment": "用户名"
    }
  ],
  "crudConfig": {
    "enableCreate": true,
    "enableRead": true,
    "enableUpdate": true,
    "enableDelete": true
  },
  "frameworkConfig": {
    "templateEngine": "freemarker",
    "basePackage": "com.example.demo",
    "outputDirectory": "./generated-code"
  }
}
EOF

# 调用 API
curl -X POST http://localhost:8080/api/one-click/generate \
  -H "Content-Type: application/json" \
  -d @user.json
```

### 成功响应

```json
{
  "success": true,
  "message": "One-click generation completed successfully!",
  "sqlScript": "DROP TABLE IF EXISTS `user`;\n\nCREATE TABLE `user` (...)",
  "codeOutputPath": "./generated-code",
  "apiDocPath": "./generated-code/api-docs/user_API.md",
  "testUrl": "http://localhost:8080/api/user"
}
```

### 验证结果

```bash
# 验证表已创建
mysql -u root -p
USE your_database;
DESC user;

# 查看生成的文件
ls -R generated-code/
```

---

## SQL 生成功能

### 功能特性

- ✅ CREATE TABLE 语句
- ✅ 字段定义（类型、长度、精度）
- ✅ 主键约束和 AUTO_INCREMENT
- ✅ NOT NULL 约束
- ✅ DEFAULT 默认值
- ✅ 字段注释和表注释
- ✅ 存储引擎和字符集
- ✅ DROP TABLE IF EXISTS

### 使用方式

#### 前端界面

1. 配置元数据
2. 点击"生成 SQL"按钮
3. 查看 SQL 预览
4. 复制 SQL 脚本

#### API 接口

```bash
# 生成 CREATE TABLE
curl -X POST http://localhost:8080/api/sql/create-table \
  -H "Content-Type: application/json" \
  -d @metadata.json

# 生成完整 DDL（包含 DROP TABLE）
curl -X POST "http://localhost:8080/api/sql/ddl-script?dropIfExists=true" \
  -H "Content-Type: application/json" \
  -d @metadata.json
```

### 生成的 SQL 示例

```sql
-- ============================================
-- Table: user
-- Description: 用户表
-- Generated: 2024-01-15T10:30:00
-- ============================================

DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `email` VARCHAR(100) COMMENT '邮箱',
  `age` INT(11) COMMENT '年龄',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
```

### 类型映射

| 数据库类型 | SQL 类型 | 说明 |
|-----------|---------|------|
| VARCHAR | VARCHAR(length) | 默认 255 |
| INT | INT(11) | 整数 |
| BIGINT | BIGINT(20) | 长整数 |
| DECIMAL | DECIMAL(10,2) | 精确小数 |
| DATE | DATE | 日期 |
| DATETIME | DATETIME | 日期时间 |
| TEXT | TEXT | 长文本 |
| BOOLEAN | TINYINT(1) | 布尔值 |

---

## API 文档生成

### 功能概述

自动生成完整的 API 接口文档：
- ✅ Markdown 格式（完整实现）
- ⏳ OpenAPI 3.0 规范（待完善）
- ⏳ Postman Collection（待完善）
- ⏳ HTML 格式（待完善）

### 使用方式

#### 方式一：一键生成时自动创建

```bash
curl -X POST http://localhost:8080/api/one-click/generate \
  -H "Content-Type: application/json" \
  -d @metadata.json

# 文档自动生成到：
# ./generated-code/api-docs/user_API.md
```

#### 方式二：单独生成

**前端界面**
1. 配置元数据
2. 点击"生成 API 文档"按钮
3. 查看 Markdown 预览
4. 复制文档内容

**API 接口**
```bash
# 生成 Markdown
curl -X POST http://localhost:8080/api/docs/markdown \
  -H "Content-Type: application/json" \
  -d @metadata.json > user_API.md

# 生成所有格式
curl -X POST "http://localhost:8080/api/docs/generate-all?outputDirectory=./api-docs" \
  -H "Content-Type: application/json" \
  -d @metadata.json
```

### 文档内容

生成的 Markdown 文档包含：

1. **目录**
   - 所有 CRUD 操作链接

2. **API 端点详情**
   - 请求方法和 URL
   - 路径参数
   - 查询参数
   - 请求体示例
   - 响应示例
   - cURL 命令

3. **数据模型**
   - 字段列表
   - 类型说明
   - 必填标识
   - 字段注释

### 文档示例

```markdown
# User API 接口文档

> 用户表

**Base URL**: `http://localhost:8080/api/user`

## 创建User

**请求**
\```http
POST http://localhost:8080/api/user
Content-Type: application/json
\```

**请求体**
\```json
{
  "username": "John Doe",
  "email": "user@example.com"
}
\```

**cURL 示例**
\```bash
curl -X POST http://localhost:8080/api/user \
  -H "Content-Type: application/json" \
  -d '{"username":"John Doe","email":"user@example.com"}'
\```
```

### 智能示例数据

系统根据字段名称智能生成示例：
- email → "user@example.com"
- name → "John Doe"
- phone → "13800138000"
- age → 25
- price → 99.99
- date → "2024-01-15"

---

## 元数据快照功能

### 功能说明

每次使用"一键生成"功能时，系统会自动保存当前的元数据配置作为快照，方便以后查看历史记录或恢复之前的配置。

### 主要特性

1. **自动保存**: 每次一键生成时自动创建快照
2. **历史查看**: 在前端界面查看所有历史快照
3. **快速恢复**: 一键恢复之前的元数据配置
4. **快照管理**: 可以删除不需要的快照

### 快照信息

每个快照包含：
- 表名
- 完整的元数据配置（JSON格式）
- 生成时间
- 生成类型（一键生成/仅SQL/仅文档）
- 生成状态（成功/失败）
- 输出路径
- 备注信息

### 使用方法

#### 查看快照历史

在前端界面底部的"生成历史快照"卡片中可以看到最近的快照列表。

#### 恢复快照

1. 在快照列表中找到要恢复的快照
2. 点击"恢复"按钮
3. 确认后，元数据配置会自动填充到表单中

#### 删除快照

1. 在快照列表中找到要删除的快照
2. 点击"删除"按钮
3. 确认后，快照将被永久删除

### API 接口

```bash
# 获取最近的快照列表
GET /api/snapshots?limit=10

# 根据表名查询快照
GET /api/snapshots/table/{tableName}

# 获取快照详情
GET /api/snapshots/{id}

# 从快照恢复元数据
POST /api/snapshots/{id}/restore

# 删除快照
DELETE /api/snapshots/{id}
```

---

## API 接口参考

### 一键生成

```
POST /api/one-click/generate
```

**请求体**：TableMetadata JSON

**响应**：
```json
{
  "success": true,
  "message": "...",
  "sqlScript": "...",
  "codeOutputPath": "...",
  "apiDocPath": "...",
  "testUrl": "..."
}
```

### SQL 生成

```
POST /api/sql/create-table
POST /api/sql/ddl-script?dropIfExists=true
```

### API 文档生成

```
POST /api/docs/markdown
POST /api/docs/openapi
POST /api/docs/postman
POST /api/docs/html
POST /api/docs/generate-all?outputDirectory=./api-docs
```

---

## 常见问题

### Q1: 数据库连接失败？

**检查项**：
- 数据库服务是否启动
- URL、用户名、密码是否正确
- 数据库是否已创建
- 网络是否可达

**解决方案**：
```bash
# 测试连接
mysql -u root -p -h localhost -P 3306

# 检查数据库
SHOW DATABASES;
```

### Q2: 表已存在怎么办？

一键生成会自动删除旧表并重建。

**注意**：这会丢失旧表数据！

**备份数据**：
```sql
CREATE TABLE user_backup AS SELECT * FROM user;
```

### Q3: 生成的代码在哪里？

在 `frameworkConfig.outputDirectory` 指定的目录，默认为 `./generated-code`。

### Q4: 如何批量生成多个表？

```bash
for file in *.json; do
  curl -X POST http://localhost:8080/api/one-click/generate \
    -H "Content-Type: application/json" \
    -d @"$file"
done
```

### Q5: 前端无法连接后端？

**检查项**：
- 后端是否启动（http://localhost:8080）
- 浏览器控制台是否有 CORS 错误
- WebConfig 是否配置 CORS

### Q6: 字段类型如何选择？

| 用途 | 推荐类型 |
|------|---------|
| 主键 | BIGINT |
| 字符串 | VARCHAR |
| 整数 | INT |
| 金额 | DECIMAL |
| 日期 | DATE |
| 日期时间 | DATETIME |
| 长文本 | TEXT |
| 布尔值 | BOOLEAN |

### Q7: 如何自定义生成的代码？

当前版本暂不支持自定义模板。

**临时方案**：
1. 生成代码后手动修改
2. 或修改源码中的模板文件

---

## 最佳实践

### 开发流程

1. **设计阶段**
   - 设计数据库表结构
   - 确定字段类型和约束

2. **配置阶段**
   - 在界面中配置元数据
   - 先生成 SQL 检查表结构

3. **生成阶段**
   - 生成 API 文档查看接口
   - 一键生成所有内容

4. **测试阶段**
   - 验证表已创建
   - 测试 API 接口（待实现）

5. **集成阶段**
   - 将生成的代码集成到项目
   - 根据需要调整代码

### 命名规范

- **表名**：小写字母 + 下划线（user_table）
- **字段名**：小写字母 + 下划线（user_name）
- **包名**：标准 Java 格式（com.example.demo）

### 注意事项

⚠️ **重要提示**：
1. 先在测试环境使用
2. 生成前备份重要数据
3. 检查生成的 SQL 是否正确
4. 确保数据库用户有足够权限
5. 生成的代码需要根据业务调整

---

**享受自动化开发的便利！** 🚀

# CRUD 代码生成系统

通过元数据定义自动生成增删改查代码的工具。

## ✨ 核心特性

- 🎨 **可视化配置界面** - 分步骤向导式流程，简单易用
- 🚀 **一键生成** - 自动创建表、生成代码、生成文档，立即可测试
- 📚 **API 文档自动生成** - Markdown、OpenAPI、Postman、HTML 多格式
- 🗄️ **SQL DDL 生成** - 自动生成建表脚本并执行
- 📸 **元数据快照** - 自动保存历史记录，支持恢复
- 🎯 **左侧导航菜单** - 清晰的页面结构，便于管理
- ⚡ **快速开发** - 5 分钟从配置到可测试

## 🚀 快速开始

### 1. 启动后端服务

```bash
./mvnw spring-boot:run
```

后端服务：http://localhost:8080

### 2. 启动前端界面

```bash
cd frontend
npm install
npm run dev
```

前端界面：http://localhost:5173

### 3. 开始使用

1. 在首页点击"开始创建"或"快速示例"
2. 按照 5 个步骤配置元数据：
   - 基本信息（表名、注释）
   - 字段配置（添加字段）
   - CRUD 配置（选择操作）
   - 框架配置（包名、输出目录）
   - 预览生成（确认并生成）
3. 查看生成结果和历史记录

## 🎯 界面功能

### 左侧导航菜单
- **首页** - 快速入口和最近记录
- **创建元数据** - 分步骤创建流程
- **生成历史** - 查看和管理所有历史记录

### 分步骤创建流程
1. **基本信息** - 配置表名和注释
2. **字段配置** - 添加和配置字段
3. **CRUD 配置** - 选择生成的操作
4. **框架配置** - 配置输出选项
5. **预览生成** - 确认并生成

## 📖 文档

- **[用户使用指南](USER_GUIDE.md)** - 完整的使用说明和示例
- **[前端升级说明](FRONTEND_UPGRADE.md)** - 新界面功能介绍
- **[快照功能说明](SNAPSHOT_FEATURE.md)** - 元数据快照功能
- **[重启指南](RESTART_GUIDE.md)** - 项目启动和配置

## 🛠️ 技术栈

**后端**
- Spring Boot 2.7.18
- Java 11
- Spring Data JPA
- H2 / MySQL
- Freemarker

**前端**
- Vue 3.4
- Vue Router 4.2
- TypeScript 5.3
- Element Plus 2.5
- Vite 5.0

## 📦 主要功能

### 前端界面
- ✅ 左侧导航菜单（首页、创建、历史）
- ✅ 分步骤创建流程（5 个步骤）
- ✅ 元数据配置表单（表信息、字段、CRUD 配置）
- ✅ 一键生成按钮（代码 + 表 + 文档）
- ✅ 生成历史查看和恢复
- ✅ 快照管理（恢复、删除）
- ✅ 实时验证和提示
- ✅ SQL 预览和复制
- ✅ API 文档预览

### 后端服务
- ✅ 类型映射（数据库类型 ↔ Java 类型）
- ✅ 元数据验证
- ✅ SQL DDL 生成
- ✅ 数据库自动执行
- ✅ API 文档生成（Markdown 完整实现）
- ⏳ 代码生成（待实现）

## 🎯 使用示例

### 方式一：前端界面（推荐）

1. 访问 http://localhost:5173
2. 配置表结构
3. 点击"一键生成"
4. 完成！

### 方式二：API 接口

```bash
# 准备元数据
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
      "isNullable": false
    },
    {
      "fieldName": "username",
      "dbType": "VARCHAR",
      "javaType": "String",
      "length": 50,
      "isNullable": false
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

# 一键生成
curl -X POST http://localhost:8080/api/one-click/generate \
  -H "Content-Type: application/json" \
  -d @user.json
```

## 📂 项目结构

```
CRUD/
├── src/main/java/com/example/CRUD/
│   ├── controller/          # REST 控制器
│   ├── service/             # 业务逻辑
│   ├── model/               # 数据模型
│   ├── mapper/              # 类型映射
│   ├── sql/                 # SQL 生成器
│   └── template/            # 模板引擎
├── frontend/                # Vue 3 前端
│   ├── src/
│   │   ├── api/            # API 调用
│   │   ├── components/     # Vue 组件
│   │   └── types/          # TypeScript 类型
│   └── package.json
├── USER_GUIDE.md           # 用户使用指南
└── README.md               # 本文件
```

## 🗄️ 数据库配置

默认使用 H2 内存数据库。如需使用 MySQL：

```properties
# application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/your_database
spring.datasource.username=root
spring.datasource.password=your_password
```

## 📝 生成的内容

### 数据库表
- 自动在目标数据库创建表
- 支持主键、索引、注释
- 支持 MySQL 语法

### API 文档
- Markdown 格式（完整实现）
- 包含所有 CRUD 端点
- 请求/响应示例
- cURL 命令示例

### 代码（待实现）
- 后端：Entity、Repository、Service、Controller、DTO
- 前端：列表页、表单页、详情页、API 调用

## 🔧 开发状态

**已完成**
- ✅ 前端配置界面
- ✅ 一键生成服务
- ✅ SQL DDL 生成和执行
- ✅ API 文档生成（Markdown）
- ✅ 类型映射和验证

**进行中**
- ⏳ 代码生成服务
- ⏳ OpenAPI 3.0 文档
- ⏳ Postman Collection
- ⏳ HTML 文档

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📄 许可证

MIT License

---

**5 分钟，从配置到可测试！** 🎉

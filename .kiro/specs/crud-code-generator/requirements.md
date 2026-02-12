# 需求文档

## 简介

CRUD 代码生成系统是一个通过元数据定义自动生成增删改查代码的工具。用户通过页面配置表结构、字段信息和生成选项，系统自动生成完整的前后端代码，包括 Spring Boot 后端服务和 Vue 前端页面，大幅提高开发效率。

## 术语表

- **System**：CRUD 代码生成系统
- **Metadata**：元数据，包含表信息、字段信息、CRUD 配置和框架配置
- **Table_Metadata**：表级元数据，包含表名、注释、存储引擎等信息
- **Field_Metadata**：字段级元数据，包含字段名、数据库类型、编程语言类型、约束等信息
- **CRUD_Config**：CRUD 操作配置，控制生成哪些增删改查操作
- **Framework_Config**：框架配置，指定技术栈、包路径等信息
- **Type_Mapping**：类型映射，数据库类型到编程语言类型的转换规则
- **Template_Engine**：模板引擎，用于代码生成的模板处理工具（Freemarker 或 Velocity）
- **Generated_Code**：生成的代码，包括后端和前端代码
- **Backend_Code**：后端代码，包括 Entity、Repository、Service、Controller 等
- **Frontend_Code**：前端代码，包括列表页、表单页、详情页等 Vue 组件

## 需求

### 需求 1：元数据定义

**用户故事：** 作为开发者，我想通过页面定义表的元数据信息，以便系统能够理解我的数据结构并生成相应的代码。

#### 验收标准

1. THE System SHALL 提供用户界面用于定义 Table_Metadata
2. WHEN 用户输入表名 THEN THE System SHALL 验证表名符合数据库命名规范
3. THE System SHALL 允许用户为表添加注释和选择存储引擎
4. THE System SHALL 提供用户界面用于定义 Field_Metadata
5. WHEN 用户添加字段 THEN THE System SHALL 要求提供字段名、数据库类型和是否为主键
6. THE System SHALL 允许用户为字段设置非空约束、默认值和校验规则
7. THE System SHALL 将用户定义的元数据存储为结构化数据

### 需求 2：数据库类型到编程语言类型映射

**用户故事：** 作为开发者，我想系统自动将数据库字段类型映射到编程语言类型，以便生成的代码使用正确的数据类型。

#### 验收标准

1. THE System SHALL 维护数据库类型到 Java 类型的 Type_Mapping 规则
2. WHEN 用户选择数据库类型 THEN THE System SHALL 自动推荐对应的 Java 类型
3. THE System SHALL 支持常见数据库类型的映射（VARCHAR→String, INT→Integer, BIGINT→Long, DECIMAL→BigDecimal, DATE→LocalDate, DATETIME→LocalDateTime, BOOLEAN→Boolean, TEXT→String）
4. THE System SHALL 允许用户覆盖默认的类型映射
5. WHEN 遇到未知数据库类型 THEN THE System SHALL 提示用户手动指定 Java 类型

### 需求 3：CRUD 操作配置

**用户故事：** 作为开发者，我想选择性地生成 CRUD 操作，以便只生成我需要的功能代码。

#### 验收标准

1. THE System SHALL 提供用户界面用于配置 CRUD_Config
2. THE System SHALL 允许用户独立选择是否生成 Create、Read、Update、Delete 操作
3. WHEN 用户选择生成某个操作 THEN THE System SHALL 在生成的代码中包含该操作的完整实现
4. WHEN 用户未选择某个操作 THEN THE System SHALL 在生成的代码中排除该操作
5. THE System SHALL 为 Read 操作提供额外选项（单条查询、列表查询、分页查询）

### 需求 4：框架和技术栈配置

**用户故事：** 作为开发者，我想配置生成代码的技术栈和包结构，以便生成的代码符合我的项目规范。

#### 验收标准

1. THE System SHALL 提供用户界面用于配置 Framework_Config
2. THE System SHALL 允许用户选择模板引擎（Freemarker 或 Velocity）
3. THE System SHALL 允许用户指定 Java 包的基础路径
4. THE System SHALL 允许用户指定生成代码的输出目录
5. THE System SHALL 支持 Spring Boot 作为后端框架
6. THE System SHALL 支持 Vue 作为前端框架

### 需求 5：后端代码生成

**用户故事：** 作为开发者，我想系统生成完整的 Spring Boot 后端代码，以便快速搭建数据访问层和业务逻辑层。

#### 验收标准

1. WHEN 用户触发代码生成 THEN THE System SHALL 使用 Template_Engine 生成 Backend_Code
2. THE System SHALL 生成 JPA Entity 类，包含字段定义、注解和 getter/setter 方法
3. THE System SHALL 生成 Repository 接口，继承 JpaRepository
4. THE System SHALL 生成 Service 接口和实现类，包含选定的 CRUD 操作方法
5. THE System SHALL 生成 Controller 类，包含选定的 CRUD 操作的 REST API 端点
6. THE System SHALL 生成 DTO 类用于数据传输
7. WHEN 字段有校验规则 THEN THE System SHALL 在 Entity 和 DTO 中添加相应的验证注解
8. THE System SHALL 确保生成的代码符合 Java 编码规范和 Spring Boot 最佳实践

### 需求 6：前端代码生成

**用户故事：** 作为开发者，我想系统生成完整的 Vue 前端代码，以便快速搭建用户界面。

#### 验收标准

1. WHEN 用户触发代码生成 THEN THE System SHALL 使用 Template_Engine 生成 Frontend_Code
2. WHEN CRUD_Config 包含 Read 操作 THEN THE System SHALL 生成列表页 Vue 组件，包含数据表格和分页功能
3. WHEN CRUD_Config 包含 Create 或 Update 操作 THEN THE System SHALL 生成表单页 Vue 组件，包含所有字段的输入控件
4. WHEN CRUD_Config 包含 Read 操作 THEN THE System SHALL 生成详情页 Vue 组件，展示单条记录的所有字段
5. THE System SHALL 根据字段类型生成合适的表单控件（文本框、数字框、日期选择器、下拉框等）
6. WHEN 字段有校验规则 THEN THE System SHALL 在表单中添加前端验证逻辑
7. THE System SHALL 生成 API 调用代码，与后端 REST API 对接
8. THE System SHALL 确保生成的代码符合 Vue 3 组合式 API 规范

### 需求 7：代码模板管理

**用户故事：** 作为开发者，我想系统使用可维护的代码模板，以便在需要时可以自定义生成的代码格式。

#### 验收标准

1. THE System SHALL 使用 Template_Engine 处理代码模板
2. THE System SHALL 为每种代码文件类型维护独立的模板文件（Entity 模板、Repository 模板、Service 模板、Controller 模板、Vue 组件模板等）
3. THE System SHALL 将 Metadata 作为数据模型传递给模板引擎
4. WHEN 模板引擎处理模板 THEN THE System SHALL 将占位符替换为实际的元数据值
5. THE System SHALL 确保生成的代码语法正确且可编译

### 需求 8：测试页面生成

**用户故事：** 作为开发者，我想系统生成一个测试页面，以便我可以快速验证生成的代码是否正常工作。

#### 验收标准

1. THE System SHALL 生成一个独立的测试页面
2. THE System SHALL 在测试页面中集成所有生成的 Vue 组件
3. THE System SHALL 在测试页面中提供导航功能，方便切换不同的 CRUD 操作
4. THE System SHALL 在测试页面中显示 API 调用的请求和响应信息
5. WHEN 用户在测试页面执行操作 THEN THE System SHALL 实际调用后端 API 并展示结果

### 需求 9：元数据持久化和导入导出

**用户故事：** 作为开发者，我想保存和重用元数据配置，以便在不同项目或不同时间使用相同的配置。

#### 验收标准

1. THE System SHALL 将用户定义的 Metadata 持久化存储
2. THE System SHALL 允许用户保存当前的元数据配置为 JSON 文件
3. THE System SHALL 允许用户导入之前保存的元数据配置文件
4. WHEN 导入元数据配置 THEN THE System SHALL 验证配置文件的格式和完整性
5. WHEN 配置文件无效 THEN THE System SHALL 提示用户具体的错误信息

### 需求 10：代码生成预览

**用户故事：** 作为开发者，我想在实际生成代码前预览生成的代码，以便确认配置是否正确。

#### 验收标准

1. THE System SHALL 提供代码预览功能
2. WHEN 用户请求预览 THEN THE System SHALL 生成代码但不写入文件系统
3. THE System SHALL 在用户界面中展示生成的代码内容
4. THE System SHALL 允许用户按文件类型筛选预览内容
5. THE System SHALL 提供语法高亮显示生成的代码
6. WHEN 用户确认预览无误 THEN THE System SHALL 允许用户执行实际的代码生成

### 需求 11：错误处理和验证

**用户故事：** 作为开发者，我想系统在配置错误时给出明确的提示，以便我能快速修正问题。

#### 验收标准

1. WHEN 用户输入无效的表名或字段名 THEN THE System SHALL 显示具体的验证错误信息
2. WHEN 用户未填写必填字段 THEN THE System SHALL 阻止代码生成并提示缺失的信息
3. WHEN 字段定义存在冲突（如多个主键） THEN THE System SHALL 提示用户解决冲突
4. WHEN 代码生成过程中发生错误 THEN THE System SHALL 记录详细的错误日志并向用户展示友好的错误信息
5. THE System SHALL 在代码生成前验证所有配置的完整性和一致性

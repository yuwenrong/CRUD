# 设计文档

## 概述

CRUD 代码生成系统采用元数据驱动的架构，通过用户在 Web 界面配置的元数据信息，使用模板引擎生成完整的前后端代码。系统分为三个主要层次：

1. **前端配置层**：Vue 3 应用，提供元数据配置界面
2. **后端服务层**：Spring Boot 应用，处理元数据验证、存储和代码生成
3. **代码生成层**：基于 Freemarker/Velocity 的模板引擎，生成目标代码

系统的核心设计理念是将代码生成过程抽象为"元数据 + 模板 = 代码"的模式，使得代码生成逻辑与具体的代码格式解耦。

## 架构

### 系统架构图

```mermaid
graph TB
    subgraph "前端层 - Vue 3"
        UI[配置界面]
        Preview[代码预览]
        Test[测试页面]
    end
    
    subgraph "后端层 - Spring Boot"
        API[REST API Controller]
        MetaService[元数据服务]
        GenService[代码生成服务]
        ValidService[验证服务]
        TypeMapper[类型映射器]
    end
    
    subgraph "持久化层"
        MetaDB[(元数据存储)]
        TemplateRepo[模板仓库]
    end
    
    subgraph "代码生成层"
        TemplateEngine[模板引擎<br/>Freemarker/Velocity]
        BackendGen[后端代码生成器]
        FrontendGen[前端代码生成器]
    end
    
    UI --> API
    Preview --> API
    Test --> API
    
    API --> MetaService
    API --> GenService
    API --> ValidService
    
    MetaService --> MetaDB
    GenService --> TypeMapper
    GenService --> TemplateEngine
    ValidService --> TypeMapper
    
    TemplateEngine --> TemplateRepo
    TemplateEngine --> BackendGen
    TemplateEngine --> FrontendGen
    
    BackendGen --> |生成|GeneratedCode[生成的代码文件]
    FrontendGen --> |生成|GeneratedCode
```

### 技术栈

**后端**：
- Spring Boot 3.x
- Spring Data JPA
- Freemarker 2.3.x 或 Velocity 2.3
- Maven/Gradle

**前端**：
- Vue 3 (组合式 API)
- Element Plus (UI 组件库)
- Axios (HTTP 客户端)
- Vite (构建工具)

**生成的代码技术栈**：
- 后端：Spring Boot + JPA + MySQL
- 前端：Vue 3 + Element Plus

## 组件和接口

### 1. 元数据模型

#### TableMetadata
```java
class TableMetadata {
    String tableName;           // 表名
    String tableComment;        // 表注释
    String storageEngine;       // 存储引擎 (InnoDB, MyISAM)
    List<FieldMetadata> fields; // 字段列表
    CrudConfig crudConfig;      // CRUD 配置
    FrameworkConfig frameworkConfig; // 框架配置
}
```

#### FieldMetadata
```java
class FieldMetadata {
    String fieldName;           // 字段名
    String dbType;              // 数据库类型 (VARCHAR, INT, etc.)
    String javaType;            // Java 类型 (String, Integer, etc.)
    boolean isPrimaryKey;       // 是否主键
    boolean isNullable;         // 是否可空
    String defaultValue;        // 默认值
    Integer length;             // 长度（字符串类型）
    Integer precision;          // 精度（数值类型）
    Integer scale;              // 小数位数（数值类型）
    String comment;             // 字段注释
    ValidationRule validation;  // 校验规则
}
```

#### ValidationRule
```java
class ValidationRule {
    Integer minLength;          // 最小长度
    Integer maxLength;          // 最大长度
    String pattern;             // 正则表达式
    Object minValue;            // 最小值
    Object maxValue;            // 最大值
    boolean required;           // 是否必填
}
```

#### CrudConfig
```java
class CrudConfig {
    boolean enableCreate;       // 是否生成创建操作
    boolean enableRead;         // 是否生成读取操作
    boolean enableUpdate;       // 是否生成更新操作
    boolean enableDelete;       // 是否生成删除操作
    ReadOptions readOptions;    // 读取操作选项
}

class ReadOptions {
    boolean enableSingleQuery;  // 单条查询
    boolean enableListQuery;    // 列表查询
    boolean enablePageQuery;    // 分页查询
}
```

#### FrameworkConfig
```java
class FrameworkConfig {
    String templateEngine;      // 模板引擎 (freemarker/velocity)
    String basePackage;         // 基础包路径 (com.example.demo)
    String outputDirectory;     // 输出目录
    String backendFramework;    // 后端框架 (springboot)
    String frontendFramework;   // 前端框架 (vue)
}
```

### 2. 类型映射器 (TypeMapper)

负责数据库类型到 Java 类型的映射。

```java
interface TypeMapper {
    // 获取 Java 类型
    String getJavaType(String dbType);
    
    // 获取 JPA 注解类型
    String getJpaColumnType(String dbType);
    
    // 获取 Vue 表单控件类型
    String getVueControlType(String javaType);
    
    // 验证类型映射是否有效
    boolean isValidMapping(String dbType, String javaType);
}

class DefaultTypeMapper implements TypeMapper {
    private static final Map<String, String> TYPE_MAPPING = Map.of(
        "VARCHAR", "String",
        "CHAR", "String",
        "TEXT", "String",
        "INT", "Integer",
        "BIGINT", "Long",
        "DECIMAL", "BigDecimal",
        "DOUBLE", "Double",
        "FLOAT", "Float",
        "DATE", "LocalDate",
        "DATETIME", "LocalDateTime",
        "TIMESTAMP", "LocalDateTime",
        "BOOLEAN", "Boolean",
        "TINYINT", "Boolean"
    );
    
    String getJavaType(String dbType) {
        return TYPE_MAPPING.getOrDefault(dbType.toUpperCase(), "Object");
    }
    
    // 其他方法实现...
}
```

### 3. 元数据服务 (MetadataService)

负责元数据的 CRUD 操作和持久化。

```java
interface MetadataService {
    // 保存元数据
    TableMetadata saveMetadata(TableMetadata metadata);
    
    // 获取元数据
    TableMetadata getMetadata(String id);
    
    // 列出所有元数据
    List<TableMetadata> listMetadata();
    
    // 删除元数据
    void deleteMetadata(String id);
    
    // 导出元数据为 JSON
    String exportMetadata(String id);
    
    // 导入元数据从 JSON
    TableMetadata importMetadata(String json);
}
```

### 4. 验证服务 (ValidationService)

负责元数据的验证。

```java
interface ValidationService {
    // 验证表元数据
    ValidationResult validateTableMetadata(TableMetadata metadata);
    
    // 验证字段元数据
    ValidationResult validateFieldMetadata(FieldMetadata field);
    
    // 验证表名
    ValidationResult validateTableName(String tableName);
    
    // 验证字段名
    ValidationResult validateFieldName(String fieldName);
    
    // 验证类型映射
    ValidationResult validateTypeMapping(String dbType, String javaType);
}

class ValidationResult {
    boolean isValid;
    List<String> errors;
    List<String> warnings;
}
```

验证规则：
- 表名和字段名：只能包含字母、数字和下划线，不能以数字开头
- 主键：每个表必须至少有一个主键
- 类型映射：数据库类型和 Java 类型必须兼容
- 必填字段：表名、至少一个字段、CRUD 配置、框架配置

### 5. 代码生成服务 (CodeGenerationService)

负责协调代码生成流程。

```java
interface CodeGenerationService {
    // 生成所有代码
    GenerationResult generateCode(TableMetadata metadata);
    
    // 预览生成的代码
    Map<String, String> previewCode(TableMetadata metadata);
    
    // 生成后端代码
    List<GeneratedFile> generateBackendCode(TableMetadata metadata);
    
    // 生成前端代码
    List<GeneratedFile> generateFrontendCode(TableMetadata metadata);
    
    // 生成测试页面
    GeneratedFile generateTestPage(TableMetadata metadata);
}

class GenerationResult {
    boolean success;
    List<GeneratedFile> files;
    List<String> errors;
}

class GeneratedFile {
    String fileName;
    String filePath;
    String content;
    String fileType; // entity, repository, service, controller, vue-component
}
```

### 6. 模板引擎适配器

提供统一的模板引擎接口，支持 Freemarker 和 Velocity。

```java
interface TemplateEngineAdapter {
    // 处理模板
    String processTemplate(String templateName, Map<String, Object> dataModel);
    
    // 加载模板
    void loadTemplate(String templateName, String templateContent);
}

class FreemarkerAdapter implements TemplateEngineAdapter {
    private Configuration configuration;
    
    String processTemplate(String templateName, Map<String, Object> dataModel) {
        Template template = configuration.getTemplate(templateName);
        StringWriter writer = new StringWriter();
        template.process(dataModel, writer);
        return writer.toString();
    }
}

class VelocityAdapter implements TemplateEngineAdapter {
    private VelocityEngine velocityEngine;
    
    String processTemplate(String templateName, Map<String, Object> dataModel) {
        VelocityContext context = new VelocityContext(dataModel);
        StringWriter writer = new StringWriter();
        velocityEngine.mergeTemplate(templateName, "UTF-8", context, writer);
        return writer.toString();
    }
}
```

### 7. REST API 接口

```java
@RestController
@RequestMapping("/api/metadata")
class MetadataController {
    @PostMapping
    ResponseEntity<TableMetadata> createMetadata(@RequestBody TableMetadata metadata);
    
    @GetMapping("/{id}")
    ResponseEntity<TableMetadata> getMetadata(@PathVariable String id);
    
    @GetMapping
    ResponseEntity<List<TableMetadata>> listMetadata();
    
    @PutMapping("/{id}")
    ResponseEntity<TableMetadata> updateMetadata(@PathVariable String id, @RequestBody TableMetadata metadata);
    
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteMetadata(@PathVariable String id);
    
    @PostMapping("/import")
    ResponseEntity<TableMetadata> importMetadata(@RequestBody String json);
    
    @GetMapping("/{id}/export")
    ResponseEntity<String> exportMetadata(@PathVariable String id);
}

@RestController
@RequestMapping("/api/codegen")
class CodeGenerationController {
    @PostMapping("/generate")
    ResponseEntity<GenerationResult> generateCode(@RequestBody TableMetadata metadata);
    
    @PostMapping("/preview")
    ResponseEntity<Map<String, String>> previewCode(@RequestBody TableMetadata metadata);
    
    @GetMapping("/type-mapping")
    ResponseEntity<Map<String, String>> getTypeMappings();
}

@RestController
@RequestMapping("/api/validation")
class ValidationController {
    @PostMapping("/validate")
    ResponseEntity<ValidationResult> validateMetadata(@RequestBody TableMetadata metadata);
    
    @PostMapping("/validate-table-name")
    ResponseEntity<ValidationResult> validateTableName(@RequestBody String tableName);
    
    @PostMapping("/validate-field-name")
    ResponseEntity<ValidationResult> validateFieldName(@RequestBody String fieldName);
}
```

## 数据模型

### 元数据存储

使用 JPA 实体存储元数据配置：

```java
@Entity
@Table(name = "metadata_config")
class MetadataConfigEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String tableName;
    
    @Column(columnDefinition = "TEXT")
    private String metadataJson; // 存储完整的 TableMetadata JSON
    
    @Column
    private LocalDateTime createdAt;
    
    @Column
    private LocalDateTime updatedAt;
}
```

### 模板文件结构

```
templates/
├── backend/
│   ├── entity.ftl (或 entity.vm)
│   ├── repository.ftl
│   ├── service.ftl
│   ├── service-impl.ftl
│   ├── controller.ftl
│   └── dto.ftl
└── frontend/
    ├── list.vue.ftl
    ├── form.vue.ftl
    ├── detail.vue.ftl
    ├── api.js.ftl
    └── test-page.vue.ftl
```

### 模板数据模型

传递给模板引擎的数据模型：

```java
class TemplateDataModel {
    TableMetadata table;
    String basePackage;
    String entityName;          // 实体类名 (驼峰命名)
    String entityNameLower;     // 实体类名 (首字母小写)
    List<FieldModel> fields;
    CrudConfig crudConfig;
    String primaryKeyField;
    String primaryKeyType;
}

class FieldModel {
    String fieldName;           // 字段名 (数据库格式)
    String propertyName;        // 属性名 (驼峰命名)
    String javaType;
    String dbType;
    boolean isPrimaryKey;
    boolean isNullable;
    String comment;
    ValidationRule validation;
    String jpaAnnotation;       // @Column 注解内容
    String validationAnnotation; // @NotNull, @Size 等注解
}
```

## 代码生成流程

### 生成流程图

```mermaid
sequenceDiagram
    participant User
    participant UI as Vue 前端
    participant API as REST API
    participant Valid as 验证服务
    participant Meta as 元数据服务
    participant Gen as 代码生成服务
    participant Engine as 模板引擎
    participant FS as 文件系统
    
    User->>UI: 配置元数据
    UI->>API: POST /api/validation/validate
    API->>Valid: validateMetadata()
    Valid-->>API: ValidationResult
    API-->>UI: 验证结果
    
    alt 验证失败
        UI-->>User: 显示错误信息
    else 验证成功
        UI->>API: POST /api/metadata
        API->>Meta: saveMetadata()
        Meta-->>API: 保存的元数据
        API-->>UI: 元数据 ID
        
        User->>UI: 请求预览代码
        UI->>API: POST /api/codegen/preview
        API->>Gen: previewCode()
        Gen->>Engine: processTemplate() x N
        Engine-->>Gen: 生成的代码字符串
        Gen-->>API: Map<文件名, 代码内容>
        API-->>UI: 预览内容
        UI-->>User: 显示代码预览
        
        User->>UI: 确认生成代码
        UI->>API: POST /api/codegen/generate
        API->>Gen: generateCode()
        Gen->>Engine: processTemplate() x N
        Engine-->>Gen: 生成的代码
        Gen->>FS: 写入文件
        FS-->>Gen: 写入成功
        Gen-->>API: GenerationResult
        API-->>UI: 生成结果
        UI-->>User: 显示成功信息和文件列表
    end
```

### 后端代码生成详细步骤

1. **准备数据模型**
   - 将 TableMetadata 转换为 TemplateDataModel
   - 使用 TypeMapper 完成类型映射
   - 生成驼峰命名的类名和属性名
   - 构建 JPA 注解和验证注解

2. **生成 Entity 类**
   - 使用 entity.ftl 模板
   - 包含 @Entity, @Table, @Id, @Column 注解
   - 生成所有字段的 getter/setter
   - 添加验证注解 (@NotNull, @Size, @Pattern 等)

3. **生成 Repository 接口**
   - 使用 repository.ftl 模板
   - 继承 JpaRepository<Entity, PrimaryKeyType>
   - 根据需要添加自定义查询方法

4. **生成 Service 接口和实现**
   - 使用 service.ftl 和 service-impl.ftl 模板
   - 根据 CrudConfig 生成对应的方法
   - Create: save(DTO) → Entity
   - Read: findById(ID), findAll(), findAllPaged(Pageable)
   - Update: update(ID, DTO) → Entity
   - Delete: deleteById(ID)

5. **生成 Controller 类**
   - 使用 controller.ftl 模板
   - 根据 CrudConfig 生成对应的端点
   - Create: POST /api/{entity}
   - Read: GET /api/{entity}/{id}, GET /api/{entity}, GET /api/{entity}/page
   - Update: PUT /api/{entity}/{id}
   - Delete: DELETE /api/{entity}/{id}

6. **生成 DTO 类**
   - 使用 dto.ftl 模板
   - 包含所有非主键字段
   - 添加验证注解

### 前端代码生成详细步骤

1. **生成 API 调用模块**
   - 使用 api.js.ftl 模板
   - 根据 CrudConfig 生成对应的 API 函数
   - 使用 Axios 发送 HTTP 请求

2. **生成列表页组件**
   - 使用 list.vue.ftl 模板
   - 使用 Element Plus 的 el-table 组件
   - 包含分页、搜索、删除功能
   - 链接到表单页和详情页

3. **生成表单页组件**
   - 使用 form.vue.ftl 模板
   - 根据字段类型生成对应的表单控件
   - String → el-input
   - Integer/Long/BigDecimal → el-input-number
   - LocalDate → el-date-picker
   - Boolean → el-switch
   - 添加前端验证规则
   - 支持新增和编辑模式

4. **生成详情页组件**
   - 使用 detail.vue.ftl 模板
   - 使用 el-descriptions 组件展示字段
   - 只读模式

5. **生成测试页面**
   - 使用 test-page.vue.ftl 模板
   - 集成列表、表单、详情组件
   - 提供导航和操作按钮
   - 显示 API 请求和响应日志

## 正确性属性

*属性是一个特征或行为，应该在系统的所有有效执行中保持为真——本质上是关于系统应该做什么的形式化陈述。属性作为人类可读规范和机器可验证正确性保证之间的桥梁。*


### 属性 1：表名验证规则

*对于任何*表名输入，验证函数应该接受符合数据库命名规范的表名（只包含字母、数字和下划线，不以数字开头），并拒绝不符合规范的表名

**验证需求：需求 1.2**

### 属性 2：必填字段验证

*对于任何*字段元数据，如果缺少字段名、数据库类型或主键标识，验证函数应该拒绝该字段定义

**验证需求：需求 1.5**

### 属性 3：元数据持久化往返

*对于任何*有效的表元数据，保存到存储然后读取应该返回等价的元数据对象

**验证需求：需求 1.7, 9.1**

### 属性 4：数据库类型到 Java 类型映射

*对于任何*支持的数据库类型，类型映射器应该返回对应的 Java 类型

**验证需求：需求 2.2**

### 属性 5：自定义类型映射覆盖

*对于任何*字段元数据，如果用户指定了自定义 Java 类型，生成的代码应该使用该自定义类型而不是默认映射的类型

**验证需求：需求 2.4**

### 属性 6：CRUD 操作选择性生成

*对于任何*元数据和 CRUD 配置，生成的后端代码应该包含所有启用的 CRUD 操作对应的方法和端点，并且不包含未启用的操作

**验证需求：需求 3.3, 3.4**

### 属性 7：Read 操作选项生成

*对于任何*启用了 Read 操作的 CRUD 配置，如果启用了单条查询、列表查询或分页查询选项，生成的 Service 和 Controller 应该包含相应的方法和端点

**验证需求：需求 3.5**

### 属性 8：包路径使用

*对于任何*元数据和框架配置，生成的所有 Java 文件应该使用配置中指定的基础包路径

**验证需求：需求 4.3**

### 属性 9：输出目录使用

*对于任何*元数据和框架配置，生成的所有文件应该写入到配置中指定的输出目录

**验证需求：需求 4.4**

### 属性 10：Entity 类完整性

*对于任何*表元数据，生成的 Entity 类应该包含所有字段的定义、正确的 JPA 注解（@Entity, @Table, @Id, @Column）以及所有字段的 getter 和 setter 方法

**验证需求：需求 5.2**

### 属性 11：Repository 接口正确性

*对于任何*表元数据，生成的 Repository 接口应该继承 JpaRepository，并使用正确的实体类型和主键类型作为泛型参数

**验证需求：需求 5.3**

### 属性 12：Service 方法生成

*对于任何*表元数据和 CRUD 配置，生成的 Service 接口和实现类应该包含所有启用的 CRUD 操作对应的方法

**验证需求：需求 5.4**

### 属性 13：Controller 端点生成

*对于任何*表元数据和 CRUD 配置，生成的 Controller 类应该包含所有启用的 CRUD 操作对应的 REST API 端点，并使用正确的 HTTP 方法和路径

**验证需求：需求 5.5**

### 属性 14：DTO 类字段完整性

*对于任何*表元数据，生成的 DTO 类应该包含所有非主键字段

**验证需求：需求 5.6**

### 属性 15：验证注解生成

*对于任何*带有校验规则的字段，生成的 Entity 和 DTO 类应该在该字段上包含相应的验证注解（如 @NotNull, @Size, @Pattern）

**验证需求：需求 5.7**

### 属性 16：列表页组件生成

*对于任何*启用了 Read 操作的 CRUD 配置，生成的列表页 Vue 组件应该包含数据表格元素和分页功能

**验证需求：需求 6.2**

### 属性 17：表单页组件生成

*对于任何*启用了 Create 或 Update 操作的 CRUD 配置，生成的表单页 Vue 组件应该包含所有字段的输入控件

**验证需求：需求 6.3**

### 属性 18：详情页组件生成

*对于任何*启用了 Read 操作的 CRUD 配置，生成的详情页 Vue 组件应该展示所有字段

**验证需求：需求 6.4**

### 属性 19：表单控件类型匹配

*对于任何*字段，生成的表单页应该根据字段的 Java 类型使用合适的表单控件（String→el-input, Integer/Long/BigDecimal→el-input-number, LocalDate/LocalDateTime→el-date-picker, Boolean→el-switch）

**验证需求：需求 6.5**

### 属性 20：前端验证规则生成

*对于任何*带有校验规则的字段，生成的表单页应该包含相应的前端验证规则

**验证需求：需求 6.6**

### 属性 21：API 调用代码匹配

*对于任何*元数据和 CRUD 配置，生成的前端 API 调用代码的端点路径和 HTTP 方法应该与生成的后端 Controller 端点匹配

**验证需求：需求 6.7**

### 属性 22：Vue 3 组合式 API 规范

*对于任何*生成的 Vue 组件，应该使用 Vue 3 组合式 API 的 setup 函数或 script setup 语法

**验证需求：需求 6.8**

### 属性 23：模板占位符替换

*对于任何*元数据和模板，生成的代码应该不包含未替换的模板占位符，所有占位符都应该被实际的元数据值替换

**验证需求：需求 7.4**

### 属性 24：生成代码语法正确性

*对于任何*元数据，生成的 Java 代码应该能通过 Java 编译器验证，生成的 Vue 代码应该能通过 Vue/JavaScript 解析器验证

**验证需求：需求 7.5**

### 属性 25：测试页面组件集成

*对于任何*元数据，生成的测试页面应该引用所有生成的 Vue 组件（列表页、表单页、详情页）

**验证需求：需求 8.2**

### 属性 26：JSON 序列化往返

*对于任何*有效的表元数据，序列化为 JSON 然后反序列化应该返回等价的元数据对象

**验证需求：需求 9.2, 9.3**

### 属性 27：无效 JSON 拒绝

*对于任何*格式错误或不完整的 JSON 字符串，导入操作应该拒绝该字符串并返回验证错误

**验证需求：需求 9.4**

### 属性 28：错误信息非空

*对于任何*导致验证失败或代码生成失败的操作，系统应该返回非空的错误信息

**验证需求：需求 9.5, 11.1, 11.4**

### 属性 29：预览不修改文件系统

*对于任何*元数据，执行代码预览操作后，文件系统中不应该创建或修改任何代码文件

**验证需求：需求 10.2**

### 属性 30：不完整元数据拒绝

*对于任何*缺少必填字段（表名、至少一个字段、CRUD 配置、框架配置）的元数据，验证函数应该拒绝该元数据并返回指示缺失字段的错误信息

**验证需求：需求 11.2**

## 错误处理

### 验证错误

系统在以下情况下应该返回验证错误：

1. **表名或字段名不符合命名规范**
   - 错误码：INVALID_NAME
   - 错误信息：包含具体的命名规则说明

2. **缺少必填字段**
   - 错误码：MISSING_REQUIRED_FIELD
   - 错误信息：列出所有缺失的字段

3. **字段定义冲突**
   - 错误码：FIELD_CONFLICT
   - 错误信息：描述具体的冲突（如"表中定义了多个主键"）

4. **类型映射无效**
   - 错误码：INVALID_TYPE_MAPPING
   - 错误信息：说明数据库类型和 Java 类型不兼容

5. **JSON 格式错误**
   - 错误码：INVALID_JSON_FORMAT
   - 错误信息：包含 JSON 解析错误的详细信息

### 代码生成错误

系统在以下情况下应该返回代码生成错误：

1. **模板文件缺失**
   - 错误码：TEMPLATE_NOT_FOUND
   - 错误信息：指明缺失的模板文件名
   - 处理：记录错误日志，向用户返回友好的错误信息

2. **模板处理失败**
   - 错误码：TEMPLATE_PROCESSING_ERROR
   - 错误信息：包含模板引擎的错误详情
   - 处理：记录完整的堆栈跟踪，向用户返回简化的错误信息

3. **文件写入失败**
   - 错误码：FILE_WRITE_ERROR
   - 错误信息：包含文件路径和 IO 错误详情
   - 处理：检查输出目录权限，提示用户检查文件系统

4. **生成的代码语法错误**
   - 错误码：GENERATED_CODE_SYNTAX_ERROR
   - 错误信息：包含语法错误的位置和描述
   - 处理：这表明模板有问题，应该记录详细日志供开发者修复模板

### 错误响应格式

所有 API 错误响应应该遵循统一的格式：

```json
{
  "success": false,
  "errorCode": "ERROR_CODE",
  "message": "用户友好的错误信息",
  "details": [
    "详细错误信息 1",
    "详细错误信息 2"
  ],
  "timestamp": "2024-01-01T12:00:00Z"
}
```

## 测试策略

### 双重测试方法

系统将采用单元测试和基于属性的测试相结合的方法：

**单元测试**：
- 验证特定的示例和边缘情况
- 测试组件之间的集成点
- 测试错误条件和异常处理
- 示例：测试特定的数据库类型映射（VARCHAR→String）

**基于属性的测试**：
- 验证跨所有输入的通用属性
- 通过随机化实现全面的输入覆盖
- 每个属性测试至少运行 100 次迭代
- 示例：测试所有有效的表元数据都能成功往返持久化

### 基于属性的测试配置

**测试库选择**：
- Java 后端：使用 jqwik 库进行基于属性的测试
- Vue 前端：使用 fast-check 库进行基于属性的测试

**测试标记格式**：
每个基于属性的测试必须使用注释引用其设计文档属性：

```java
// Feature: crud-code-generator, Property 3: 元数据持久化往返
@Property
void metadataPersistenceRoundTrip(@ForAll("validTableMetadata") TableMetadata metadata) {
    // 测试实现
}
```

**测试覆盖范围**：

1. **类型映射测试**（属性 4, 5）
   - 生成随机的数据库类型和字段元数据
   - 验证类型映射的正确性和自定义覆盖

2. **元数据验证测试**（属性 1, 2, 30）
   - 生成有效和无效的表名、字段名
   - 生成完整和不完整的元数据
   - 验证验证函数的正确性

3. **持久化测试**（属性 3, 26）
   - 生成随机的表元数据
   - 验证数据库往返和 JSON 往返

4. **代码生成测试**（属性 6-25）
   - 生成随机的元数据和配置组合
   - 验证生成的代码包含所有必需的元素
   - 验证生成的代码语法正确

5. **错误处理测试**（属性 27, 28）
   - 生成无效的输入
   - 验证错误信息的存在性和有用性

### 单元测试重点

单元测试应该专注于：

1. **特定的类型映射示例**
   - 测试需求 2.3 中列出的所有具体映射
   - 测试未知类型的处理（需求 2.5）

2. **边缘情况**
   - 多个主键冲突（需求 11.3）
   - 空字段列表
   - 极长的表名或字段名

3. **集成测试**
   - 测试页面生成（需求 8.1）
   - 完整的代码生成流程
   - API 端点的端到端测试

4. **模板引擎切换**
   - 验证 Freemarker 和 Velocity 都能正常工作
   - 验证生成的代码在两种引擎下一致

### 测试数据生成器

为基于属性的测试创建以下生成器：

```java
// 生成有效的表名
@Provide
Arbitrary<String> validTableNames() {
    return Arbitraries.strings()
        .withCharRange('a', 'z')
        .withCharRange('A', 'Z')
        .withCharRange('0', '9')
        .withChars('_')
        .filter(s -> !s.isEmpty() && !Character.isDigit(s.charAt(0)));
}

// 生成有效的字段元数据
@Provide
Arbitrary<FieldMetadata> validFieldMetadata() {
    return Combinators.combine(
        validFieldNames(),
        supportedDbTypes(),
        Arbitraries.of(true, false), // isPrimaryKey
        Arbitraries.of(true, false)  // isNullable
    ).as(FieldMetadata::new);
}

// 生成有效的表元数据
@Provide
Arbitrary<TableMetadata> validTableMetadata() {
    return Combinators.combine(
        validTableNames(),
        Arbitraries.defaultFor(List.class, FieldMetadata.class).filter(list -> !list.isEmpty()),
        Arbitraries.defaultFor(CrudConfig.class),
        Arbitraries.defaultFor(FrameworkConfig.class)
    ).as(TableMetadata::new);
}
```

### 代码质量验证

生成的代码应该通过以下验证：

1. **Java 代码**
   - 使用 Java Compiler API 验证语法
   - 使用 Checkstyle 验证编码规范
   - 使用 SpotBugs 检查潜在问题

2. **Vue 代码**
   - 使用 ESLint 验证语法和规范
   - 使用 Vue 编译器验证模板语法
   - 验证组件结构的完整性

3. **生成的代码测试**
   - 为生成的代码创建基本的集成测试
   - 验证生成的 CRUD 操作能够正常工作

# 元数据快照功能

## 功能说明

每次使用"一键生成"功能时，系统会自动保存当前的元数据配置作为快照，方便以后查看历史记录或恢复之前的配置。

## 主要特性

1. **自动保存**: 每次一键生成时自动创建快照
2. **历史查看**: 在前端界面查看所有历史快照
3. **快速恢复**: 一键恢复之前的元数据配置
4. **快照管理**: 可以删除不需要的快照

## 快照信息

每个快照包含以下信息：
- 表名
- 完整的元数据配置（JSON格式）
- 生成时间
- 生成类型（一键生成/仅SQL/仅文档）
- 生成状态（成功/失败）
- 输出路径
- 备注信息

## 使用方法

### 查看快照历史

在前端界面底部的"生成历史快照"卡片中可以看到最近的快照列表。

### 恢复快照

1. 在快照列表中找到要恢复的快照
2. 点击"恢复"按钮
3. 确认后，元数据配置会自动填充到表单中

### 删除快照

1. 在快照列表中找到要删除的快照
2. 点击"删除"按钮
3. 确认后，快照将被永久删除

## API 接口

### 获取最近的快照列表
```
GET /api/snapshots?limit=10
```

### 根据表名查询快照
```
GET /api/snapshots/table/{tableName}
```

### 获取快照详情
```
GET /api/snapshots/{id}
```

### 从快照恢复元数据
```
POST /api/snapshots/{id}/restore
```

### 删除快照
```
DELETE /api/snapshots/{id}
```

## 数据库表结构

快照数据存储在 `metadata_snapshot` 表中：

```sql
CREATE TABLE metadata_snapshot (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    table_name VARCHAR(255) NOT NULL,
    metadata_json TEXT NOT NULL,
    generated_at TIMESTAMP NOT NULL,
    generation_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    remark VARCHAR(500),
    output_path VARCHAR(500)
);
```

## 技术实现

- **后端**: Spring Boot + JPA
- **前端**: Vue 3 + Element Plus
- **数据存储**: H2 数据库（开发环境）
- **序列化**: Jackson JSON

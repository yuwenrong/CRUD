package com.example.CRUD.sql;

import com.example.CRUD.model.FieldMetadata;
import com.example.CRUD.model.TableMetadata;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MySQL DDL 生成器实现
 * 生成符合 MySQL 语法的 CREATE TABLE 语句
 */
@Component
public class MySqlGenerator implements SqlGenerator {
    
    @Override
    public String generateCreateTableSql(TableMetadata metadata) {
        StringBuilder sql = new StringBuilder();
        
        sql.append("CREATE TABLE `").append(metadata.getTableName()).append("` (\n");
        
        // 生成字段定义
        List<String> columnDefinitions = new ArrayList<>();
        String primaryKeyField = null;
        
        for (FieldMetadata field : metadata.getFields()) {
            columnDefinitions.add(generateColumnDefinition(field));
            
            if (field.isPrimaryKey()) {
                primaryKeyField = field.getFieldName();
            }
        }
        
        sql.append("  ").append(String.join(",\n  ", columnDefinitions));
        
        // 添加主键约束
        if (primaryKeyField != null) {
            sql.append(",\n  PRIMARY KEY (`").append(primaryKeyField).append("`)");
        }
        
        sql.append("\n)");
        
        // 添加表选项
        if (metadata.getStorageEngine() != null && !metadata.getStorageEngine().isEmpty()) {
            sql.append(" ENGINE=").append(metadata.getStorageEngine());
        } else {
            sql.append(" ENGINE=InnoDB");
        }
        
        sql.append(" DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");
        
        if (metadata.getTableComment() != null && !metadata.getTableComment().isEmpty()) {
            sql.append(" COMMENT='").append(escapeString(metadata.getTableComment())).append("'");
        }
        
        sql.append(";");
        
        return sql.toString();
    }
    
    @Override
    public String generateDropTableSql(String tableName) {
        return "DROP TABLE IF EXISTS `" + tableName + "`;";
    }
    
    @Override
    public String generateDdlScript(TableMetadata metadata, boolean includeDropTable) {
        StringBuilder script = new StringBuilder();
        
        script.append("-- ============================================\n");
        script.append("-- Table: ").append(metadata.getTableName()).append("\n");
        if (metadata.getTableComment() != null && !metadata.getTableComment().isEmpty()) {
            script.append("-- Description: ").append(metadata.getTableComment()).append("\n");
        }
        script.append("-- Generated: ").append(java.time.LocalDateTime.now()).append("\n");
        script.append("-- ============================================\n\n");
        
        if (includeDropTable) {
            script.append(generateDropTableSql(metadata.getTableName())).append("\n\n");
        }
        
        script.append(generateCreateTableSql(metadata)).append("\n");
        
        return script.toString();
    }
    
    /**
     * 生成单个字段的定义
     */
    private String generateColumnDefinition(FieldMetadata field) {
        StringBuilder def = new StringBuilder();
        
        def.append("`").append(field.getFieldName()).append("` ");
        
        // 数据类型
        def.append(generateColumnType(field));
        
        // NOT NULL 约束
        if (!field.isNullable()) {
            def.append(" NOT NULL");
        }
        
        // AUTO_INCREMENT（仅对主键且为整数类型）
        if (field.isPrimaryKey() && isIntegerType(field.getDbType())) {
            def.append(" AUTO_INCREMENT");
        }
        
        // DEFAULT 值
        if (field.getDefaultValue() != null && !field.getDefaultValue().isEmpty()) {
            if (needsQuotes(field.getDbType())) {
                def.append(" DEFAULT '").append(escapeString(field.getDefaultValue())).append("'");
            } else {
                def.append(" DEFAULT ").append(field.getDefaultValue());
            }
        }
        
        // 字段注释
        if (field.getComment() != null && !field.getComment().isEmpty()) {
            def.append(" COMMENT '").append(escapeString(field.getComment())).append("'");
        }
        
        return def.toString();
    }
    
    /**
     * 生成字段类型定义（包含长度、精度等）
     */
    private String generateColumnType(FieldMetadata field) {
        String dbType = field.getDbType().toUpperCase();
        
        // 移除类型中已有的长度定义
        int parenIndex = dbType.indexOf('(');
        if (parenIndex > 0) {
            return field.getDbType(); // 如果已经包含长度，直接使用
        }
        
        StringBuilder type = new StringBuilder(dbType);
        
        // 根据类型添加长度或精度
        switch (dbType) {
            case "VARCHAR":
            case "CHAR":
                Integer length = field.getLength();
                if (length != null && length > 0) {
                    type.append("(").append(length).append(")");
                } else {
                    type.append("(255)"); // 默认长度
                }
                break;
                
            case "DECIMAL":
            case "NUMERIC":
                Integer precision = field.getPrecision();
                Integer scale = field.getScale();
                if (precision != null && precision > 0) {
                    type.append("(").append(precision);
                    if (scale != null && scale > 0) {
                        type.append(",").append(scale);
                    }
                    type.append(")");
                } else {
                    type.append("(10,2)"); // 默认精度
                }
                break;
                
            case "INT":
            case "INTEGER":
                type.append("(11)");
                break;
                
            case "BIGINT":
                type.append("(20)");
                break;
                
            case "TINYINT":
                type.append("(4)");
                break;
                
            case "SMALLINT":
                type.append("(6)");
                break;
                
            case "MEDIUMINT":
                type.append("(9)");
                break;
        }
        
        return type.toString();
    }
    
    /**
     * 判断是否为整数类型
     */
    private boolean isIntegerType(String dbType) {
        String type = dbType.toUpperCase();
        return type.startsWith("INT") || 
               type.startsWith("BIGINT") || 
               type.startsWith("SMALLINT") || 
               type.startsWith("MEDIUMINT") || 
               type.startsWith("TINYINT");
    }
    
    /**
     * 判断默认值是否需要引号
     */
    private boolean needsQuotes(String dbType) {
        String type = dbType.toUpperCase();
        return type.startsWith("VARCHAR") || 
               type.startsWith("CHAR") || 
               type.startsWith("TEXT") || 
               type.startsWith("DATE") || 
               type.startsWith("TIME");
    }
    
    /**
     * 转义字符串中的特殊字符
     */
    private String escapeString(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("'", "''").replace("\\", "\\\\");
    }
}

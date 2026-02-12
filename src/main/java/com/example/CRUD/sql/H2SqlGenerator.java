package com.example.CRUD.sql;

import com.example.CRUD.model.FieldMetadata;
import com.example.CRUD.model.TableMetadata;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * H2 数据库 SQL 生成器
 * 生成符合 H2 语法的 DDL 语句
 */
@Slf4j
@Component
public class H2SqlGenerator implements SqlGenerator {
    
    @Override
    public String generateCreateTableSql(TableMetadata metadata) {
        StringBuilder sql = new StringBuilder();
        
        sql.append("CREATE TABLE ").append(metadata.getTableName()).append(" (\n");
        
        // 生成字段定义
        for (int i = 0; i < metadata.getFields().size(); i++) {
            FieldMetadata field = metadata.getFields().get(i);
            sql.append("  ").append(generateFieldDefinition(field));
            
            if (i < metadata.getFields().size() - 1) {
                sql.append(",\n");
            }
        }
        
        // 生成主键约束
        String primaryKeyFields = getPrimaryKeyFields(metadata);
        if (!primaryKeyFields.isEmpty()) {
            sql.append(",\n  PRIMARY KEY (").append(primaryKeyFields).append(")");
        }
        
        sql.append("\n)");
        
        return sql.toString();
    }
    
    @Override
    public String generateDropTableSql(String tableName) {
        return "DROP TABLE IF EXISTS " + tableName;
    }
    
    @Override
    public String generateDdlScript(TableMetadata metadata, boolean includeDropTable) {
        StringBuilder script = new StringBuilder();
        
        // 添加注释头
        script.append("-- ============================================\n");
        script.append("-- Table: ").append(metadata.getTableName()).append("\n");
        if (metadata.getTableComment() != null && !metadata.getTableComment().isEmpty()) {
            script.append("-- Description: ").append(metadata.getTableComment()).append("\n");
        }
        script.append("-- Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\n");
        script.append("-- Database: H2\n");
        script.append("-- ============================================\n\n");
        
        // DROP TABLE 语句
        if (includeDropTable) {
            script.append(generateDropTableSql(metadata.getTableName())).append(";\n\n");
        }
        
        // CREATE TABLE 语句
        script.append(generateCreateTableSql(metadata)).append(";\n");
        
        return script.toString();
    }
    
    /**
     * 生成字段定义
     */
    private String generateFieldDefinition(FieldMetadata field) {
        StringBuilder def = new StringBuilder();
        
        // 字段名
        def.append(field.getFieldName());
        
        // 数据类型
        def.append(" ").append(mapToH2Type(field));
        
        // NOT NULL 约束
        if (!field.isNullable()) {
            def.append(" NOT NULL");
        }
        
        // AUTO_INCREMENT (只用于主键)
        if (field.isPrimaryKey() && isAutoIncrementType(field.getDbType())) {
            def.append(" AUTO_INCREMENT");
        }
        
        // DEFAULT 值
        if (field.getDefaultValue() != null && !field.getDefaultValue().isEmpty()) {
            def.append(" DEFAULT ").append(formatDefaultValue(field));
        }
        
        return def.toString();
    }
    
    /**
     * 映射到 H2 数据类型
     */
    private String mapToH2Type(FieldMetadata field) {
        String dbType = field.getDbType().toUpperCase();
        
        switch (dbType) {
            case "VARCHAR":
            case "CHAR":
                int length = field.getLength() != null ? field.getLength() : 255;
                return "VARCHAR(" + length + ")";
                
            case "TEXT":
            case "LONGTEXT":
            case "MEDIUMTEXT":
                return "CLOB";
                
            case "INT":
            case "INTEGER":
                return "INT";
                
            case "BIGINT":
                return "BIGINT";
                
            case "TINYINT":
                return "TINYINT";
                
            case "SMALLINT":
                return "SMALLINT";
                
            case "DECIMAL":
            case "NUMERIC":
                int precision = field.getPrecision() != null ? field.getPrecision() : 10;
                int scale = field.getScale() != null ? field.getScale() : 2;
                return "DECIMAL(" + precision + "," + scale + ")";
                
            case "DOUBLE":
                return "DOUBLE";
                
            case "FLOAT":
                return "REAL";
                
            case "DATE":
                return "DATE";
                
            case "DATETIME":
            case "TIMESTAMP":
                return "TIMESTAMP";
                
            case "TIME":
                return "TIME";
                
            case "BOOLEAN":
            case "BOOL":
                return "BOOLEAN";
                
            case "BLOB":
                return "BLOB";
                
            default:
                log.warn("Unknown database type: {}, using VARCHAR(255)", dbType);
                return "VARCHAR(255)";
        }
    }
    
    /**
     * 判断是否为自增类型
     */
    private boolean isAutoIncrementType(String dbType) {
        String type = dbType.toUpperCase();
        return type.equals("INT") || type.equals("INTEGER") || 
               type.equals("BIGINT") || type.equals("SMALLINT");
    }
    
    /**
     * 格式化默认值
     */
    private String formatDefaultValue(FieldMetadata field) {
        String defaultValue = field.getDefaultValue();
        String dbType = field.getDbType().toUpperCase();
        
        // 数值类型不需要引号
        if (dbType.contains("INT") || dbType.equals("DECIMAL") || 
            dbType.equals("DOUBLE") || dbType.equals("FLOAT") || 
            dbType.equals("BOOLEAN")) {
            return defaultValue;
        }
        
        // 字符串和日期类型需要引号
        if (defaultValue.startsWith("'") && defaultValue.endsWith("'")) {
            return defaultValue;
        }
        
        return "'" + defaultValue.replace("'", "''") + "'";
    }
    
    /**
     * 获取主键字段列表
     */
    private String getPrimaryKeyFields(TableMetadata metadata) {
        StringBuilder fields = new StringBuilder();
        
        for (FieldMetadata field : metadata.getFields()) {
            if (field.isPrimaryKey()) {
                if (fields.length() > 0) {
                    fields.append(", ");
                }
                fields.append(field.getFieldName());
            }
        }
        
        return fields.toString();
    }
}

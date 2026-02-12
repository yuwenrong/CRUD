package com.example.CRUD.mapper;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 默认类型映射器实现
 * 提供数据库类型到 Java 类型、JPA 列类型和 Vue 表单控件类型的默认映射规则
 */
@Component
public class DefaultTypeMapper implements TypeMapper {
    
    // 数据库类型到 Java 类型的映射
    private static final Map<String, String> DB_TO_JAVA_TYPE_MAPPING = new HashMap<>();
    
    // 数据库类型到 JPA 列类型的映射
    private static final Map<String, String> DB_TO_JPA_COLUMN_TYPE_MAPPING = new HashMap<>();
    
    // Java 类型到 Vue 表单控件类型的映射
    private static final Map<String, String> JAVA_TO_VUE_CONTROL_TYPE_MAPPING = new HashMap<>();
    
    static {
        // 初始化数据库类型到 Java 类型的映射
        DB_TO_JAVA_TYPE_MAPPING.put("VARCHAR", "String");
        DB_TO_JAVA_TYPE_MAPPING.put("CHAR", "String");
        DB_TO_JAVA_TYPE_MAPPING.put("TEXT", "String");
        DB_TO_JAVA_TYPE_MAPPING.put("LONGTEXT", "String");
        DB_TO_JAVA_TYPE_MAPPING.put("MEDIUMTEXT", "String");
        DB_TO_JAVA_TYPE_MAPPING.put("TINYTEXT", "String");
        DB_TO_JAVA_TYPE_MAPPING.put("INT", "Integer");
        DB_TO_JAVA_TYPE_MAPPING.put("INTEGER", "Integer");
        DB_TO_JAVA_TYPE_MAPPING.put("TINYINT", "Boolean");
        DB_TO_JAVA_TYPE_MAPPING.put("SMALLINT", "Integer");
        DB_TO_JAVA_TYPE_MAPPING.put("MEDIUMINT", "Integer");
        DB_TO_JAVA_TYPE_MAPPING.put("BIGINT", "Long");
        DB_TO_JAVA_TYPE_MAPPING.put("DECIMAL", "BigDecimal");
        DB_TO_JAVA_TYPE_MAPPING.put("NUMERIC", "BigDecimal");
        DB_TO_JAVA_TYPE_MAPPING.put("DOUBLE", "Double");
        DB_TO_JAVA_TYPE_MAPPING.put("FLOAT", "Float");
        DB_TO_JAVA_TYPE_MAPPING.put("REAL", "Float");
        DB_TO_JAVA_TYPE_MAPPING.put("DATE", "LocalDate");
        DB_TO_JAVA_TYPE_MAPPING.put("DATETIME", "LocalDateTime");
        DB_TO_JAVA_TYPE_MAPPING.put("TIMESTAMP", "LocalDateTime");
        DB_TO_JAVA_TYPE_MAPPING.put("TIME", "LocalTime");
        DB_TO_JAVA_TYPE_MAPPING.put("BOOLEAN", "Boolean");
        DB_TO_JAVA_TYPE_MAPPING.put("BIT", "Boolean");
        DB_TO_JAVA_TYPE_MAPPING.put("BLOB", "byte[]");
        DB_TO_JAVA_TYPE_MAPPING.put("LONGBLOB", "byte[]");
        DB_TO_JAVA_TYPE_MAPPING.put("MEDIUMBLOB", "byte[]");
        DB_TO_JAVA_TYPE_MAPPING.put("TINYBLOB", "byte[]");
        
        // 初始化数据库类型到 JPA 列类型的映射
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("VARCHAR", "VARCHAR");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("CHAR", "CHAR");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("TEXT", "TEXT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("LONGTEXT", "LONGTEXT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("MEDIUMTEXT", "MEDIUMTEXT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("TINYTEXT", "TINYTEXT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("INT", "INT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("INTEGER", "INT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("TINYINT", "TINYINT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("SMALLINT", "SMALLINT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("MEDIUMINT", "MEDIUMINT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("BIGINT", "BIGINT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("DECIMAL", "DECIMAL");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("NUMERIC", "NUMERIC");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("DOUBLE", "DOUBLE");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("FLOAT", "FLOAT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("REAL", "REAL");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("DATE", "DATE");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("DATETIME", "DATETIME");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("TIMESTAMP", "TIMESTAMP");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("TIME", "TIME");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("BOOLEAN", "BOOLEAN");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("BIT", "BIT");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("BLOB", "BLOB");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("LONGBLOB", "LONGBLOB");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("MEDIUMBLOB", "MEDIUMBLOB");
        DB_TO_JPA_COLUMN_TYPE_MAPPING.put("TINYBLOB", "TINYBLOB");
        
        // 初始化 Java 类型到 Vue 表单控件类型的映射
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("String", "el-input");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("Integer", "el-input-number");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("Long", "el-input-number");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("BigDecimal", "el-input-number");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("Double", "el-input-number");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("Float", "el-input-number");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("LocalDate", "el-date-picker");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("LocalDateTime", "el-date-picker");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("LocalTime", "el-time-picker");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("Boolean", "el-switch");
        JAVA_TO_VUE_CONTROL_TYPE_MAPPING.put("byte[]", "el-upload");
    }
    
    @Override
    public String getJavaType(String dbType) {
        if (dbType == null || dbType.trim().isEmpty()) {
            return "Object";
        }
        
        // 转换为大写并去除空格
        String normalizedDbType = dbType.trim().toUpperCase();
        
        // 处理带长度或精度的类型，如 VARCHAR(255), DECIMAL(10,2)
        int parenIndex = normalizedDbType.indexOf('(');
        if (parenIndex > 0) {
            normalizedDbType = normalizedDbType.substring(0, parenIndex);
        }
        
        return DB_TO_JAVA_TYPE_MAPPING.getOrDefault(normalizedDbType, "Object");
    }
    
    @Override
    public String getJpaColumnType(String dbType) {
        if (dbType == null || dbType.trim().isEmpty()) {
            return "VARCHAR";
        }
        
        // 转换为大写并去除空格
        String normalizedDbType = dbType.trim().toUpperCase();
        
        // 处理带长度或精度的类型，如 VARCHAR(255), DECIMAL(10,2)
        int parenIndex = normalizedDbType.indexOf('(');
        if (parenIndex > 0) {
            normalizedDbType = normalizedDbType.substring(0, parenIndex);
        }
        
        return DB_TO_JPA_COLUMN_TYPE_MAPPING.getOrDefault(normalizedDbType, "VARCHAR");
    }
    
    @Override
    public String getVueControlType(String javaType) {
        if (javaType == null || javaType.trim().isEmpty()) {
            return "el-input";
        }
        
        return JAVA_TO_VUE_CONTROL_TYPE_MAPPING.getOrDefault(javaType.trim(), "el-input");
    }
    
    @Override
    public boolean isValidMapping(String dbType, String javaType) {
        if (dbType == null || dbType.trim().isEmpty() || javaType == null || javaType.trim().isEmpty()) {
            return false;
        }
        
        // 获取默认映射的 Java 类型
        String defaultJavaType = getJavaType(dbType);
        
        // 如果用户指定的 Java 类型与默认映射相同，则有效
        if (defaultJavaType.equals(javaType.trim())) {
            return true;
        }
        
        // 允许用户自定义类型映射覆盖（需求 2.4）
        // 只要 Java 类型不是 "Object"（未知类型），就认为是有效的自定义映射
        return !javaType.trim().equals("Object");
    }
}

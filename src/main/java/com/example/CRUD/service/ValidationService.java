package com.example.CRUD.service;

import com.example.CRUD.model.FieldMetadata;
import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.model.ValidationResult;

/**
 * 验证服务接口
 * 负责元数据的验证，包括表名、字段名、类型映射等
 */
public interface ValidationService {
    
    /**
     * 验证表元数据
     * 
     * @param metadata 表元数据
     * @return 验证结果
     */
    ValidationResult validateTableMetadata(TableMetadata metadata);
    
    /**
     * 验证字段元数据
     * 
     * @param field 字段元数据
     * @return 验证结果
     */
    ValidationResult validateFieldMetadata(FieldMetadata field);
    
    /**
     * 验证表名
     * 
     * @param tableName 表名
     * @return 验证结果
     */
    ValidationResult validateTableName(String tableName);
    
    /**
     * 验证字段名
     * 
     * @param fieldName 字段名
     * @return 验证结果
     */
    ValidationResult validateFieldName(String fieldName);
    
    /**
     * 验证类型映射
     * 
     * @param dbType 数据库类型
     * @param javaType Java 类型
     * @return 验证结果
     */
    ValidationResult validateTypeMapping(String dbType, String javaType);
}

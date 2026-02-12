package com.example.CRUD.service.impl;

import com.example.CRUD.mapper.TypeMapper;
import com.example.CRUD.model.FieldMetadata;
import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.model.ValidationResult;
import com.example.CRUD.service.ValidationService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 默认验证服务实现
 * 实现表名、字段名、类型映射等验证逻辑
 */
@Service
public class DefaultValidationService implements ValidationService {
    
    // 表名和字段名的命名规范：只能包含字母、数字和下划线，不能以数字开头
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");
    
    private final TypeMapper typeMapper;
    
    public DefaultValidationService(TypeMapper typeMapper) {
        this.typeMapper = typeMapper;
    }
    
    @Override
    public ValidationResult validateTableMetadata(TableMetadata metadata) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        // 验证表名
        if (metadata.getTableName() == null || metadata.getTableName().trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            ValidationResult tableNameResult = validateTableName(metadata.getTableName());
            if (!tableNameResult.isValid()) {
                errors.addAll(tableNameResult.getErrors());
            }
        }
        
        // 验证字段列表
        if (metadata.getFields() == null || metadata.getFields().isEmpty()) {
            errors.add("至少需要定义一个字段");
        } else {
            // 验证每个字段
            for (int i = 0; i < metadata.getFields().size(); i++) {
                FieldMetadata field = metadata.getFields().get(i);
                ValidationResult fieldResult = validateFieldMetadata(field);
                if (!fieldResult.isValid()) {
                    for (String error : fieldResult.getErrors()) {
                        errors.add("字段 " + (i + 1) + ": " + error);
                    }
                }
                warnings.addAll(fieldResult.getWarnings());
            }
            
            // 验证主键
            long primaryKeyCount = metadata.getFields().stream()
                    .filter(FieldMetadata::isPrimaryKey)
                    .count();
            
            if (primaryKeyCount == 0) {
                errors.add("至少需要定义一个主键字段");
            } else if (primaryKeyCount > 1) {
                errors.add("不能定义多个主键字段（当前有 " + primaryKeyCount + " 个主键）");
            }
        }
        
        // 验证 CRUD 配置
        if (metadata.getCrudConfig() == null) {
            errors.add("CRUD 配置不能为空");
        }
        
        // 验证框架配置
        if (metadata.getFrameworkConfig() == null) {
            errors.add("框架配置不能为空");
        }
        
        return ValidationResult.builder()
                .isValid(errors.isEmpty())
                .errors(errors)
                .warnings(warnings)
                .build();
    }
    
    @Override
    public ValidationResult validateFieldMetadata(FieldMetadata field) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        // 验证字段名
        if (field.getFieldName() == null || field.getFieldName().trim().isEmpty()) {
            errors.add("字段名不能为空");
        } else {
            ValidationResult fieldNameResult = validateFieldName(field.getFieldName());
            if (!fieldNameResult.isValid()) {
                errors.addAll(fieldNameResult.getErrors());
            }
        }
        
        // 验证数据库类型
        if (field.getDbType() == null || field.getDbType().trim().isEmpty()) {
            errors.add("数据库类型不能为空");
        }
        
        // 验证类型映射
        if (field.getDbType() != null && field.getJavaType() != null) {
            ValidationResult typeMappingResult = validateTypeMapping(field.getDbType(), field.getJavaType());
            if (!typeMappingResult.isValid()) {
                errors.addAll(typeMappingResult.getErrors());
            }
            warnings.addAll(typeMappingResult.getWarnings());
        }
        
        return ValidationResult.builder()
                .isValid(errors.isEmpty())
                .errors(errors)
                .warnings(warnings)
                .build();
    }
    
    @Override
    public ValidationResult validateTableName(String tableName) {
        if (tableName == null || tableName.trim().isEmpty()) {
            return ValidationResult.failure("表名不能为空");
        }
        
        String trimmedName = tableName.trim();
        
        if (!NAME_PATTERN.matcher(trimmedName).matches()) {
            return ValidationResult.failure(
                    "表名不符合命名规范：只能包含字母、数字和下划线，且不能以数字开头"
            );
        }
        
        return ValidationResult.success();
    }
    
    @Override
    public ValidationResult validateFieldName(String fieldName) {
        if (fieldName == null || fieldName.trim().isEmpty()) {
            return ValidationResult.failure("字段名不能为空");
        }
        
        String trimmedName = fieldName.trim();
        
        if (!NAME_PATTERN.matcher(trimmedName).matches()) {
            return ValidationResult.failure(
                    "字段名不符合命名规范：只能包含字母、数字和下划线，且不能以数字开头"
            );
        }
        
        return ValidationResult.success();
    }
    
    @Override
    public ValidationResult validateTypeMapping(String dbType, String javaType) {
        if (dbType == null || dbType.trim().isEmpty()) {
            return ValidationResult.failure("数据库类型不能为空");
        }
        
        if (javaType == null || javaType.trim().isEmpty()) {
            return ValidationResult.failure("Java 类型不能为空");
        }
        
        // 使用 TypeMapper 验证类型映射
        if (!typeMapper.isValidMapping(dbType, javaType)) {
            return ValidationResult.failure(
                    "类型映射无效：数据库类型 " + dbType + " 和 Java 类型 " + javaType + " 不兼容"
            );
        }
        
        // 检查是否使用了自定义类型映射
        String defaultJavaType = typeMapper.getJavaType(dbType);
        if (!defaultJavaType.equals(javaType.trim())) {
            ValidationResult result = ValidationResult.success();
            result.addWarning(
                    "使用了自定义类型映射：" + dbType + " -> " + javaType + 
                    "（默认映射为 " + defaultJavaType + "）"
            );
            return result;
        }
        
        return ValidationResult.success();
    }
}

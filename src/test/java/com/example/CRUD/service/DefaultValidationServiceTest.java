package com.example.CRUD.service;

import com.example.CRUD.mapper.DefaultTypeMapper;
import com.example.CRUD.mapper.TypeMapper;
import com.example.CRUD.model.*;
import com.example.CRUD.service.impl.DefaultValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DefaultValidationService 单元测试
 * 测试验证服务的各种场景
 */
class DefaultValidationServiceTest {
    
    private ValidationService validationService;
    private TypeMapper typeMapper;
    
    @BeforeEach
    void setUp() {
        typeMapper = new DefaultTypeMapper();
        validationService = new DefaultValidationService(typeMapper);
    }
    
    // ========== 表名验证测试 ==========
    
    @Test
    void testValidateTableName_Valid() {
        ValidationResult result = validationService.validateTableName("user_table");
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
    
    @Test
    void testValidateTableName_ValidWithUnderscore() {
        ValidationResult result = validationService.validateTableName("_user_table");
        assertTrue(result.isValid());
    }
    
    @Test
    void testValidateTableName_ValidMixedCase() {
        ValidationResult result = validationService.validateTableName("UserTable123");
        assertTrue(result.isValid());
    }
    
    @Test
    void testValidateTableName_Empty() {
        ValidationResult result = validationService.validateTableName("");
        assertFalse(result.isValid());
        assertFalse(result.getErrors().isEmpty());
        assertTrue(result.getErrors().get(0).contains("不能为空"));
    }
    
    @Test
    void testValidateTableName_Null() {
        ValidationResult result = validationService.validateTableName(null);
        assertFalse(result.isValid());
        assertFalse(result.getErrors().isEmpty());
    }
    
    @Test
    void testValidateTableName_StartsWithNumber() {
        ValidationResult result = validationService.validateTableName("123_table");
        assertFalse(result.isValid());
        assertTrue(result.getErrors().get(0).contains("命名规范"));
    }
    
    @Test
    void testValidateTableName_ContainsSpecialChars() {
        ValidationResult result = validationService.validateTableName("user-table");
        assertFalse(result.isValid());
        assertTrue(result.getErrors().get(0).contains("命名规范"));
    }
    
    @Test
    void testValidateTableName_ContainsSpace() {
        ValidationResult result = validationService.validateTableName("user table");
        assertFalse(result.isValid());
    }
    
    // ========== 字段名验证测试 ==========
    
    @Test
    void testValidateFieldName_Valid() {
        ValidationResult result = validationService.validateFieldName("user_id");
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
    
    @Test
    void testValidateFieldName_Empty() {
        ValidationResult result = validationService.validateFieldName("");
        assertFalse(result.isValid());
        assertTrue(result.getErrors().get(0).contains("不能为空"));
    }
    
    @Test
    void testValidateFieldName_StartsWithNumber() {
        ValidationResult result = validationService.validateFieldName("1st_field");
        assertFalse(result.isValid());
        assertTrue(result.getErrors().get(0).contains("命名规范"));
    }
    
    // ========== 类型映射验证测试 ==========
    
    @Test
    void testValidateTypeMapping_ValidDefaultMapping() {
        ValidationResult result = validationService.validateTypeMapping("VARCHAR", "String");
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
    
    @Test
    void testValidateTypeMapping_ValidCustomMapping() {
        ValidationResult result = validationService.validateTypeMapping("VARCHAR", "CustomType");
        assertTrue(result.isValid());
        assertFalse(result.getWarnings().isEmpty());
        assertTrue(result.getWarnings().get(0).contains("自定义类型映射"));
    }
    
    @Test
    void testValidateTypeMapping_EmptyDbType() {
        ValidationResult result = validationService.validateTypeMapping("", "String");
        assertFalse(result.isValid());
        assertTrue(result.getErrors().get(0).contains("数据库类型不能为空"));
    }
    
    @Test
    void testValidateTypeMapping_EmptyJavaType() {
        ValidationResult result = validationService.validateTypeMapping("VARCHAR", "");
        assertFalse(result.isValid());
        assertTrue(result.getErrors().get(0).contains("Java 类型不能为空"));
    }
    
    @Test
    void testValidateTypeMapping_InvalidMapping() {
        ValidationResult result = validationService.validateTypeMapping("VARCHAR", "Object");
        assertFalse(result.isValid());
        assertTrue(result.getErrors().get(0).contains("类型映射无效"));
    }
    
    // ========== 字段元数据验证测试 ==========
    
    @Test
    void testValidateFieldMetadata_Valid() {
        FieldMetadata field = FieldMetadata.builder()
                .fieldName("user_id")
                .dbType("BIGINT")
                .javaType("Long")
                .isPrimaryKey(true)
                .isNullable(false)
                .build();
        
        ValidationResult result = validationService.validateFieldMetadata(field);
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
    
    @Test
    void testValidateFieldMetadata_MissingFieldName() {
        FieldMetadata field = FieldMetadata.builder()
                .dbType("VARCHAR")
                .javaType("String")
                .build();
        
        ValidationResult result = validationService.validateFieldMetadata(field);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("字段名不能为空")));
    }
    
    @Test
    void testValidateFieldMetadata_MissingDbType() {
        FieldMetadata field = FieldMetadata.builder()
                .fieldName("username")
                .javaType("String")
                .build();
        
        ValidationResult result = validationService.validateFieldMetadata(field);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("数据库类型不能为空")));
    }
    
    @Test
    void testValidateFieldMetadata_InvalidFieldName() {
        FieldMetadata field = FieldMetadata.builder()
                .fieldName("123invalid")
                .dbType("VARCHAR")
                .javaType("String")
                .build();
        
        ValidationResult result = validationService.validateFieldMetadata(field);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("命名规范")));
    }
    
    // ========== 表元数据验证测试 ==========
    
    @Test
    void testValidateTableMetadata_Valid() {
        TableMetadata metadata = createValidTableMetadata();
        
        ValidationResult result = validationService.validateTableMetadata(metadata);
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
    
    @Test
    void testValidateTableMetadata_MissingTableName() {
        TableMetadata metadata = createValidTableMetadata();
        metadata.setTableName(null);
        
        ValidationResult result = validationService.validateTableMetadata(metadata);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("表名不能为空")));
    }
    
    @Test
    void testValidateTableMetadata_EmptyFields() {
        TableMetadata metadata = createValidTableMetadata();
        metadata.setFields(new ArrayList<>());
        
        ValidationResult result = validationService.validateTableMetadata(metadata);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("至少需要定义一个字段")));
    }
    
    @Test
    void testValidateTableMetadata_NullFields() {
        TableMetadata metadata = createValidTableMetadata();
        metadata.setFields(null);
        
        ValidationResult result = validationService.validateTableMetadata(metadata);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("至少需要定义一个字段")));
    }
    
    @Test
    void testValidateTableMetadata_NoPrimaryKey() {
        TableMetadata metadata = createValidTableMetadata();
        metadata.getFields().forEach(f -> f.setPrimaryKey(false));
        
        ValidationResult result = validationService.validateTableMetadata(metadata);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("至少需要定义一个主键字段")));
    }
    
    @Test
    void testValidateTableMetadata_MultiplePrimaryKeys() {
        TableMetadata metadata = createValidTableMetadata();
        // 添加第二个主键字段
        FieldMetadata secondPrimaryKey = FieldMetadata.builder()
                .fieldName("secondary_id")
                .dbType("BIGINT")
                .javaType("Long")
                .isPrimaryKey(true)
                .build();
        metadata.getFields().add(secondPrimaryKey);
        
        ValidationResult result = validationService.validateTableMetadata(metadata);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("不能定义多个主键字段")));
    }
    
    @Test
    void testValidateTableMetadata_MissingCrudConfig() {
        TableMetadata metadata = createValidTableMetadata();
        metadata.setCrudConfig(null);
        
        ValidationResult result = validationService.validateTableMetadata(metadata);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("CRUD 配置不能为空")));
    }
    
    @Test
    void testValidateTableMetadata_MissingFrameworkConfig() {
        TableMetadata metadata = createValidTableMetadata();
        metadata.setFrameworkConfig(null);
        
        ValidationResult result = validationService.validateTableMetadata(metadata);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("框架配置不能为空")));
    }
    
    @Test
    void testValidateTableMetadata_InvalidFieldInList() {
        TableMetadata metadata = createValidTableMetadata();
        // 添加一个无效字段
        FieldMetadata invalidField = FieldMetadata.builder()
                .fieldName("123invalid")
                .dbType("VARCHAR")
                .javaType("String")
                .build();
        metadata.getFields().add(invalidField);
        
        ValidationResult result = validationService.validateTableMetadata(metadata);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.contains("字段") && e.contains("命名规范")));
    }
    
    // ========== 边缘情况测试 ==========
    
    @Test
    void testValidateTableName_VeryLongName() {
        String longName = "a".repeat(1000);
        ValidationResult result = validationService.validateTableName(longName);
        assertTrue(result.isValid()); // 长度验证不在当前需求范围内
    }
    
    @Test
    void testValidateFieldName_VeryLongName() {
        String longName = "field_" + "a".repeat(1000);
        ValidationResult result = validationService.validateFieldName(longName);
        assertTrue(result.isValid()); // 长度验证不在当前需求范围内
    }
    
    @Test
    void testValidateTableName_WithWhitespace() {
        ValidationResult result = validationService.validateTableName("  valid_table  ");
        assertTrue(result.isValid()); // 应该自动 trim
    }
    
    // ========== 辅助方法 ==========
    
    private TableMetadata createValidTableMetadata() {
        FieldMetadata idField = FieldMetadata.builder()
                .fieldName("id")
                .dbType("BIGINT")
                .javaType("Long")
                .isPrimaryKey(true)
                .isNullable(false)
                .build();
        
        FieldMetadata nameField = FieldMetadata.builder()
                .fieldName("name")
                .dbType("VARCHAR")
                .javaType("String")
                .isPrimaryKey(false)
                .isNullable(false)
                .build();
        
        CrudConfig crudConfig = CrudConfig.builder()
                .enableCreate(true)
                .enableRead(true)
                .enableUpdate(true)
                .enableDelete(true)
                .build();
        
        FrameworkConfig frameworkConfig = FrameworkConfig.builder()
                .templateEngine("freemarker")
                .basePackage("com.example.demo")
                .outputDirectory("./output")
                .build();
        
        return TableMetadata.builder()
                .tableName("user_table")
                .tableComment("用户表")
                .storageEngine("InnoDB")
                .fields(new ArrayList<>(List.of(idField, nameField)))
                .crudConfig(crudConfig)
                .frameworkConfig(frameworkConfig)
                .build();
    }
}

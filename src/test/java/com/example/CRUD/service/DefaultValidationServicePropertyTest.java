package com.example.CRUD.service;

import com.example.CRUD.mapper.DefaultTypeMapper;
import com.example.CRUD.mapper.TypeMapper;
import com.example.CRUD.model.*;
import com.example.CRUD.service.impl.DefaultValidationService;
import net.jqwik.api.*;

import java.util.ArrayList;
import java.util.List;

/**
 * DefaultValidationService 属性测试
 * 使用 jqwik 进行基于属性的测试
 */
class DefaultValidationServicePropertyTest {
    
    private final TypeMapper typeMapper = new DefaultTypeMapper();
    private final ValidationService validationService = new DefaultValidationService(typeMapper);
    
    // ========== 属性 1：表名验证规则 ==========
    
    /**
     * Feature: crud-code-generator, Property 1: 表名验证规则
     * **Validates: Requirements 1.2**
     * 
     * 对于任何表名输入，验证函数应该接受符合数据库命名规范的表名
     * （只包含字母、数字和下划线，不以数字开头），并拒绝不符合规范的表名
     */
    @Property
    void validTableNamesShouldBeAccepted(@ForAll("validTableNames") String tableName) {
        ValidationResult result = validationService.validateTableName(tableName);
        Assertions.assertTrue(result.isValid(), 
            "Valid table name should be accepted: " + tableName);
        Assertions.assertTrue(result.getErrors().isEmpty(),
            "Valid table name should have no errors");
    }
    
    /**
     * Feature: crud-code-generator, Property 1: 表名验证规则
     * **Validates: Requirements 1.2**
     * 
     * 对于任何不符合命名规范的表名，验证函数应该拒绝
     */
    @Property
    void invalidTableNamesShouldBeRejected(@ForAll("invalidTableNames") String tableName) {
        ValidationResult result = validationService.validateTableName(tableName);
        Assertions.assertFalse(result.isValid(),
            "Invalid table name should be rejected: " + tableName);
        Assertions.assertFalse(result.getErrors().isEmpty(),
            "Invalid table name should have error messages");
    }
    
    // ========== 属性 2：必填字段验证 ==========
    
    /**
     * Feature: crud-code-generator, Property 2: 必填字段验证
     * **Validates: Requirements 1.5**
     * 
     * 对于任何字段元数据，如果缺少字段名、数据库类型或主键标识，
     * 验证函数应该拒绝该字段定义
     */
    @Property
    void fieldMetadataMissingRequiredFieldsShouldBeRejected(
            @ForAll("fieldMetadataWithMissingFields") FieldMetadata field) {
        ValidationResult result = validationService.validateFieldMetadata(field);
        Assertions.assertFalse(result.isValid(),
            "Field metadata with missing required fields should be rejected");
        Assertions.assertFalse(result.getErrors().isEmpty(),
            "Should have error messages for missing fields");
    }
    
    /**
     * Feature: crud-code-generator, Property 2: 必填字段验证
     * **Validates: Requirements 1.5**
     * 
     * 对于任何包含所有必填字段的字段元数据，验证函数应该接受
     */
    @Property
    void fieldMetadataWithAllRequiredFieldsShouldBeAccepted(
            @ForAll("validFieldMetadata") FieldMetadata field) {
        ValidationResult result = validationService.validateFieldMetadata(field);
        Assertions.assertTrue(result.isValid(),
            "Field metadata with all required fields should be accepted");
    }
    
    // ========== 属性 30：不完整元数据拒绝 ==========
    
    /**
     * Feature: crud-code-generator, Property 30: 不完整元数据拒绝
     * **Validates: Requirements 11.2**
     * 
     * 对于任何缺少必填字段（表名、至少一个字段、CRUD 配置、框架配置）的元数据，
     * 验证函数应该拒绝该元数据并返回指示缺失字段的错误信息
     */
    @Property
    void incompleteTableMetadataShouldBeRejected(
            @ForAll("incompleteTableMetadata") TableMetadata metadata) {
        ValidationResult result = validationService.validateTableMetadata(metadata);
        Assertions.assertFalse(result.isValid(),
            "Incomplete table metadata should be rejected");
        Assertions.assertFalse(result.getErrors().isEmpty(),
            "Should have error messages indicating missing fields");
    }
    
    /**
     * Feature: crud-code-generator, Property 30: 不完整元数据拒绝
     * **Validates: Requirements 11.2**
     * 
     * 对于任何完整的表元数据，验证函数应该接受
     */
    @Property
    void completeTableMetadataShouldBeAccepted(
            @ForAll("validTableMetadata") TableMetadata metadata) {
        ValidationResult result = validationService.validateTableMetadata(metadata);
        Assertions.assertTrue(result.isValid(),
            "Complete table metadata should be accepted: " + result.getErrors());
    }
    
    // ========== 数据生成器 ==========
    
    /**
     * 生成有效的表名
     * 规则：只包含字母、数字和下划线，不以数字开头
     */
    @Provide
    Arbitrary<String> validTableNames() {
        // 第一个字符：字母或下划线
        Arbitrary<Character> firstChar = Arbitraries.oneOf(
            Arbitraries.chars().range('a', 'z'),
            Arbitraries.chars().range('A', 'Z'),
            Arbitraries.just('_')
        );
        
        // 后续字符：字母、数字或下划线
        Arbitrary<String> restChars = Arbitraries.strings()
            .withCharRange('a', 'z')
            .withCharRange('A', 'Z')
            .withCharRange('0', '9')
            .withChars('_')
            .ofMinLength(0)
            .ofMaxLength(50);
        
        return Combinators.combine(firstChar, restChars)
            .as((first, rest) -> first + rest);
    }
    
    /**
     * 生成无效的表名
     * 包括：以数字开头、包含特殊字符、空字符串等
     */
    @Provide
    Arbitrary<String> invalidTableNames() {
        return Arbitraries.oneOf(
            // 以数字开头
            Arbitraries.strings()
                .withCharRange('0', '9')
                .ofMinLength(1)
                .ofMaxLength(1)
                .flatMap(digit -> Arbitraries.strings()
                    .withCharRange('a', 'z')
                    .withCharRange('0', '9')
                    .ofMinLength(0)
                    .ofMaxLength(10)
                    .map(rest -> digit + rest)),
            
            // 包含特殊字符
            Arbitraries.strings()
                .withCharRange('a', 'z')
                .withChars('-', '.', ' ', '@', '#', '$', '%')
                .ofMinLength(1)
                .ofMaxLength(20)
                .filter(s -> s.contains("-") || s.contains(".") || s.contains(" ") 
                    || s.contains("@") || s.contains("#") || s.contains("$") || s.contains("%")),
            
            // 空字符串
            Arbitraries.just(""),
            
            // 只包含空格
            Arbitraries.strings().withChars(' ').ofMinLength(1).ofMaxLength(5)
        );
    }
    
    /**
     * 生成有效的字段名
     */
    @Provide
    Arbitrary<String> validFieldNames() {
        return validTableNames(); // 字段名规则与表名相同
    }
    
    /**
     * 生成支持的数据库类型
     */
    @Provide
    Arbitrary<String> supportedDbTypes() {
        return Arbitraries.of(
            "VARCHAR", "CHAR", "TEXT",
            "INT", "BIGINT", "DECIMAL", "DOUBLE", "FLOAT",
            "DATE", "DATETIME", "TIMESTAMP",
            "BOOLEAN", "TINYINT"
        );
    }
    
    /**
     * 生成有效的字段元数据
     */
    @Provide
    Arbitrary<FieldMetadata> validFieldMetadata() {
        return Combinators.combine(
            validFieldNames(),
            supportedDbTypes(),
            Arbitraries.of(true, false), // isPrimaryKey
            Arbitraries.of(true, false)  // isNullable
        ).as((fieldName, dbType, isPrimaryKey, isNullable) -> {
            String javaType = typeMapper.getJavaType(dbType);
            return FieldMetadata.builder()
                .fieldName(fieldName)
                .dbType(dbType)
                .javaType(javaType)
                .isPrimaryKey(isPrimaryKey)
                .isNullable(isNullable)
                .build();
        });
    }
    
    /**
     * 生成缺少必填字段的字段元数据
     */
    @Provide
    Arbitrary<FieldMetadata> fieldMetadataWithMissingFields() {
        return Arbitraries.oneOf(
            // 缺少字段名
            Combinators.combine(
                supportedDbTypes(),
                Arbitraries.of(true, false)
            ).as((dbType, isPrimaryKey) -> FieldMetadata.builder()
                .fieldName(null)
                .dbType(dbType)
                .javaType(typeMapper.getJavaType(dbType))
                .isPrimaryKey(isPrimaryKey)
                .build()),
            
            // 字段名为空字符串
            Combinators.combine(
                supportedDbTypes(),
                Arbitraries.of(true, false)
            ).as((dbType, isPrimaryKey) -> FieldMetadata.builder()
                .fieldName("")
                .dbType(dbType)
                .javaType(typeMapper.getJavaType(dbType))
                .isPrimaryKey(isPrimaryKey)
                .build()),
            
            // 缺少数据库类型
            Combinators.combine(
                validFieldNames(),
                Arbitraries.of(true, false)
            ).as((fieldName, isPrimaryKey) -> FieldMetadata.builder()
                .fieldName(fieldName)
                .dbType(null)
                .javaType("String")
                .isPrimaryKey(isPrimaryKey)
                .build()),
            
            // 数据库类型为空字符串
            Combinators.combine(
                validFieldNames(),
                Arbitraries.of(true, false)
            ).as((fieldName, isPrimaryKey) -> FieldMetadata.builder()
                .fieldName(fieldName)
                .dbType("")
                .javaType("String")
                .isPrimaryKey(isPrimaryKey)
                .build())
        );
    }
    
    /**
     * 生成有效的 CRUD 配置
     */
    @Provide
    Arbitrary<CrudConfig> validCrudConfig() {
        return Combinators.combine(
            Arbitraries.of(true, false),
            Arbitraries.of(true, false),
            Arbitraries.of(true, false),
            Arbitraries.of(true, false)
        ).as((create, read, update, delete) -> CrudConfig.builder()
            .enableCreate(create)
            .enableRead(read)
            .enableUpdate(update)
            .enableDelete(delete)
            .build());
    }
    
    /**
     * 生成有效的框架配置
     */
    @Provide
    Arbitrary<FrameworkConfig> validFrameworkConfig() {
        return Combinators.combine(
            Arbitraries.of("freemarker", "velocity"),
            Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(20)
                .map(s -> "com.example." + s),
            Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(20)
                .map(s -> "./" + s)
        ).as((engine, basePackage, outputDir) -> FrameworkConfig.builder()
            .templateEngine(engine)
            .basePackage(basePackage)
            .outputDirectory(outputDir)
            .build());
    }
    
    /**
     * 生成有效的表元数据
     */
    @Provide
    Arbitrary<TableMetadata> validTableMetadata() {
        return Combinators.combine(
            validTableNames(),
            validFieldMetadata().list().ofMinSize(1).ofMaxSize(5),
            validCrudConfig(),
            validFrameworkConfig()
        ).as((tableName, fields, crudConfig, frameworkConfig) -> {
            // 确保至少有一个主键
            if (fields.stream().noneMatch(FieldMetadata::isPrimaryKey)) {
                fields.get(0).setPrimaryKey(true);
            }
            // 确保只有一个主键
            boolean foundPrimaryKey = false;
            for (FieldMetadata field : fields) {
                if (field.isPrimaryKey()) {
                    if (foundPrimaryKey) {
                        field.setPrimaryKey(false);
                    } else {
                        foundPrimaryKey = true;
                    }
                }
            }
            
            return TableMetadata.builder()
                .tableName(tableName)
                .tableComment("Test table")
                .storageEngine("InnoDB")
                .fields(new ArrayList<>(fields))
                .crudConfig(crudConfig)
                .frameworkConfig(frameworkConfig)
                .build();
        });
    }
    
    /**
     * 生成不完整的表元数据
     * 缺少必填字段：表名、至少一个字段、CRUD 配置、框架配置
     */
    @Provide
    Arbitrary<TableMetadata> incompleteTableMetadata() {
        return Arbitraries.oneOf(
            // 缺少表名
            Combinators.combine(
                validFieldMetadata().list().ofMinSize(1).ofMaxSize(3),
                validCrudConfig(),
                validFrameworkConfig()
            ).as((fields, crudConfig, frameworkConfig) -> {
                ensureSinglePrimaryKey(fields);
                return TableMetadata.builder()
                    .tableName(null)
                    .fields(new ArrayList<>(fields))
                    .crudConfig(crudConfig)
                    .frameworkConfig(frameworkConfig)
                    .build();
            }),
            
            // 表名为空字符串
            Combinators.combine(
                validFieldMetadata().list().ofMinSize(1).ofMaxSize(3),
                validCrudConfig(),
                validFrameworkConfig()
            ).as((fields, crudConfig, frameworkConfig) -> {
                ensureSinglePrimaryKey(fields);
                return TableMetadata.builder()
                    .tableName("")
                    .fields(new ArrayList<>(fields))
                    .crudConfig(crudConfig)
                    .frameworkConfig(frameworkConfig)
                    .build();
            }),
            
            // 缺少字段列表
            Combinators.combine(
                validTableNames(),
                validCrudConfig(),
                validFrameworkConfig()
            ).as((tableName, crudConfig, frameworkConfig) -> TableMetadata.builder()
                .tableName(tableName)
                .fields(null)
                .crudConfig(crudConfig)
                .frameworkConfig(frameworkConfig)
                .build()),
            
            // 空字段列表
            Combinators.combine(
                validTableNames(),
                validCrudConfig(),
                validFrameworkConfig()
            ).as((tableName, crudConfig, frameworkConfig) -> TableMetadata.builder()
                .tableName(tableName)
                .fields(new ArrayList<>())
                .crudConfig(crudConfig)
                .frameworkConfig(frameworkConfig)
                .build()),
            
            // 缺少 CRUD 配置
            Combinators.combine(
                validTableNames(),
                validFieldMetadata().list().ofMinSize(1).ofMaxSize(3),
                validFrameworkConfig()
            ).as((tableName, fields, frameworkConfig) -> {
                ensureSinglePrimaryKey(fields);
                return TableMetadata.builder()
                    .tableName(tableName)
                    .fields(new ArrayList<>(fields))
                    .crudConfig(null)
                    .frameworkConfig(frameworkConfig)
                    .build();
            }),
            
            // 缺少框架配置
            Combinators.combine(
                validTableNames(),
                validFieldMetadata().list().ofMinSize(1).ofMaxSize(3),
                validCrudConfig()
            ).as((tableName, fields, crudConfig) -> {
                ensureSinglePrimaryKey(fields);
                return TableMetadata.builder()
                    .tableName(tableName)
                    .fields(new ArrayList<>(fields))
                    .crudConfig(crudConfig)
                    .frameworkConfig(null)
                    .build();
            })
        );
    }
    
    /**
     * 辅助方法：确保字段列表中只有一个主键
     */
    private void ensureSinglePrimaryKey(List<FieldMetadata> fields) {
        if (fields.isEmpty()) {
            return;
        }
        
        // 确保至少有一个主键
        if (fields.stream().noneMatch(FieldMetadata::isPrimaryKey)) {
            fields.get(0).setPrimaryKey(true);
        }
        
        // 确保只有一个主键
        boolean foundPrimaryKey = false;
        for (FieldMetadata field : fields) {
            if (field.isPrimaryKey()) {
                if (foundPrimaryKey) {
                    field.setPrimaryKey(false);
                } else {
                    foundPrimaryKey = true;
                }
            }
        }
    }
}

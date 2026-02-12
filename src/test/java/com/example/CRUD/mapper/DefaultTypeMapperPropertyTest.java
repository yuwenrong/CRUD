package com.example.CRUD.mapper;

import net.jqwik.api.*;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.Positive;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 基于属性的测试：DefaultTypeMapper
 * 使用 jqwik 进行属性测试，验证类型映射的通用属性
 * 
 * Feature: crud-code-generator
 */
class DefaultTypeMapperPropertyTest {
    
    private final DefaultTypeMapper typeMapper = new DefaultTypeMapper();
    
    /**
     * 属性 4：数据库类型到 Java 类型映射
     * 
     * **Validates: Requirements 2.2**
     * 
     * 对于任何支持的数据库类型，类型映射器应该返回对应的 Java 类型
     */
    @Property(tries = 20)
    void supportedDatabaseTypesMapToJavaTypes(@ForAll("supportedDbTypes") String dbType) {
        String javaType = typeMapper.getJavaType(dbType);
        
        // 验证返回的 Java 类型不为 null
        assertNotNull(javaType, "Java 类型不应该为 null");
        
        // 验证返回的 Java 类型不为空字符串
        assertFalse(javaType.trim().isEmpty(), "Java 类型不应该为空");
        
        // 验证支持的数据库类型不会映射到 "Object"（Object 是未知类型的默认值）
        assertNotEquals("Object", javaType, 
            "支持的数据库类型 " + dbType + " 应该映射到具体的 Java 类型，而不是 Object");
    }
    
    /**
     * 属性 4 扩展：未知数据库类型应该映射到 Object
     * 
     * **Validates: Requirements 2.2, 2.5**
     */
    @Property(tries = 20)
    void unsupportedDatabaseTypesMapToObject(@ForAll("unsupportedDbTypes") String dbType) {
        String javaType = typeMapper.getJavaType(dbType);
        
        assertEquals("Object", javaType, 
            "未知数据库类型 " + dbType + " 应该映射到 Object");
    }
    
    /**
     * 属性 4 扩展：类型映射应该是大小写不敏感的
     * 
     * **Validates: Requirements 2.2**
     */
    @Property(tries = 20)
    void typeMappingIsCaseInsensitive(@ForAll("supportedDbTypes") String dbType) {
        String upperCaseResult = typeMapper.getJavaType(dbType.toUpperCase());
        String lowerCaseResult = typeMapper.getJavaType(dbType.toLowerCase());
        String mixedCaseResult = typeMapper.getJavaType(mixCase(dbType));
        
        assertEquals(upperCaseResult, lowerCaseResult, 
            "类型映射应该对大小写不敏感");
        assertEquals(upperCaseResult, mixedCaseResult, 
            "类型映射应该对大小写不敏感");
    }
    
    /**
     * 属性 4 扩展：带长度或精度的数据库类型应该正确映射
     * 
     * **Validates: Requirements 2.2**
     */
    @Property(tries = 20)
    void typesWithLengthOrPrecisionMapCorrectly(
            @ForAll("supportedDbTypes") String dbType,
            @ForAll @Positive int length) {
        
        String typeWithLength = dbType + "(" + length + ")";
        String expectedJavaType = typeMapper.getJavaType(dbType);
        String actualJavaType = typeMapper.getJavaType(typeWithLength);
        
        assertEquals(expectedJavaType, actualJavaType,
            "带长度的数据库类型 " + typeWithLength + " 应该映射到与基础类型相同的 Java 类型");
    }
    
    /**
     * 属性 4 扩展：带精度和小数位数的数据库类型应该正确映射
     * 
     * **Validates: Requirements 2.2**
     */
    @Property(tries = 20)
    void typesWithPrecisionAndScaleMapCorrectly(
            @ForAll("numericDbTypes") String dbType,
            @ForAll @Positive int precision,
            @ForAll @Positive int scale) {
        
        String typeWithPrecisionAndScale = dbType + "(" + precision + "," + scale + ")";
        String expectedJavaType = typeMapper.getJavaType(dbType);
        String actualJavaType = typeMapper.getJavaType(typeWithPrecisionAndScale);
        
        assertEquals(expectedJavaType, actualJavaType,
            "带精度和小数位数的数据库类型 " + typeWithPrecisionAndScale + 
            " 应该映射到与基础类型相同的 Java 类型");
    }
    
    /**
     * 属性 4 扩展：类型映射应该处理前后空格
     * 
     * **Validates: Requirements 2.2**
     */
    @Property(tries = 20)
    void typeMappingHandlesWhitespace(
            @ForAll("supportedDbTypes") String dbType,
            @ForAll("whitespace") String leadingSpace,
            @ForAll("whitespace") String trailingSpace) {
        
        String typeWithSpaces = leadingSpace + dbType + trailingSpace;
        String expectedJavaType = typeMapper.getJavaType(dbType);
        String actualJavaType = typeMapper.getJavaType(typeWithSpaces);
        
        assertEquals(expectedJavaType, actualJavaType,
            "类型映射应该正确处理前后空格");
    }
    
    /**
     * 属性 4 扩展：JPA 列类型映射应该返回非空值
     * 
     * **Validates: Requirements 2.2**
     */
    @Property(tries = 20)
    void jpaColumnTypeMappingReturnsNonNull(@ForAll("supportedDbTypes") String dbType) {
        String jpaColumnType = typeMapper.getJpaColumnType(dbType);
        
        assertNotNull(jpaColumnType, "JPA 列类型不应该为 null");
        assertFalse(jpaColumnType.trim().isEmpty(), "JPA 列类型不应该为空");
    }
    
    /**
     * 属性 4 扩展：Vue 控件类型映射应该返回有效的 Element Plus 控件
     * 
     * **Validates: Requirements 2.2**
     */
    @Property(tries = 20)
    void vueControlTypeMappingReturnsValidControl(@ForAll("javaTypes") String javaType) {
        String controlType = typeMapper.getVueControlType(javaType);
        
        assertNotNull(controlType, "Vue 控件类型不应该为 null");
        assertTrue(controlType.startsWith("el-"), 
            "Vue 控件类型应该是有效的 Element Plus 控件，以 'el-' 开头");
    }
    
    /**
     * 属性 4 扩展：有效的类型映射应该是幂等的
     * 
     * **Validates: Requirements 2.2**
     */
    @Property(tries = 20)
    void typeMappingIsIdempotent(@ForAll("supportedDbTypes") String dbType) {
        String firstCall = typeMapper.getJavaType(dbType);
        String secondCall = typeMapper.getJavaType(dbType);
        
        assertEquals(firstCall, secondCall, 
            "对同一数据库类型的多次映射应该返回相同的结果");
    }
    
    // ==================== 数据生成器 ====================
    
    /**
     * 生成支持的数据库类型
     */
    @Provide
    Arbitrary<String> supportedDbTypes() {
        return Arbitraries.of(
            "VARCHAR", "CHAR", "TEXT", "LONGTEXT", "MEDIUMTEXT", "TINYTEXT",
            "INT", "INTEGER", "TINYINT", "SMALLINT", "MEDIUMINT", "BIGINT",
            "DECIMAL", "NUMERIC", "DOUBLE", "FLOAT", "REAL",
            "DATE", "DATETIME", "TIMESTAMP", "TIME",
            "BOOLEAN", "BIT",
            "BLOB", "LONGBLOB", "MEDIUMBLOB", "TINYBLOB"
        );
    }
    
    /**
     * 生成不支持的数据库类型
     */
    @Provide
    Arbitrary<String> unsupportedDbTypes() {
        return Arbitraries.strings()
            .alpha()
            .ofMinLength(3)
            .ofMaxLength(20)
            .filter(s -> !isSupportedType(s.toUpperCase()));
    }
    
    /**
     * 生成数值类型的数据库类型
     */
    @Provide
    Arbitrary<String> numericDbTypes() {
        return Arbitraries.of("DECIMAL", "NUMERIC");
    }
    
    /**
     * 生成 Java 类型
     */
    @Provide
    Arbitrary<String> javaTypes() {
        return Arbitraries.of(
            "String", "Integer", "Long", "BigDecimal", "Double", "Float",
            "LocalDate", "LocalDateTime", "LocalTime", "Boolean", "byte[]"
        );
    }
    
    /**
     * 生成空格字符串
     */
    @Provide
    Arbitrary<String> whitespace() {
        return Arbitraries.of("", " ", "  ", "\t", " \t ");
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 检查是否为支持的数据库类型
     */
    private boolean isSupportedType(String dbType) {
        String javaType = typeMapper.getJavaType(dbType);
        return !javaType.equals("Object");
    }
    
    /**
     * 将字符串转换为混合大小写
     */
    private String mixCase(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (i % 2 == 0) {
                result.append(Character.toUpperCase(c));
            } else {
                result.append(Character.toLowerCase(c));
            }
        }
        return result.toString();
    }
}

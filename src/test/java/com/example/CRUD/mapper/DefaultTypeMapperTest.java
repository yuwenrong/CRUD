package com.example.CRUD.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 单元测试：DefaultTypeMapper
 * 测试数据库类型到 Java 类型、JPA 列类型和 Vue 表单控件类型的映射
 */
class DefaultTypeMapperTest {
    
    private DefaultTypeMapper typeMapper;
    
    @BeforeEach
    void setUp() {
        typeMapper = new DefaultTypeMapper();
    }
    
    // 测试需求 2.3：支持常见数据库类型的映射
    @ParameterizedTest
    @CsvSource({
        "VARCHAR, String",
        "INT, Integer",
        "BIGINT, Long",
        "DECIMAL, BigDecimal",
        "DATE, LocalDate",
        "BOOLEAN, Boolean"
    })
    void testGetJavaType_StandardMappings(String dbType, String expectedJavaType) {
        String actualJavaType = typeMapper.getJavaType(dbType);
        assertEquals(expectedJavaType, actualJavaType, 
            "数据库类型 " + dbType + " 应该映射到 Java 类型 " + expectedJavaType);
    }
    
    // 测试需求 2.5：遇到未知数据库类型时返回 Object
    @Test
    void testGetJavaType_UnknownType() {
        String javaType = typeMapper.getJavaType("UNKNOWN_TYPE");
        assertEquals("Object", javaType, "未知数据库类型应该映射到 Object");
    }
    
    @Test
    void testGetJavaType_NullType() {
        String javaType = typeMapper.getJavaType(null);
        assertEquals("Object", javaType, "null 类型应该映射到 Object");
    }
    
    @Test
    void testGetJavaType_EmptyType() {
        String javaType = typeMapper.getJavaType("");
        assertEquals("Object", javaType, "空字符串类型应该映射到 Object");
    }
    
    // 测试带长度的数据库类型
    @Test
    void testGetJavaType_WithLength() {
        assertEquals("String", typeMapper.getJavaType("VARCHAR(255)"));
        assertEquals("Integer", typeMapper.getJavaType("INT(11)"));
        assertEquals("BigDecimal", typeMapper.getJavaType("DECIMAL(10,2)"));
    }
    
    // 测试大小写不敏感
    @Test
    void testGetJavaType_CaseInsensitive() {
        assertEquals("String", typeMapper.getJavaType("varchar"));
        assertEquals("String", typeMapper.getJavaType("VarChar"));
        assertEquals("Integer", typeMapper.getJavaType("int"));
        assertEquals("Long", typeMapper.getJavaType("bigint"));
    }
    
    // 测试 JPA 列类型映射
    @ParameterizedTest
    @CsvSource({
        "VARCHAR, VARCHAR",
        "INT, INT",
        "BIGINT, BIGINT"
    })
    void testGetJpaColumnType(String dbType, String expectedJpaType) {
        String actualJpaType = typeMapper.getJpaColumnType(dbType);
        assertEquals(expectedJpaType, actualJpaType,
            "数据库类型 " + dbType + " 应该映射到 JPA 列类型 " + expectedJpaType);
    }
    
    @Test
    void testGetJpaColumnType_UnknownType() {
        String jpaType = typeMapper.getJpaColumnType("UNKNOWN_TYPE");
        assertEquals("VARCHAR", jpaType, "未知数据库类型应该映射到 VARCHAR");
    }
    
    @Test
    void testGetJpaColumnType_WithLength() {
        assertEquals("VARCHAR", typeMapper.getJpaColumnType("VARCHAR(255)"));
        assertEquals("DECIMAL", typeMapper.getJpaColumnType("DECIMAL(10,2)"));
    }
    
    // 测试 Vue 表单控件类型映射
    @ParameterizedTest
    @CsvSource({
        "String, el-input",
        "Integer, el-input-number",
        "LocalDate, el-date-picker",
        "Boolean, el-switch"
    })
    void testGetVueControlType(String javaType, String expectedControlType) {
        String actualControlType = typeMapper.getVueControlType(javaType);
        assertEquals(expectedControlType, actualControlType,
            "Java 类型 " + javaType + " 应该映射到 Vue 控件 " + expectedControlType);
    }
    
    @Test
    void testGetVueControlType_UnknownType() {
        String controlType = typeMapper.getVueControlType("UnknownType");
        assertEquals("el-input", controlType, "未知 Java 类型应该映射到 el-input");
    }
    
    @Test
    void testGetVueControlType_NullType() {
        String controlType = typeMapper.getVueControlType(null);
        assertEquals("el-input", controlType, "null 类型应该映射到 el-input");
    }
    
    // 测试需求 2.4：验证类型映射的有效性
    @Test
    void testIsValidMapping_DefaultMapping() {
        assertTrue(typeMapper.isValidMapping("VARCHAR", "String"),
            "VARCHAR 到 String 的默认映射应该有效");
        assertTrue(typeMapper.isValidMapping("INT", "Integer"),
            "INT 到 Integer 的默认映射应该有效");
        assertTrue(typeMapper.isValidMapping("BIGINT", "Long"),
            "BIGINT 到 Long 的默认映射应该有效");
    }
    
    @Test
    void testIsValidMapping_CustomMapping() {
        // 测试自定义类型映射覆盖（需求 2.4）
        assertTrue(typeMapper.isValidMapping("VARCHAR", "CustomType"),
            "自定义类型映射应该有效");
        assertTrue(typeMapper.isValidMapping("INT", "String"),
            "用户可以覆盖默认映射");
    }
    
    @Test
    void testIsValidMapping_InvalidMapping() {
        assertFalse(typeMapper.isValidMapping("VARCHAR", "Object"),
            "映射到 Object 应该无效");
        assertFalse(typeMapper.isValidMapping(null, "String"),
            "null 数据库类型应该无效");
        assertFalse(typeMapper.isValidMapping("VARCHAR", null),
            "null Java 类型应该无效");
        assertFalse(typeMapper.isValidMapping("", "String"),
            "空数据库类型应该无效");
        assertFalse(typeMapper.isValidMapping("VARCHAR", ""),
            "空 Java 类型应该无效");
    }
    
    // 测试边缘情况：带空格的类型
    @Test
    void testGetJavaType_WithWhitespace() {
        assertEquals("String", typeMapper.getJavaType("  VARCHAR  "));
        assertEquals("Integer", typeMapper.getJavaType(" INT "));
    }
    
    // 测试额外的数据库类型
    @Test
    void testGetJavaType_AdditionalTypes() {
        assertEquals("String", typeMapper.getJavaType("TEXT"));
        assertEquals("Integer", typeMapper.getJavaType("SMALLINT"));
        assertEquals("LocalTime", typeMapper.getJavaType("TIME"));
    }
}

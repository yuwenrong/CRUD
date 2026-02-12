package com.example.CRUD.mapper;

/**
 * 类型映射器接口
 * 负责数据库类型到 Java 类型、JPA 列类型和 Vue 表单控件类型的映射
 */
public interface TypeMapper {
    
    /**
     * 获取数据库类型对应的 Java 类型
     * 
     * @param dbType 数据库类型（如 VARCHAR, INT, BIGINT 等）
     * @return Java 类型（如 String, Integer, Long 等）
     */
    String getJavaType(String dbType);
    
    /**
     * 获取数据库类型对应的 JPA 列类型
     * 
     * @param dbType 数据库类型
     * @return JPA 列类型（用于 @Column 注解的 columnDefinition）
     */
    String getJpaColumnType(String dbType);
    
    /**
     * 获取 Java 类型对应的 Vue 表单控件类型
     * 
     * @param javaType Java 类型
     * @return Vue 表单控件类型（如 el-input, el-input-number, el-date-picker 等）
     */
    String getVueControlType(String javaType);
    
    /**
     * 验证数据库类型和 Java 类型的映射是否有效
     * 
     * @param dbType 数据库类型
     * @param javaType Java 类型
     * @return 如果映射有效返回 true，否则返回 false
     */
    boolean isValidMapping(String dbType, String javaType);
}

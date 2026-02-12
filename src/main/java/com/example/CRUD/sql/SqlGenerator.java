package com.example.CRUD.sql;

import com.example.CRUD.model.TableMetadata;

/**
 * SQL DDL 生成器接口
 * 根据元数据生成数据库表结构的 SQL 语句
 */
public interface SqlGenerator {
    
    /**
     * 生成 CREATE TABLE SQL 语句
     * 
     * @param metadata 表元数据
     * @return CREATE TABLE SQL 语句
     */
    String generateCreateTableSql(TableMetadata metadata);
    
    /**
     * 生成 DROP TABLE SQL 语句
     * 
     * @param tableName 表名
     * @return DROP TABLE SQL 语句
     */
    String generateDropTableSql(String tableName);
    
    /**
     * 生成完整的 DDL 脚本（包含 DROP 和 CREATE）
     * 
     * @param metadata 表元数据
     * @param includeDropTable 是否包含 DROP TABLE 语句
     * @return 完整的 DDL 脚本
     */
    String generateDdlScript(TableMetadata metadata, boolean includeDropTable);
}

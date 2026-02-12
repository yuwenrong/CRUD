package com.example.CRUD.service;

import com.example.CRUD.model.TableMetadata;

/**
 * SQL 生成服务接口
 * 提供 SQL DDL 脚本生成功能
 */
public interface SqlGenerationService {
    
    /**
     * 生成 CREATE TABLE SQL 语句
     * 
     * @param metadata 表元数据
     * @return CREATE TABLE SQL 语句
     */
    String generateCreateTableSql(TableMetadata metadata);
    
    /**
     * 生成完整的 DDL 脚本
     * 
     * @param metadata 表元数据
     * @param includeDropTable 是否包含 DROP TABLE 语句
     * @return 完整的 DDL 脚本
     */
    String generateDdlScript(TableMetadata metadata, boolean includeDropTable);
    
    /**
     * 生成 DDL 脚本并保存到文件
     * 
     * @param metadata 表元数据
     * @param outputPath 输出文件路径
     * @param includeDropTable 是否包含 DROP TABLE 语句
     * @return 生成的文件路径
     */
    String generateDdlScriptToFile(TableMetadata metadata, String outputPath, boolean includeDropTable);
}

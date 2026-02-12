package com.example.CRUD.service.impl;

import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.service.SqlGenerationService;
import com.example.CRUD.sql.H2SqlGenerator;
import com.example.CRUD.sql.MySqlGenerator;
import com.example.CRUD.sql.SqlGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * SQL 生成服务默认实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultSqlGenerationService implements SqlGenerationService {
    
    private final MySqlGenerator mySqlGenerator;
    private final H2SqlGenerator h2SqlGenerator;
    
    @Value("${spring.datasource.url:}")
    private String datasourceUrl;
    
    /**
     * 根据数据源 URL 选择合适的 SQL 生成器
     */
    private SqlGenerator getSqlGenerator() {
        if (datasourceUrl.contains("h2")) {
            log.debug("Using H2 SQL Generator");
            return h2SqlGenerator;
        } else {
            log.debug("Using MySQL SQL Generator");
            return mySqlGenerator;
        }
    }
    
    @Override
    public String generateCreateTableSql(TableMetadata metadata) {
        return getSqlGenerator().generateCreateTableSql(metadata);
    }
    
    @Override
    public String generateDdlScript(TableMetadata metadata, boolean includeDropTable) {
        return getSqlGenerator().generateDdlScript(metadata, includeDropTable);
    }
    
    @Override
    public String generateDdlScriptToFile(TableMetadata metadata, String outputPath, boolean includeDropTable) {
        String ddlScript = generateDdlScript(metadata, includeDropTable);
        
        try {
            Path path = Paths.get(outputPath);
            
            // 创建父目录（如果不存在）
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            
            // 写入文件
            Files.writeString(path, ddlScript);
            
            return path.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to write DDL script to file: " + outputPath, e);
        }
    }
}

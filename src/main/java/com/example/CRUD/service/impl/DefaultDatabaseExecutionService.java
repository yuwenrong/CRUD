package com.example.CRUD.service.impl;

import com.example.CRUD.service.DatabaseExecutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * 数据库执行服务默认实现
 * 使用 JdbcTemplate 在目标数据库中执行 SQL
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultDatabaseExecutionService implements DatabaseExecutionService {
    
    private final JdbcTemplate jdbcTemplate;
    
    @Override
    public String executeSql(String sql) {
        try {
            log.info("Executing SQL: {}", sql);
            jdbcTemplate.execute(sql);
            return "SQL executed successfully";
        } catch (Exception e) {
            log.error("Failed to execute SQL: {}", sql, e);
            throw new RuntimeException("Failed to execute SQL: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean testConnection() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return true;
        } catch (Exception e) {
            log.error("Database connection test failed", e);
            return false;
        }
    }
    
    @Override
    public boolean tableExists(String tableName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.tables " +
                        "WHERE table_schema = DATABASE() AND table_name = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("Failed to check if table exists: {}", tableName, e);
            return false;
        }
    }
}

package com.example.CRUD.controller;

import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.service.SqlGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * SQL 生成控制器
 * 提供 SQL DDL 生成的 REST API
 */
@RestController
@RequestMapping("/api/sql")
@RequiredArgsConstructor
public class SqlGenerationController {
    
    private final SqlGenerationService sqlGenerationService;
    
    /**
     * 生成 CREATE TABLE SQL 语句
     */
    @PostMapping("/create-table")
    public ResponseEntity<Map<String, String>> generateCreateTableSql(@RequestBody TableMetadata metadata) {
        String sql = sqlGenerationService.generateCreateTableSql(metadata);
        
        Map<String, String> response = new HashMap<>();
        response.put("sql", sql);
        response.put("tableName", metadata.getTableName());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 生成完整的 DDL 脚本
     */
    @PostMapping("/ddl-script")
    public ResponseEntity<Map<String, String>> generateDdlScript(
            @RequestBody TableMetadata metadata,
            @RequestParam(defaultValue = "true") boolean includeDropTable) {
        
        String script = sqlGenerationService.generateDdlScript(metadata, includeDropTable);
        
        Map<String, String> response = new HashMap<>();
        response.put("script", script);
        response.put("tableName", metadata.getTableName());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 生成 DDL 脚本并保存到文件
     */
    @PostMapping("/ddl-script/file")
    public ResponseEntity<Map<String, String>> generateDdlScriptToFile(
            @RequestBody TableMetadata metadata,
            @RequestParam String outputPath,
            @RequestParam(defaultValue = "true") boolean includeDropTable) {
        
        String filePath = sqlGenerationService.generateDdlScriptToFile(metadata, outputPath, includeDropTable);
        
        Map<String, String> response = new HashMap<>();
        response.put("filePath", filePath);
        response.put("tableName", metadata.getTableName());
        response.put("message", "DDL script generated successfully");
        
        return ResponseEntity.ok(response);
    }
}

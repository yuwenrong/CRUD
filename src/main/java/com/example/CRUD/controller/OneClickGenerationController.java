package com.example.CRUD.controller;

import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.service.OneClickGenerationService;
import com.example.CRUD.service.OneClickGenerationService.OneClickResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 一键生成控制器
 * 提供从元数据到可测试系统的完整自动化流程 API
 */
@RestController
@RequestMapping("/api/one-click")
@RequiredArgsConstructor
public class OneClickGenerationController {
    
    private final OneClickGenerationService oneClickGenerationService;
    
    /**
     * 一键生成：自动完成所有步骤
     * 1. 验证元数据
     * 2. 生成 SQL DDL
     * 3. 在数据库中创建表
     * 4. 生成后端代码
     * 5. 生成前端页面
     * 6. 返回测试 URL
     */
    @PostMapping("/generate")
    public ResponseEntity<OneClickResult> generateAll(@RequestBody TableMetadata metadata) {
        OneClickResult result = oneClickGenerationService.generateAll(metadata);
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }
}

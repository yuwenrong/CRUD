package com.example.CRUD.controller;

import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.service.ApiDocumentationService;
import com.example.CRUD.service.ApiDocumentationService.ApiDocResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * API 文档生成控制器
 */
@RestController
@RequestMapping("/api/docs")
@RequiredArgsConstructor
public class ApiDocumentationController {
    
    private final ApiDocumentationService apiDocumentationService;
    
    /**
     * 生成 Markdown 格式的 API 文档
     */
    @PostMapping(value = "/markdown", produces = MediaType.TEXT_MARKDOWN_VALUE)
    public ResponseEntity<String> generateMarkdownDoc(@RequestBody TableMetadata metadata) {
        String doc = apiDocumentationService.generateMarkdownDoc(metadata);
        return ResponseEntity.ok(doc);
    }
    
    /**
     * 生成 OpenAPI 3.0 规范文档
     */
    @PostMapping(value = "/openapi", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> generateOpenApiDoc(@RequestBody TableMetadata metadata) {
        String doc = apiDocumentationService.generateOpenApiDoc(metadata);
        return ResponseEntity.ok(doc);
    }
    
    /**
     * 生成 Postman Collection
     */
    @PostMapping(value = "/postman", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> generatePostmanCollection(@RequestBody TableMetadata metadata) {
        String collection = apiDocumentationService.generatePostmanCollection(metadata);
        return ResponseEntity.ok(collection);
    }
    
    /**
     * 生成 HTML 格式的 API 文档
     */
    @PostMapping(value = "/html", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> generateHtmlDoc(@RequestBody TableMetadata metadata) {
        String doc = apiDocumentationService.generateHtmlDoc(metadata);
        return ResponseEntity.ok(doc);
    }
    
    /**
     * 生成所有格式的文档并保存到文件
     */
    @PostMapping("/generate-all")
    public ResponseEntity<Map<String, Object>> generateAllDocs(
            @RequestBody TableMetadata metadata,
            @RequestParam(defaultValue = "./api-docs") String outputDirectory) {
        
        ApiDocResult result = apiDocumentationService.generateAllDocs(metadata, outputDirectory);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "API documentation generated successfully");
        response.put("markdownPath", result.getMarkdownPath());
        response.put("openApiPath", result.getOpenApiPath());
        response.put("postmanPath", result.getPostmanPath());
        response.put("htmlPath", result.getHtmlPath());
        
        return ResponseEntity.ok(response);
    }
}

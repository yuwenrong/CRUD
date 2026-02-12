package com.example.CRUD.service.impl;

import com.example.CRUD.model.FieldMetadata;
import com.example.CRUD.model.TableMetadata;
import com.example.CRUD.service.ApiDocumentationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;

/**
 * API 文档生成服务默认实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultApiDocumentationService implements ApiDocumentationService {
    
    private final ObjectMapper objectMapper;
    
    @Override
    public String generateMarkdownDoc(TableMetadata metadata) {
        StringBuilder doc = new StringBuilder();
        
        String entityName = toCamelCase(metadata.getTableName());
        String baseUrl = "http://localhost:8080/api/" + metadata.getTableName().toLowerCase();
        
        // 文档标题
        doc.append("# ").append(entityName).append(" API 接口文档\n\n");
        
        if (metadata.getTableComment() != null && !metadata.getTableComment().isEmpty()) {
            doc.append("> ").append(metadata.getTableComment()).append("\n\n");
        }
        
        doc.append("**生成时间**: ").append(LocalDateTime.now()).append("\n\n");
        doc.append("**Base URL**: `").append(baseUrl).append("`\n\n");
        
        // 目录
        doc.append("## 目录\n\n");
        if (metadata.getCrudConfig().isEnableCreate()) {
            doc.append("- [创建").append(entityName).append("](#创建").append(entityName.toLowerCase()).append(")\n");
        }
        if (metadata.getCrudConfig().isEnableRead()) {
            doc.append("- [查询").append(entityName).append("列表](#查询").append(entityName.toLowerCase()).append("列表)\n");
            doc.append("- [查询单个").append(entityName).append("](#查询单个").append(entityName.toLowerCase()).append(")\n");
            if (metadata.getCrudConfig().getReadOptions() != null && 
                metadata.getCrudConfig().getReadOptions().isEnablePageQuery()) {
                doc.append("- [分页查询").append(entityName).append("](#分页查询").append(entityName.toLowerCase()).append(")\n");
            }
        }
        if (metadata.getCrudConfig().isEnableUpdate()) {
            doc.append("- [更新").append(entityName).append("](#更新").append(entityName.toLowerCase()).append(")\n");
        }
        if (metadata.getCrudConfig().isEnableDelete()) {
            doc.append("- [删除").append(entityName).append("](#删除").append(entityName.toLowerCase()).append(")\n");
        }
        doc.append("- [数据模型](#数据模型)\n\n");
        
        doc.append("---\n\n");
        
        // API 端点详情
        if (metadata.getCrudConfig().isEnableCreate()) {
            generateCreateEndpoint(doc, metadata, entityName, baseUrl);
        }
        
        if (metadata.getCrudConfig().isEnableRead()) {
            generateListEndpoint(doc, metadata, entityName, baseUrl);
            generateGetEndpoint(doc, metadata, entityName, baseUrl);
            
            if (metadata.getCrudConfig().getReadOptions() != null && 
                metadata.getCrudConfig().getReadOptions().isEnablePageQuery()) {
                generatePageEndpoint(doc, metadata, entityName, baseUrl);
            }
        }
        
        if (metadata.getCrudConfig().isEnableUpdate()) {
            generateUpdateEndpoint(doc, metadata, entityName, baseUrl);
        }
        
        if (metadata.getCrudConfig().isEnableDelete()) {
            generateDeleteEndpoint(doc, metadata, entityName, baseUrl);
        }
        
        // 数据模型
        generateDataModel(doc, metadata, entityName);
        
        return doc.toString();
    }
    
    private void generateCreateEndpoint(StringBuilder doc, TableMetadata metadata, String entityName, String baseUrl) {
        doc.append("## 创建").append(entityName).append("\n\n");
        doc.append("创建一个新的").append(entityName).append("记录。\n\n");
        doc.append("**请求**\n\n");
        doc.append("```http\n");
        doc.append("POST ").append(baseUrl).append("\n");
        doc.append("Content-Type: application/json\n");
        doc.append("```\n\n");
        
        doc.append("**请求体**\n\n");
        doc.append("```json\n");
        doc.append(generateSampleRequestBody(metadata, false));
        doc.append("```\n\n");
        
        doc.append("**响应**\n\n");
        doc.append("```json\n");
        doc.append(generateSampleResponseBody(metadata));
        doc.append("```\n\n");
        
        doc.append("**cURL 示例**\n\n");
        doc.append("```bash\n");
        doc.append("curl -X POST ").append(baseUrl).append(" \\\n");
        doc.append("  -H \"Content-Type: application/json\" \\\n");
        doc.append("  -d '").append(generateSampleRequestBody(metadata, false).replace("\n", "")).append("'\n");
        doc.append("```\n\n");
        
        doc.append("---\n\n");
    }
    
    private void generateListEndpoint(StringBuilder doc, TableMetadata metadata, String entityName, String baseUrl) {
        doc.append("## 查询").append(entityName).append("列表\n\n");
        doc.append("获取所有").append(entityName).append("记录。\n\n");
        doc.append("**请求**\n\n");
        doc.append("```http\n");
        doc.append("GET ").append(baseUrl).append("\n");
        doc.append("```\n\n");
        
        doc.append("**响应**\n\n");
        doc.append("```json\n");
        doc.append("[\n");
        doc.append(generateSampleResponseBody(metadata));
        doc.append("]\n");
        doc.append("```\n\n");
        
        doc.append("**cURL 示例**\n\n");
        doc.append("```bash\n");
        doc.append("curl ").append(baseUrl).append("\n");
        doc.append("```\n\n");
        
        doc.append("---\n\n");
    }
    
    private void generateGetEndpoint(StringBuilder doc, TableMetadata metadata, String entityName, String baseUrl) {
        String primaryKeyField = getPrimaryKeyField(metadata);
        
        doc.append("## 查询单个").append(entityName).append("\n\n");
        doc.append("根据ID查询单个").append(entityName).append("记录。\n\n");
        doc.append("**请求**\n\n");
        doc.append("```http\n");
        doc.append("GET ").append(baseUrl).append("/{").append(primaryKeyField).append("}\n");
        doc.append("```\n\n");
        
        doc.append("**路径参数**\n\n");
        doc.append("| 参数 | 类型 | 必填 | 说明 |\n");
        doc.append("|------|------|------|------|\n");
        doc.append("| ").append(primaryKeyField).append(" | ");
        doc.append(getPrimaryKeyType(metadata)).append(" | 是 | ");
        doc.append(entityName).append("的唯一标识 |\n\n");
        
        doc.append("**响应**\n\n");
        doc.append("```json\n");
        doc.append(generateSampleResponseBody(metadata));
        doc.append("```\n\n");
        
        doc.append("**cURL 示例**\n\n");
        doc.append("```bash\n");
        doc.append("curl ").append(baseUrl).append("/1\n");
        doc.append("```\n\n");
        
        doc.append("---\n\n");
    }
    
    private void generatePageEndpoint(StringBuilder doc, TableMetadata metadata, String entityName, String baseUrl) {
        doc.append("## 分页查询").append(entityName).append("\n\n");
        doc.append("分页获取").append(entityName).append("记录。\n\n");
        doc.append("**请求**\n\n");
        doc.append("```http\n");
        doc.append("GET ").append(baseUrl).append("/page?page=0&size=10&sort=id,desc\n");
        doc.append("```\n\n");
        
        doc.append("**查询参数**\n\n");
        doc.append("| 参数 | 类型 | 必填 | 默认值 | 说明 |\n");
        doc.append("|------|------|------|--------|------|\n");
        doc.append("| page | Integer | 否 | 0 | 页码（从0开始） |\n");
        doc.append("| size | Integer | 否 | 20 | 每页记录数 |\n");
        doc.append("| sort | String | 否 | - | 排序字段和方向，如：id,desc |\n\n");
        
        doc.append("**响应**\n\n");
        doc.append("```json\n");
        doc.append("{\n");
        doc.append("  \"content\": [\n");
        doc.append(generateSampleResponseBody(metadata));
        doc.append("  ],\n");
        doc.append("  \"totalElements\": 100,\n");
        doc.append("  \"totalPages\": 10,\n");
        doc.append("  \"size\": 10,\n");
        doc.append("  \"number\": 0\n");
        doc.append("}\n");
        doc.append("```\n\n");
        
        doc.append("**cURL 示例**\n\n");
        doc.append("```bash\n");
        doc.append("curl \"").append(baseUrl).append("/page?page=0&size=10&sort=id,desc\"\n");
        doc.append("```\n\n");
        
        doc.append("---\n\n");
    }
    
    private void generateUpdateEndpoint(StringBuilder doc, TableMetadata metadata, String entityName, String baseUrl) {
        String primaryKeyField = getPrimaryKeyField(metadata);
        
        doc.append("## 更新").append(entityName).append("\n\n");
        doc.append("更新指定的").append(entityName).append("记录。\n\n");
        doc.append("**请求**\n\n");
        doc.append("```http\n");
        doc.append("PUT ").append(baseUrl).append("/{").append(primaryKeyField).append("}\n");
        doc.append("Content-Type: application/json\n");
        doc.append("```\n\n");
        
        doc.append("**路径参数**\n\n");
        doc.append("| 参数 | 类型 | 必填 | 说明 |\n");
        doc.append("|------|------|------|------|\n");
        doc.append("| ").append(primaryKeyField).append(" | ");
        doc.append(getPrimaryKeyType(metadata)).append(" | 是 | ");
        doc.append(entityName).append("的唯一标识 |\n\n");
        
        doc.append("**请求体**\n\n");
        doc.append("```json\n");
        doc.append(generateSampleRequestBody(metadata, false));
        doc.append("```\n\n");
        
        doc.append("**响应**\n\n");
        doc.append("```json\n");
        doc.append(generateSampleResponseBody(metadata));
        doc.append("```\n\n");
        
        doc.append("**cURL 示例**\n\n");
        doc.append("```bash\n");
        doc.append("curl -X PUT ").append(baseUrl).append("/1 \\\n");
        doc.append("  -H \"Content-Type: application/json\" \\\n");
        doc.append("  -d '").append(generateSampleRequestBody(metadata, false).replace("\n", "")).append("'\n");
        doc.append("```\n\n");
        
        doc.append("---\n\n");
    }
    
    private void generateDeleteEndpoint(StringBuilder doc, TableMetadata metadata, String entityName, String baseUrl) {
        String primaryKeyField = getPrimaryKeyField(metadata);
        
        doc.append("## 删除").append(entityName).append("\n\n");
        doc.append("删除指定的").append(entityName).append("记录。\n\n");
        doc.append("**请求**\n\n");
        doc.append("```http\n");
        doc.append("DELETE ").append(baseUrl).append("/{").append(primaryKeyField).append("}\n");
        doc.append("```\n\n");
        
        doc.append("**路径参数**\n\n");
        doc.append("| 参数 | 类型 | 必填 | 说明 |\n");
        doc.append("|------|------|------|------|\n");
        doc.append("| ").append(primaryKeyField).append(" | ");
        doc.append(getPrimaryKeyType(metadata)).append(" | 是 | ");
        doc.append(entityName).append("的唯一标识 |\n\n");
        
        doc.append("**响应**\n\n");
        doc.append("```http\n");
        doc.append("HTTP/1.1 204 No Content\n");
        doc.append("```\n\n");
        
        doc.append("**cURL 示例**\n\n");
        doc.append("```bash\n");
        doc.append("curl -X DELETE ").append(baseUrl).append("/1\n");
        doc.append("```\n\n");
        
        doc.append("---\n\n");
    }
    
    private void generateDataModel(StringBuilder doc, TableMetadata metadata, String entityName) {
        doc.append("## 数据模型\n\n");
        doc.append("### ").append(entityName).append("\n\n");
        
        if (metadata.getTableComment() != null && !metadata.getTableComment().isEmpty()) {
            doc.append(metadata.getTableComment()).append("\n\n");
        }
        
        doc.append("| 字段名 | 类型 | 必填 | 说明 |\n");
        doc.append("|--------|------|------|------|\n");
        
        for (FieldMetadata field : metadata.getFields()) {
            doc.append("| ").append(toCamelCase(field.getFieldName())).append(" | ");
            doc.append(field.getJavaType()).append(" | ");
            doc.append(field.isNullable() ? "否" : "是").append(" | ");
            doc.append(field.getComment() != null ? field.getComment() : "-").append(" |\n");
        }
        
        doc.append("\n");
    }
    
    private String generateSampleRequestBody(TableMetadata metadata, boolean includePrimaryKey) {
        StringBuilder json = new StringBuilder("{\n");
        
        boolean first = true;
        for (FieldMetadata field : metadata.getFields()) {
            if (!includePrimaryKey && field.isPrimaryKey()) {
                continue;
            }
            
            if (!first) {
                json.append(",\n");
            }
            first = false;
            
            json.append("  \"").append(toCamelCase(field.getFieldName())).append("\": ");
            json.append(getSampleValue(field));
        }
        
        json.append("\n}");
        return json.toString();
    }
    
    private String generateSampleResponseBody(TableMetadata metadata) {
        return generateSampleRequestBody(metadata, true);
    }
    
    private String getSampleValue(FieldMetadata field) {
        String javaType = field.getJavaType();
        String fieldName = field.getFieldName().toLowerCase();
        
        if (field.isPrimaryKey()) {
            return "1";
        }
        
        switch (javaType) {
            case "String":
                if (fieldName.contains("email")) {
                    return "\"user@example.com\"";
                } else if (fieldName.contains("name")) {
                    return "\"John Doe\"";
                } else if (fieldName.contains("phone")) {
                    return "\"13800138000\"";
                } else {
                    return "\"sample_" + fieldName + "\"";
                }
            case "Integer":
            case "Long":
                return fieldName.contains("age") ? "25" : "100";
            case "BigDecimal":
            case "Double":
            case "Float":
                return "99.99";
            case "Boolean":
                return "true";
            case "LocalDate":
                return "\"2024-01-15\"";
            case "LocalDateTime":
                return "\"2024-01-15T10:30:00\"";
            case "LocalTime":
                return "\"10:30:00\"";
            default:
                return "null";
        }
    }
    
    private String getPrimaryKeyField(TableMetadata metadata) {
        return metadata.getFields().stream()
                .filter(FieldMetadata::isPrimaryKey)
                .findFirst()
                .map(f -> toCamelCase(f.getFieldName()))
                .orElse("id");
    }
    
    private String getPrimaryKeyType(TableMetadata metadata) {
        return metadata.getFields().stream()
                .filter(FieldMetadata::isPrimaryKey)
                .findFirst()
                .map(FieldMetadata::getJavaType)
                .orElse("Long");
    }
    
    private String toCamelCase(String snakeCase) {
        if (snakeCase == null || snakeCase.isEmpty()) {
            return snakeCase;
        }
        
        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = false;
        
        for (char c : snakeCase.toCharArray()) {
            if (c == '_') {
                capitalizeNext = true;
            } else {
                if (capitalizeNext) {
                    result.append(Character.toUpperCase(c));
                    capitalizeNext = false;
                } else {
                    result.append(c);
                }
            }
        }
        
        return result.toString();
    }
    
    @Override
    public String generateOpenApiDoc(TableMetadata metadata) {
        // TODO: 实现 OpenAPI 3.0 文档生成
        return "{}";
    }
    
    @Override
    public String generatePostmanCollection(TableMetadata metadata) {
        // TODO: 实现 Postman Collection 生成
        return "{}";
    }
    
    @Override
    public String generateHtmlDoc(TableMetadata metadata) {
        // TODO: 实现 HTML 文档生成
        return "<html><body><h1>API Documentation</h1></body></html>";
    }
    
    @Override
    public ApiDocResult generateAllDocs(TableMetadata metadata, String outputDirectory) {
        ApiDocResult result = new ApiDocResult();
        
        try {
            Path outputPath = Paths.get(outputDirectory);
            Files.createDirectories(outputPath);
            
            String tableName = metadata.getTableName();
            
            // 生成 Markdown 文档
            String markdownDoc = generateMarkdownDoc(metadata);
            Path markdownPath = outputPath.resolve(tableName + "_API.md");
            Files.writeString(markdownPath, markdownDoc);
            result.setMarkdownPath(markdownPath.toAbsolutePath().toString());
            log.info("Generated Markdown API documentation: {}", markdownPath);
            
            // 生成 OpenAPI 文档
            String openApiDoc = generateOpenApiDoc(metadata);
            Path openApiPath = outputPath.resolve(tableName + "_openapi.json");
            Files.writeString(openApiPath, openApiDoc);
            result.setOpenApiPath(openApiPath.toAbsolutePath().toString());
            
            // 生成 Postman Collection
            String postmanCollection = generatePostmanCollection(metadata);
            Path postmanPath = outputPath.resolve(tableName + "_postman.json");
            Files.writeString(postmanPath, postmanCollection);
            result.setPostmanPath(postmanPath.toAbsolutePath().toString());
            
            // 生成 HTML 文档
            String htmlDoc = generateHtmlDoc(metadata);
            Path htmlPath = outputPath.resolve(tableName + "_API.html");
            Files.writeString(htmlPath, htmlDoc);
            result.setHtmlPath(htmlPath.toAbsolutePath().toString());
            
            return result;
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate API documentation files", e);
        }
    }
}

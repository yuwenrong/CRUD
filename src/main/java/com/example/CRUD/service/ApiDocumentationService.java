package com.example.CRUD.service;

import com.example.CRUD.model.TableMetadata;

/**
 * API 文档生成服务接口
 * 根据元数据生成 API 接口文档
 */
public interface ApiDocumentationService {
    
    /**
     * 生成 Markdown 格式的 API 文档
     * 
     * @param metadata 表元数据
     * @return Markdown 格式的文档内容
     */
    String generateMarkdownDoc(TableMetadata metadata);
    
    /**
     * 生成 OpenAPI 3.0 规范文档
     * 
     * @param metadata 表元数据
     * @return OpenAPI JSON 格式的文档
     */
    String generateOpenApiDoc(TableMetadata metadata);
    
    /**
     * 生成 Postman Collection
     * 
     * @param metadata 表元数据
     * @return Postman Collection JSON
     */
    String generatePostmanCollection(TableMetadata metadata);
    
    /**
     * 生成 HTML 格式的 API 文档
     * 
     * @param metadata 表元数据
     * @return HTML 格式的文档
     */
    String generateHtmlDoc(TableMetadata metadata);
    
    /**
     * 生成所有格式的文档并保存到文件
     * 
     * @param metadata 表元数据
     * @param outputDirectory 输出目录
     * @return 生成的文件路径列表
     */
    ApiDocResult generateAllDocs(TableMetadata metadata, String outputDirectory);
    
    /**
     * API 文档生成结果
     */
    class ApiDocResult {
        private String markdownPath;
        private String openApiPath;
        private String postmanPath;
        private String htmlPath;
        
        public ApiDocResult() {}
        
        // Getters and Setters
        public String getMarkdownPath() { return markdownPath; }
        public void setMarkdownPath(String markdownPath) { this.markdownPath = markdownPath; }
        
        public String getOpenApiPath() { return openApiPath; }
        public void setOpenApiPath(String openApiPath) { this.openApiPath = openApiPath; }
        
        public String getPostmanPath() { return postmanPath; }
        public void setPostmanPath(String postmanPath) { this.postmanPath = postmanPath; }
        
        public String getHtmlPath() { return htmlPath; }
        public void setHtmlPath(String htmlPath) { this.htmlPath = htmlPath; }
    }
}

package com.example.CRUD.service;

import com.example.CRUD.model.TableMetadata;

/**
 * 一键生成服务接口
 * 提供从元数据到可测试系统的完整自动化流程
 */
public interface OneClickGenerationService {
    
    /**
     * 一键生成：生成代码 + 创建表 + 准备测试环境
     * 
     * @param metadata 表元数据
     * @return 生成结果信息
     */
    OneClickResult generateAll(TableMetadata metadata);
    
    /**
     * 一键生成结果
     */
    class OneClickResult {
        private boolean success;
        private String message;
        private String sqlScript;
        private String codeOutputPath;
        private String testUrl;
        private String apiDocPath;
        private String errorMessage;
        
        public OneClickResult() {}
        
        public OneClickResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        
        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public String getSqlScript() { return sqlScript; }
        public void setSqlScript(String sqlScript) { this.sqlScript = sqlScript; }
        
        public String getCodeOutputPath() { return codeOutputPath; }
        public void setCodeOutputPath(String codeOutputPath) { this.codeOutputPath = codeOutputPath; }
        
        public String getTestUrl() { return testUrl; }
        public void setTestUrl(String testUrl) { this.testUrl = testUrl; }
        
        public String getApiDocPath() { return apiDocPath; }
        public void setApiDocPath(String apiDocPath) { this.apiDocPath = apiDocPath; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    }
}

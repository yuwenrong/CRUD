package com.example.CRUD.template;

/**
 * 模板处理异常
 * 当模板加载或处理失败时抛出
 */
public class TemplateProcessingException extends Exception {
    
    public TemplateProcessingException(String message) {
        super(message);
    }
    
    public TemplateProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}

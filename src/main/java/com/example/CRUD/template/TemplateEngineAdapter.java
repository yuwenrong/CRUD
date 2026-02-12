package com.example.CRUD.template;

import java.util.Map;

/**
 * 模板引擎适配器接口
 * 提供统一的模板处理接口，支持不同的模板引擎实现（Freemarker、Velocity等）
 */
public interface TemplateEngineAdapter {
    
    /**
     * 处理模板，将数据模型应用到模板并生成结果
     * 
     * @param templateName 模板名称（不含路径）
     * @param dataModel 数据模型
     * @return 处理后的模板内容
     * @throws TemplateProcessingException 模板处理失败时抛出
     */
    String processTemplate(String templateName, Map<String, Object> dataModel) throws TemplateProcessingException;
    
    /**
     * 加载模板内容（用于动态模板）
     * 
     * @param templateName 模板名称
     * @param templateContent 模板内容
     * @throws TemplateProcessingException 模板加载失败时抛出
     */
    void loadTemplate(String templateName, String templateContent) throws TemplateProcessingException;
}
